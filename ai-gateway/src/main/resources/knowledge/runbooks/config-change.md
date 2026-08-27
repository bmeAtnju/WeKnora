---
sourceType: runbook
scenarioTags: [config_change]
processStepTags:
  - config_change.change_intent
  - config_change.diff_and_risk
  - config_change.precheck
  - config_change.apply
  - config_change.validate_and_monitor
  - config_change.rollback_plan
nodeTags: [NODE_CONFIG_APPLIER, NODE_HEALTH_PROBE]
apiTags: [config.apply, health.check]
---

# 交易系统配置变更 Runbook

## 变更意图（config_change.change_intent）

明确变更目的与影响范围。前置条件字段：`CHANGE_INTENT_CONFIRMED`。
验收：`change.intent = CONFIRMED`。

## 差异与风险（config_change.diff_and_risk）

对比配置 diff，按风险分级（低/中/高）。验收：`change.risk = CLASSIFIED`。

## 预检查（config_change.precheck）

确认依赖健康与回滚点可用。前置条件字段：`ROLLBACK_POINT_READY`。
调用 `NODE_HEALTH_PROBE` / `health.check`。验收：`rollback.point = AVAILABLE`。
未确认回滚点前不得执行配置应用。

## 应用（config_change.apply）

调用配置应用节点 `NODE_CONFIG_APPLIER`（协议 grpc，接口 alias `config.apply`）。
参数字段名与来源：

- `env` ← user_or_context
- `configKey` ← user（字段 `config.key`）
- `dryRun` ← plan_defaults（字段 `config.dryRun`）

成功判定：`config.apply.status = SUCCESS`。失败则 `SUGGEST_ROLLBACK_PLAN`。

## 验证与监控（config_change.validate_and_monitor）

核对配置生效并观察监控窗口。验收：`monitor.window = STABLE`。

## 回滚计划（config_change.rollback_plan）

若验证失败，按回滚点恢复配置，停止后续变更。
