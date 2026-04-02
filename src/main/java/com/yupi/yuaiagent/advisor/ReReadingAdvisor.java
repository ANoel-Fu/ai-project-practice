package com.yupi.yuaiagent.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

/**
 * 重新阅读对话历史的顾问（让模型能够重新理解上下文，避免遗忘）
 */
@Slf4j
public class ReReadingAdvisor implements CallAdvisor, StreamAdvisor {

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }

    private ChatClientRequest enhanceRequest(ChatClientRequest request) {
        // 构建新的系统提示，包含对话历史
        String enhancedSystemPrompt = "You are an AI assistant. Please carefully re-read the entire conversation history below, then respond based on the latest user request while keeping all previous context in mind.\n\nConversation History:\n" + request.prompt();
        
        // 创建新的请求，使用增强的系统提示
        return ChatClientRequest.builder()
                .prompt(new Prompt(enhancedSystemPrompt))
                .build();
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain chain) {
        ChatClientRequest enhancedRequest = enhanceRequest(chatClientRequest);
        return chain.nextCall(enhancedRequest);
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain chain) {
        ChatClientRequest enhancedRequest = enhanceRequest(chatClientRequest);
        return chain.nextStream(enhancedRequest);
    }
}