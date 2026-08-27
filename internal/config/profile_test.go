package config

import "testing"

func TestRuntimeProfileDefaultsToFull(t *testing.T) {
	t.Setenv("WEKNORA_PROFILE", "")
	if got := RuntimeProfile(); got != ProfileFull {
		t.Fatalf("RuntimeProfile() = %q, want %q", got, ProfileFull)
	}
	if KnowledgeOnly() {
		t.Fatal("empty profile must not enable knowledge-only mode")
	}
}

func TestRuntimeProfileKnowledgeAliases(t *testing.T) {
	cases := []string{ProfileKnowledge, ProfileAIBase, "KNOWLEDGE", " ai-base "}
	for _, env := range cases {
		t.Run(env, func(t *testing.T) {
			t.Setenv("WEKNORA_PROFILE", env)
			if !KnowledgeOnly() {
				t.Fatalf("WEKNORA_PROFILE=%q should enable knowledge-only", env)
			}
			if RuntimeProfile() != ProfileKnowledge {
				t.Fatalf("RuntimeProfile() = %q, want %q", RuntimeProfile(), ProfileKnowledge)
			}
		})
	}
}

func TestRuntimeProfileUnknownFallsBackToFull(t *testing.T) {
	t.Setenv("WEKNORA_PROFILE", "desktop")
	if KnowledgeOnly() {
		t.Fatal("unknown profile must keep the full surface")
	}
}
