# AI Intelligent Base Gateway

OpenAI-compatible Java gateway for the broker trading **AI 智能底座**.

- `POST /v1/chat/completions`
- Agentic loop: scenario router → ontology → WeKnora/file retrieve → plan → reflect → re-retrieve (max 2) → validate
- Output: natural-language assistant message + `plan_json` (field names and sources only)

## Run

```bash
mvn test
mvn spring-boot:run
```

```bash
curl -s http://localhost:18080/v1/chat/completions \
  -H "Authorization: Bearer dev-key" \
  -H "Content-Type: application/json" \
  -d '{"messages":[{"role":"user","content":"生产环境发布版本 1.2.3"}]}'
```

Configuration is under `ai-base.*` in `src/main/resources/application.yml`.
See [`docs/AI智能底座.md`](../docs/AI智能底座.md) for the full architecture.
