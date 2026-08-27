package com.broker.aibase.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.broker.aibase.agent.AgentControlLoop;
import com.broker.aibase.agent.ControlResult;
import com.broker.aibase.api.dto.ChatCompletionRequest;
import com.broker.aibase.api.dto.ChatCompletionResponse;
import com.broker.aibase.api.dto.ChatCompletionResponse.Choice;
import com.broker.aibase.api.dto.ChatCompletionResponse.Usage;
import com.broker.aibase.api.dto.ChatMessage;
import com.broker.aibase.config.AiBaseProperties;

import jakarta.validation.Valid;

@Validated
@RestController
public class ChatCompletionsController {

    private final AgentControlLoop controlLoop;
    private final AiBaseProperties properties;

    public ChatCompletionsController(AgentControlLoop controlLoop, AiBaseProperties properties) {
        this.controlLoop = controlLoop;
        this.properties = properties;
    }

    @PostMapping(path = "/v1/chat/completions", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ChatCompletionResponse completions(@Valid @RequestBody ChatCompletionRequest request) {
        String query = request.lastUserContent();
        ControlResult result = controlLoop.run(
                query,
                request.conversationText(),
                request.getScenario(),
                request.getEnvironment());

        ChatCompletionResponse response = new ChatCompletionResponse();
        response.setId("chatcmpl-" + UUID.randomUUID());
        response.setCreated(System.currentTimeMillis() / 1000L);
        response.setModel(request.getModel() == null || request.getModel().isBlank()
                ? properties.getModelName()
                : request.getModel());
        Choice choice = new Choice();
        choice.setIndex(0);
        choice.setMessage(new ChatMessage("assistant", result.assistantMessage()));
        response.setChoices(List.of(choice));
        Usage usage = new Usage();
        usage.setPromptTokens(Math.max(1, query.length() / 4));
        usage.setCompletionTokens(Math.max(1, result.assistantMessage().length() / 4));
        usage.setTotalTokens(usage.getPromptTokens() + usage.getCompletionTokens());
        response.setUsage(usage);
        response.setPlanJson(result.plan());
        response.setMeta(result.meta());
        response.setCitations(result.citations());
        return response;
    }
}
