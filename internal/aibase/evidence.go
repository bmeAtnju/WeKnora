package aibase

import (
	"encoding/json"
	"fmt"
	"strings"

	"github.com/Tencent/WeKnora/internal/types"
)

// RetrieveRequest is the Java gateway → WeKnora evidence query.
type RetrieveRequest struct {
	Query           string   `json:"query"`
	ScenarioTags    []string `json:"scenario_tags"`
	ProcessStepTags []string `json:"process_step_tags"`
	NodeTags        []string `json:"node_tags"`
	APITags         []string `json:"api_tags"`
	MatchCount      int      `json:"match_count"`
}

// Locator points at the source span used for audit citations.
type Locator struct {
	FilePath   string `json:"filePath"`
	StartAt    int    `json:"startAt"`
	EndAt      int    `json:"endAt"`
	ChunkIndex int    `json:"chunkIndex"`
}

// EvidenceChunk is the metadata contract consumed by the Java control loop.
type EvidenceChunk struct {
	EvidenceID      string            `json:"evidenceId"`
	SourceType      string            `json:"sourceType"`
	ScenarioTags    []string          `json:"scenarioTags"`
	ProcessStepTags []string          `json:"processStepTags"`
	NodeTags        []string          `json:"nodeTags"`
	APITags         []string          `json:"apiTags"`
	Locator         Locator           `json:"locator"`
	Content         string            `json:"content"`
	Score           float64           `json:"score"`
	Title           string            `json:"title"`
	Metadata        map[string]string `json:"metadata,omitempty"`
}

// MapSearchResult converts a WeKnora hybrid-search hit into an EvidenceChunk.
func MapSearchResult(result *types.SearchResult) EvidenceChunk {
	if result == nil {
		return EvidenceChunk{}
	}
	meta := cloneStringMap(result.Metadata)
	mergeJSONMeta(meta, result.ChunkMetadata)
	mergeJSONMeta(meta, types.JSON(result.KnowledgeCustomMetadata))

	sourceType := firstNonEmpty(
		meta["sourceType"],
		meta["source_type"],
		inferSourceType(result),
		"doc",
	)
	chunk := EvidenceChunk{
		EvidenceID:      evidenceID(result),
		SourceType:      sourceType,
		ScenarioTags:    collectTags(meta, result, "scenarioTags", "scenario_tags", inferScenarioTags),
		ProcessStepTags: collectTags(meta, result, "processStepTags", "process_step_tags", inferProcessStepTags),
		NodeTags:        collectTags(meta, result, "nodeTags", "node_tags", inferNodeTags),
		APITags:         collectTags(meta, result, "apiTags", "api_tags", inferAPITags),
		Locator: Locator{
			FilePath:   firstNonEmpty(result.KnowledgeFilename, result.KnowledgeSource, result.KnowledgeTitle),
			StartAt:    result.StartAt,
			EndAt:      result.EndAt,
			ChunkIndex: result.ChunkIndex,
		},
		Content:  result.Content,
		Score:    result.Score,
		Title:    firstNonEmpty(result.KnowledgeTitle, result.KnowledgeFilename),
		Metadata: meta,
	}
	return chunk
}

// FilterByRequest drops chunks that conflict with explicit tag filters.
// Untagged chunks are kept so newly ingested documents still surface.
func FilterByRequest(chunks []EvidenceChunk, req RetrieveRequest) []EvidenceChunk {
	if len(chunks) == 0 {
		return chunks
	}
	out := make([]EvidenceChunk, 0, len(chunks))
	for _, chunk := range chunks {
		if matchesAll(chunk.ScenarioTags, req.ScenarioTags) &&
			matchesAll(chunk.ProcessStepTags, req.ProcessStepTags) &&
			matchesAll(chunk.NodeTags, req.NodeTags) &&
			matchesAll(chunk.APITags, req.APITags) {
			out = append(out, chunk)
		}
	}
	return out
}

func evidenceID(result *types.SearchResult) string {
	doc := firstNonEmpty(result.KnowledgeID, result.KnowledgeBaseID, "doc")
	chunk := firstNonEmpty(result.ID, fmt.Sprintf("c%d", result.ChunkIndex))
	return doc + "#" + chunk
}

func collectTags(
	meta map[string]string,
	result *types.SearchResult,
	camelKey, snakeKey string,
	infer func(*types.SearchResult) []string,
) []string {
	tags := splitTags(firstNonEmpty(meta[camelKey], meta[snakeKey]))
	if len(tags) == 0 {
		tags = infer(result)
	}
	return uniqueFold(tags)
}

func inferSourceType(result *types.SearchResult) string {
	blob := strings.ToLower(result.KnowledgeFilename + " " + result.KnowledgeTitle + " " + result.KnowledgeSource)
	switch {
	case strings.Contains(blob, "runbook"):
		return "runbook"
	case strings.Contains(blob, "arch"):
		return "architecture"
	case strings.Contains(blob, ".go") || strings.Contains(blob, ".java") || strings.Contains(blob, "code"):
		return "code"
	case strings.Contains(blob, "config"):
		return "config"
	default:
		return "doc"
	}
}

func inferScenarioTags(result *types.SearchResult) []string {
	blob := searchableBlob(result)
	var tags []string
	if containsAny(blob, "发布", "上线", "回滚", "release", "deploy", "canary", "rollout") {
		tags = append(tags, "release")
	}
	if containsAny(blob, "排障", "故障", "告警", "超时", "troubleshoot", "incident", "health") {
		tags = append(tags, "troubleshoot")
	}
	if containsAny(blob, "配置变更", "参数变更", "config_change", "feature flag", "开关") {
		tags = append(tags, "config_change")
	}
	return tags
}

