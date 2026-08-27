# AI 智能底座（虚拟专用大模型）

券商交易系统对外表现为 **OpenAI-compatible** 的虚拟专用大模型：Java 网关运行 Agentic 多轮反思/重检索控制环，WeKnora 被裁剪为持续运营知识平台，只提供证据检索。

## 组件

| 组件 | 职责 |
| --- | --- |
| `ai-gateway`（Java / Spring Boot） | `POST /v1/chat/completions`；鉴权、限流；场景路由 / 本体 / 检索 / 规划 / 反思 / 重检索 / 校验；输出自然语言 + `plan_json` |
| WeKnora `app` + `docreader` + Postgres + Redis | 文档 ingest、chunk、向量检索。`WEKNORA_PROFILE=knowledge` 时不注册 IM / Embed / Wiki / Agent / MCP / 会话聊天等产品路由 |
| 流程本体 + 节点契约 | `ai-gateway/src/main/resources/ontology/process-ontology.yaml`、`registry/node-contracts.yaml` |
| 样例 Runbook | `knowledge/runbooks/`（亦可打进网关 classpath 作为 WeKnora 不可用时的回退语料） |

未纳入本裁剪面的 WeKnora 能力（前端、小程序、桌面端、IM、Wiki、MCP Server 等）仍保留在仓库中，但知识配置下不会对外暴露。

## 启动

```bash
# 知识平台 + Java 网关（不启动 WeKnora 前端）
docker compose -f docker-compose.yml -f docker-compose.ai-base.yml up -d --build
```

本地仅跑网关（使用内置 Runbook，不依赖 WeKnora）：

```bash
cd ai-gateway
mvn test
mvn spring-boot:run
```

默认监听 `18080`，开发密钥 `dev-key`。

## 对接

```bash
curl -s http://localhost:18080/v1/chat/completions \
  -H "Authorization: Bearer dev-key" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "broker-ai-base",
    "scenario": "release",
    "environment": "prod",
    "messages": [{"role":"user","content":"生产环境发布版本 1.2.3"}]
  }'
```

响应在 OpenAI `chat.completion` 外壳上增加：

- `choices[0].message.content`：给人读的说明
- `plan_json`：步骤 / 节点 / 接口字段名与 `valueSource`（不含示例 body）
- `meta`：轮次、停止原因、证据覆盖率、缺口
- `citations`：证据引用

接入 WeKnora 检索时设置：

```
AI_BASE_WEKNORA_ENABLED=true
AI_BASE_WEKNORA_API_KEY=<retrieve 能力的空间 API Key>
AI_BASE_WEKNORA_KB_IDS=<kb-id>
```

WeKnora 证据接口：`POST /api/v1/knowledge-bases/:id/ai-base/retrieve`（`retrieve` 能力）。

三个场景：`release` / `troubleshoot` / `config_change`。控制环默认最多 2 轮；停止条件是关键前置条件与节点契约字段被覆盖，而不是“回答看起来对”。
