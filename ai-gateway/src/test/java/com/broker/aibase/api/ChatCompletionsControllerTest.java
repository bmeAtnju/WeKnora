package com.broker.aibase.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ChatCompletionsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/health")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void chatRequiresApiKey() throws Exception {
        mockMvc.perform(post("/v1/chat/completions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messages\":[{\"role\":\"user\",\"content\":\"发布\"}]}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void chatReturnsPlanJsonForRelease() throws Exception {
        mockMvc.perform(post("/v1/chat/completions")
                        .header("Authorization", "Bearer dev-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "model": "broker-ai-base",
                                  "scenario": "release",
                                  "environment": "prod",
                                  "messages": [
                                    {"role": "user", "content": "生产环境发布版本 2.0.1"}
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.object").value("chat.completion"))
                .andExpect(jsonPath("$.choices[0].message.role").value("assistant"))
                .andExpect(jsonPath("$.plan_json.steps").isArray())
                .andExpect(jsonPath("$.plan_json.nodes[0].nodeId").exists())
                .andExpect(jsonPath("$.plan_json.steps[2].apiCalls[0].params.version.fieldKey").value("releaseVersion"))
                .andExpect(jsonPath("$.meta.scenario").value("release"))
                .andExpect(jsonPath("$.citations").isArray());
    }
}