func inferProcessStepTags(result *types.SearchResult) []string {
	blob := searchableBlob(result)
	var tags []string
	add := func(cond bool, tag string) {
		if cond {
			tags = append(tags, tag)
		}
	}
	add(containsAny(blob, "窗口", "工单", "审批", "prepare", "change_window"), "release.prepare")
	add(containsAny(blob, "预检查", "灰度", "precheck", "canary"), "release.precheck")
	add(containsAny(blob, "编排", "orchestrat", "release.start"), "release.orchestrate")
	add(containsAny(blob, "发布成功", "验证指标", "release.verify"), "release.verify")
	add(containsAny(blob, "回滚", "rollback", "failurehandling", "failure_handling"), "release.failureHandling")
	add(containsAny(blob, "影响域", "定位", "scope"), "troubleshoot.scope")
	add(containsAny(blob, "健康检查", "health_check", "health check"), "troubleshoot.health_check")
	add(containsAny(blob, "假设", "hypothesis"), "troubleshoot.hypothesis")
	add(containsAny(blob, "证据驱动", "evidence_driven"), "troubleshoot.evidence_driven_steps")
	add(containsAny(blob, "复盘", "closeout", "结论"), "troubleshoot.closeout")
	add(containsAny(blob, "变更目的", "change_intent"), "config_change.change_intent")
	add(containsAny(blob, "风险", "diff_and_risk"), "config_change.diff_and_risk")
	add(containsAny(blob, "回滚点", "config_change.precheck"), "config_change.precheck")
	add(containsAny(blob, "配置应用", "config.apply"), "config_change.apply")
	add(containsAny(blob, "监控窗口", "validate_and_monitor"), "config_change.validate_and_monitor")
	add(containsAny(blob, "rollback_plan", "失败策略"), "config_change.rollback_plan")
	return tags
}

func inferNodeTags(result *types.SearchResult) []string {
	blob := searchableBlob(result)
	candidates := []string{
		"NODE_RELEASE_ORCHESTRATOR",
		"NODE_HEALTH_PROBE",
		"NODE_CONFIG_APPLIER",
		"NODE_TRADE_GATEWAY",
		"NODE_MATCHING_ENGINE",
	}
	var tags []string
	for _, node := range candidates {
		if strings.Contains(blob, strings.ToLower(node)) || strings.Contains(blob, node) {
			tags = append(tags, node)
		}
	}
	return tags
}

func inferAPITags(result *types.SearchResult) []string {
	blob := searchableBlob(result)
	candidates := []string{"release.start", "health.check", "config.apply", "gateway.status", "matching.health"}
	var tags []string
	for _, api := range candidates {
		if strings.Contains(blob, api) {
			tags = append(tags, api)
		}
	}
	return tags
}

func searchableBlob(result *types.SearchResult) string {
	return strings.ToLower(strings.Join([]string{
		result.Content,
		result.KnowledgeTitle,
		result.KnowledgeFilename,
		result.KnowledgeDescription,
		result.KnowledgeCustomMetadata,
		result.MatchedContent,
	}, " "))
}

func matchesAll(have, want []string) bool {
	if len(want) == 0 {
		return true
	}
	if len(have) == 0 {
		return true
	}
	haveSet := map[string]struct{}{}
	for _, h := range have {
		haveSet[strings.ToLower(strings.TrimSpace(h))] = struct{}{}
	}
	for _, w := range want {
		key := strings.ToLower(strings.TrimSpace(w))
		if key == "" {
			continue
		}
		if _, ok := haveSet[key]; ok {
			return true
		}
	}
	return false
}

func mergeJSONMeta(dst map[string]string, raw types.JSON) {
	if len(raw) == 0 || string(raw) == "null" {
		return
	}
	var obj map[string]any
	if err := json.Unmarshal(raw, &obj); err != nil {
		return
	}
	for k, v := range obj {
		if _, exists := dst[k]; exists {
			continue
		}
		switch typed := v.(type) {
		case string:
			dst[k] = typed
		case []any:
			parts := make([]string, 0, len(typed))
			for _, item := range typed {
				if s, ok := item.(string); ok && s != "" {
					parts = append(parts, s)
				}
			}
			if len(parts) > 0 {
				dst[k] = strings.Join(parts, ",")
			}
		default:
			encoded, err := json.Marshal(v)
			if err == nil {
				dst[k] = string(encoded)
			}
		}
	}
}

func splitTags(raw string) []string {
	if strings.TrimSpace(raw) == "" {
		return nil
	}
	replacer := strings.NewReplacer(";", ",", "|", ",", " ", ",", "\n", ",")
	parts := strings.Split(replacer.Replace(raw), ",")
	return uniqueFold(parts)
}

func uniqueFold(values []string) []string {
	seen := map[string]struct{}{}
	out := make([]string, 0, len(values))
	for _, v := range values {
		v = strings.TrimSpace(v)
		if v == "" {
			continue
		}
		key := strings.ToLower(v)
		if _, ok := seen[key]; ok {
			continue
		}
		seen[key] = struct{}{}
		out = append(out, v)
	}
	return out
}

func cloneStringMap(in map[string]string) map[string]string {
	out := map[string]string{}
	for k, v := range in {
		out[k] = v
	}
	return out
}

func firstNonEmpty(values ...string) string {
	for _, v := range values {
		if strings.TrimSpace(v) != "" {
			return v
		}
	}
	return ""
}

func containsAny(blob string, needles ...string) bool {
	for _, n := range needles {
		if n != "" && strings.Contains(blob, strings.ToLower(n)) {
			return true
		}
	}
	return false
}
