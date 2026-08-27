---
sourceType: runbook
scenarioTags: [troubleshoot]
processStepTags:
  - troubleshoot.scope
  - troubleshoot.health_check
  - troubleshoot.hypothesis
  - troubleshoot.evidence_driven_steps
  - troubleshoot.closeout
nodeTags: [NODE_HEALTH_PROBE, NODE_TRADE_GATEWAY, NODE_MATCHING_ENGINE]
apiTags: [health.check, gateway.status, matching.health]
---

# 交易系统排障 Runbook

## 影响域定位（troubleshoot.scope）

先声明故障影响域：交易路由、网关、撮合或核心服务。前置条件字段：`INCIDENT_SCOPE_DECLARED`。
验收：`incident.scope = IDENTIFIED`。禁止在范围未定时扩容变更。

## 健康检查（troubleshoot.health_check）

并行探测：

- `NODE_HEALTH_PROBE` / `health.check`
- `NODE_TRADE_GATEWAY` / `gateway.status`
- `NODE_MATCHING_ENGINE` / `matching.health`

期望汇总状态 `health.check.status = COLLECTED`。健康检查失败则停止后续变更类节点。

## 假设（troubleshoot.hypothesis）

基于探测结果列出可证伪假设：配置错误、依赖异常、资源瓶颈、协议不兼容。
验收：`hypothesis.list = NON_EMPTY`。

## 证据驱动步骤（troubleshoot.evidence_driven_steps）

每一步必须能落到证据片段与验证字段，覆盖率不足时补充检索而不是猜测。
验收：`evidence.coverage = SUFFICIENT`。

## 收尾（troubleshoot.closeout）

输出根因结论、修复建议与复盘要点。验收：`incident.closeout = DOCUMENTED`。
