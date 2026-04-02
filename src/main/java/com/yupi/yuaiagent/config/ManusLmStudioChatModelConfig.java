package com.yupi.yuaiagent.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 仅用于 Manus（/ai/manus/chat）：通过 OpenAI 兼容协议连接本地 LM Studio。
 */
@Configuration
public class ManusLmStudioChatModelConfig {

    public static final String MANUS_LM_STUDIO_CHAT_MODEL = "manusLmStudioChatModel";
    public static final String MANUS_LM_STUDIO_TOOL_OPTIONS = "manusLmStudioToolCallOptions";

    @Bean(name = MANUS_LM_STUDIO_CHAT_MODEL)
    public ChatModel manusLmStudioChatModel(
            @Value("${manus.lm-studio.base-url:http://localhost:1234/v1}") String baseUrl,
            @Value("${manus.lm-studio.api-key:lm-studio}") String apiKey,
            @Qualifier(MANUS_LM_STUDIO_TOOL_OPTIONS) OpenAiChatOptions manusLmStudioToolCallOptions) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .build();
        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(manusLmStudioToolCallOptions)
                .build();
    }

    @Bean(name = MANUS_LM_STUDIO_TOOL_OPTIONS)
    public OpenAiChatOptions manusLmStudioToolCallOptions(
            @Value("${manus.lm-studio.model:${llm.model:qwen2.5-7b-instruct-1m}}") String model,
            @Value("${manus.lm-studio.temperature:${llm.temperature:0.7}}") Double temperature) {
        return OpenAiChatOptions.builder()
                .model(model)
                .temperature(temperature)
                .internalToolExecutionEnabled(false)
                .build();
    }
}
