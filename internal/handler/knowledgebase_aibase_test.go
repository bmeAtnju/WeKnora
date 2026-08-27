package handler

import (
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"

	"github.com/Tencent/WeKnora/internal/middleware"
	"github.com/Tencent/WeKnora/internal/types"
	"github.com/gin-gonic/gin"
)

func TestRetrieveEvidenceRequiresQuery(t *testing.T) {
	svc := &hybridSearchTestService{}
	rec := performAIBaseRetrieveRequest(svc, `{}`)
	if rec.Code != http.StatusBadRequest {
		t.Fatalf("expected 400, got %d body=%s", rec.Code, rec.Body.String())
	}
	if svc.searchCalls != 0 {
		t.Fatalf("invalid request reached HybridSearch %d time(s)", svc.searchCalls)
	}
}

func TestRetrieveEvidenceMapsHybridSearchHits(t *testing.T) {
	svc := &hybridSearchTestService{
		results: []*types.SearchResult{
			{
				ID:                "chk-1",
				KnowledgeID:       "doc-1",
				Content:           "确认变更窗口后调用 NODE_RELEASE_ORCHESTRATOR 的 release.start",
				KnowledgeTitle:    "交易系统发布Runbook",
				KnowledgeFilename: "release-runbook.md",
				Score:             0.88,
				Metadata: map[string]string{
					"sourceType":   "runbook",
					"scenarioTags": "release",
				},
			},
		},
	}
	rec := performAIBaseRetrieveRequest(svc, `{"query":"发布编排","scenario_tags":["release"],"match_count":5}`)
	if rec.Code != http.StatusOK {
		t.Fatalf("expected 200, got %d body=%s", rec.Code, rec.Body.String())
	}
	if svc.searchCalls != 1 {
		t.Fatalf("HybridSearch calls = %d", svc.searchCalls)
	}
	if svc.searchParams.QueryText != "发布编排" {
		t.Fatalf("QueryText = %q", svc.searchParams.QueryText)
	}
	if svc.searchParams.MatchCount != 5 {
		t.Fatalf("MatchCount = %d", svc.searchParams.MatchCount)
	}
	body := rec.Body.String()
	for _, want := range []string{
		`"evidenceId":"doc-1#chk-1"`,
		`"sourceType":"runbook"`,
		`"release"`,
		`"NODE_RELEASE_ORCHESTRATOR"`,
	} {
		if !strings.Contains(body, want) {
			t.Fatalf("response missing %s: %s", want, body)
		}
	}
}

func performAIBaseRetrieveRequest(svc *hybridSearchTestService, body string) *httptest.ResponseRecorder {
	gin.SetMode(gin.TestMode)
	router := gin.New()
	router.Use(middleware.ErrorHandler())
	router.Use(func(c *gin.Context) {
		c.Set(types.TenantIDContextKey.String(), uint64(1))
		c.Set(types.UserIDContextKey.String(), "u-test")
		c.Next()
	})
	handler := &KnowledgeBaseHandler{service: svc}
	router.POST("/knowledge-bases/:id/ai-base/retrieve", handler.RetrieveEvidence)

	response := httptest.NewRecorder()
	request := httptest.NewRequest(
		http.MethodPost,
		"/knowledge-bases/kb-1/ai-base/retrieve",
		strings.NewReader(body),
	)
	request.Header.Set("Content-Type", "application/json")
	router.ServeHTTP(response, request)
	return response
}
