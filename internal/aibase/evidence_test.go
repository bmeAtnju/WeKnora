package aibase

import (
	"testing"

	"github.com/Tencent/WeKnora/internal/types"
)

func TestMapSearchResultUsesExplicitMetadata(t *testing.T) {
	result := &types.SearchResult{
		ID:                "chk-1",
		KnowledgeID:       "doc-9",
		Content:           "确认变更窗口",
		KnowledgeTitle:    "交易系统发布Runbook",
		KnowledgeFilename: "release-runbook.md",
		StartAt:           10,
		EndAt:             40,
		ChunkIndex:        2,
		Score:             0.91,
		Metadata: map[string]string{
			"sourceType":      "runbook",
			"scenarioTags":    "release",
			"processStepTags": "release.prepare",
			"nodeTags":        "NODE_RELEASE_ORCHESTRATOR",
			"apiTags":         "release.start",
		},
	}

	chunk := MapSearchResult(result)
	if chunk.EvidenceID != "doc-9#chk-1" {
		t.Fatalf("EvidenceID = %q", chunk.EvidenceID)
	}
	if chunk.SourceType != "runbook" {
		t.Fatalf("SourceType = %q", chunk.SourceType)
	}
	assertContains(t, chunk.ScenarioTags, "release")
	assertContains(t, chunk.ProcessStepTags, "release.prepare")
	assertContains(t, chunk.NodeTags, "NODE_RELEASE_ORCHESTRATOR")
	assertContains(t, chunk.APITags, "release.start")
	if chunk.Locator.FilePath != "release-runbook.md" {
		t.Fatalf("locator.filePath = %q", chunk.Locator.FilePath)
	}
}

func TestMapSearchResultInfersTagsFromContent(t *testing.T) {
	result := &types.SearchResult{
		ID:             "c1",
		KnowledgeID:    "k1",
		Content:        "排障时先做健康检查，调用 NODE_HEALTH_PROBE 的 health.check。",
		KnowledgeTitle: "故障定位手册",
		Score:          0.5,
	}
	chunk := MapSearchResult(result)
	assertContains(t, chunk.ScenarioTags, "troubleshoot")
	assertContains(t, chunk.ProcessStepTags, "troubleshoot.health_check")
	assertContains(t, chunk.NodeTags, "NODE_HEALTH_PROBE")
	assertContains(t, chunk.APITags, "health.check")
	if chunk.SourceType != "doc" {
		t.Fatalf("SourceType = %q", chunk.SourceType)
	}
}

func TestMapSearchResultMergesChunkMetadataJSON(t *testing.T) {
	result := &types.SearchResult{
		ID:          "c2",
		KnowledgeID: "k2",
		Content:     "placeholder",
		ChunkMetadata: types.JSON([]byte(`{
			"source_type":"code",
			"scenarioTags":["config_change"],
			"node_tags":["NODE_CONFIG_APPLIER"]
		}`)),
	}
	chunk := MapSearchResult(result)
	if chunk.SourceType != "code" {
		t.Fatalf("SourceType = %q", chunk.SourceType)
	}
	assertContains(t, chunk.ScenarioTags, "config_change")
	assertContains(t, chunk.NodeTags, "NODE_CONFIG_APPLIER")
}

func TestFilterByRequestKeepsUntaggedAndMatching(t *testing.T) {
	chunks := []EvidenceChunk{
		{EvidenceID: "a", ScenarioTags: []string{"release"}},
		{EvidenceID: "b"},
		{EvidenceID: "c", ScenarioTags: []string{"troubleshoot"}},
	}
	got := FilterByRequest(chunks, RetrieveRequest{ScenarioTags: []string{"release"}})
	if len(got) != 2 {
		t.Fatalf("len = %d, want 2 (matching + untagged)", len(got))
	}
	if got[0].EvidenceID != "a" || got[1].EvidenceID != "b" {
		t.Fatalf("unexpected filter result: %#v", got)
	}
}

func assertContains(t *testing.T, have []string, want string) {
	t.Helper()
	for _, item := range have {
		if item == want {
			return
		}
	}
	t.Fatalf("missing %q in %v", want, have)
}
