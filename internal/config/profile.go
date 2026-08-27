package config

import (
	"os"
	"strings"
)

const (
	// ProfileKnowledge trims WeKnora down to the knowledge-platform surface
	// used by the Java AI base gateway: ingest, retrieve, models, storage,
	// and tenant/auth. Chat/Agent/IM/Wiki/MCP product routes stay unregistered.
	ProfileKnowledge = "knowledge"
	// ProfileAIBase is an alias of ProfileKnowledge.
	ProfileAIBase = "ai-base"
	// ProfileFull is the default untrimmed WeKnora product.
	ProfileFull = "full"
)

// RuntimeProfile returns the process profile from WEKNORA_PROFILE.
// Empty or unrecognized values mean the full product surface.
func RuntimeProfile() string {
	v := strings.ToLower(strings.TrimSpace(os.Getenv("WEKNORA_PROFILE")))
	switch v {
	case ProfileKnowledge, ProfileAIBase:
		return ProfileKnowledge
	case ProfileFull:
		return ProfileFull
	default:
		return ProfileFull
	}
}

// KnowledgeOnly reports whether this process should expose only the
// knowledge-platform APIs required by the AI intelligent base.
func KnowledgeOnly() bool {
	return RuntimeProfile() == ProfileKnowledge
}
