---
sourceType: runbook
scenarioTags: [release]
processStepTags:
  - release.prepare
  - release.precheck
  - release.orchestrate
  - release.verify
  - release.failureHandling
nodeTags: [NODE_RELEASE_ORCHESTRATOR, NODE_HEALTH_PROBE]
apiTags: [release.start, health.check]
---

# 交易系统发布 Runbook

## 准备（release.prepare）

发布前必须确认变更窗口与审批状态。前置条件字段：`CHANGE_WINDOW_CONFIRMED`。
验收：`ticket.status` 必须为 `APPROVED`。未获批则 `STOP_AND_REQUEST_APPROVAL`。

## 预检查（release.precheck）

调用健康探测节点 `NODE_HEALTH_PROBE` 的 `health.check`，确认依赖服务就绪、灰度开关状态与核心交易链路健康。
前置条件字段：`DEPENDENCIES_HEALTHY`。期望 `health.check.status = HEALTHY`。

## 编排（release.orchestrate）

制品就绪字段：`RELEASE_ARTIFACT_READY`。
调用发布编排节点 `NODE_RELEASE_ORCHESTRATOR`（协议 grpc，接口 alias `release.start`）。
参数字段名与来源：

- `env` ← user_or_context
- `version` ← user（字段 `releaseVersion`）
- `canaryEnabled` ← plan_defaults（字段 `canary.enabled`）

幂等键来自工单 `release_ticket.id`。成功判定：`release.start.status = SUCCESS`。

## 验证（release.verify）

核对发布成功验证指标与日志关键字，期望 `release.verify.metrics = PASS`。

## 失败处理（release.failureHandling）

若健康检查或发布失败：停止后续节点，建议回滚（`SUGGEST_ROLLBACK_PLAN`），回滚步骤标识 `S3_RB1`。
