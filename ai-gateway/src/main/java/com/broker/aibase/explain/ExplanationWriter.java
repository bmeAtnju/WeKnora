package com.broker.aibase.explain;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.broker.aibase.agent.ControlResult;
import com.broker.aibase.agent.MissingItem;
import com.broker.aibase.plan.PlanJson.Step;

@Component
public class ExplanationWriter {

    public String write(ControlResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("已按场景「")
                .append(result.decision().scenario().id())
                .append("」生成可执行计划（环境：")
                .append(result.decision().environment())
                .append("，目标：")
                .append(result.decision().goal())
                .append("）。\n");
        sb.append("控制环使用 ")
                .append(result.meta().getRoundsUsed())
                .append(" 轮检索，停止原因：")
                .append(result.meta().getStopReason())
                .append("，证据覆盖率 ")
                .append(String.format("%.0f%%", result.meta().getEvidenceCoverage() * 100))
                .append("。\n\n");
        sb.append("步骤：\n");
        for (Step step : result.plan().getSteps()) {
            sb.append("- ")
                    .append(step.getStepId())
                    .append(" ")
                    .append(step.getGoal());
            if (step.getAction() != null && "node_call".equals(step.getAction().getType())
                    && step.getAction().getNodes() != null) {
                sb.append(" → 节点 ").append(String.join("/", step.getAction().getNodes()));
            }
            sb.append('\n');
        }
        if (result.missingItems() != null && !result.missingItems().isEmpty()) {
            sb.append("\n仍缺信息：\n");
            sb.append(result.missingItems().stream().map(MissingItem::asText).collect(Collectors.joining("\n")));
            sb.append('\n');
        } else {
            sb.append("\n关键前置条件与节点契约字段已覆盖，可将 plan_json 交给外部 Agent 执行。\n");
        }
        sb.append("参数仅给出字段名与来源，不含示例 body。");
        return sb.toString();
    }
}
