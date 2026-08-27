package handler

import (
	"net/http"
	"strings"

	"github.com/Tencent/WeKnora/internal/aibase"
	apperrors "github.com/Tencent/WeKnora/internal/errors"
	"github.com/Tencent/WeKnora/internal/logger"
	"github.com/Tencent/WeKnora/internal/types"
	secutils "github.com/Tencent/WeKnora/internal/utils"
	"github.com/gin-gonic/gin"
)

// RetrieveEvidence godoc
// @Summary      AI 智能底座证据检索
// @Description  将混合检索结果裁剪为 Java 网关所需的 EvidenceChunk（含 scenario/process/node/api 标签与定位元数据）。
// @Tags         知识库
// @Accept       json
// @Produce      json
// @Param        id       path  string                 true  "知识库ID"
// @Param        request  body  aibase.RetrieveRequest true  "检索参数"
// @Success      200      {object}  map[string]interface{}
// @Failure      400      {object}  errors.AppError
// @Security     Bearer
// @Security     ApiKeyAuth
// @Router       /knowledge-bases/{id}/ai-base/retrieve [post]
func (h *KnowledgeBaseHandler) RetrieveEvidence(c *gin.Context) {
	ctx := c.Request.Context()
	logger.Info(ctx, "Start AI-base evidence retrieve")

	_, id, effectiveTenantID, _, err := h.validateAndGetKnowledgeBase(c)
	if err != nil {
		c.Error(err)
		return
	}

	var req aibase.RetrieveRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		logger.Error(ctx, "Failed to parse AI-base retrieve parameters", err)
		c.Error(apperrors.NewBadRequestError("Invalid request parameters").WithDetails(err.Error()))
		return
	}
	if strings.TrimSpace(req.Query) == "" {
		_ = c.Error(apperrors.NewBadRequestError("query is required"))
		return
	}

	matchCount := req.MatchCount
	if matchCount <= 0 {
		matchCount = 8
	}
	if matchCount > 50 {
		matchCount = 50
	}

	logger.Infof(ctx, "AI-base retrieve kb=%s query=%s tenant=%d",
		secutils.SanitizeForLog(id), secutils.SanitizeForLog(req.Query), effectiveTenantID)

	results, err := h.service.HybridSearch(ctx, id, types.SearchParams{
		QueryText:  req.Query,
		MatchCount: matchCount,
	})
	if err != nil {
		if appErr, ok := apperrors.IsAppError(err); ok {
			c.Error(appErr)
			return
		}
		logger.ErrorWithFields(ctx, err, nil)
		c.Error(apperrors.NewInternalServerError(err.Error()))
		return
	}

	chunks := make([]aibase.EvidenceChunk, 0, len(results))
	for _, item := range results {
		chunks = append(chunks, aibase.MapSearchResult(item))
	}
	chunks = aibase.FilterByRequest(chunks, req)

	c.JSON(http.StatusOK, gin.H{
		"success": true,
		"data":    chunks,
	})
}
