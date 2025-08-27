package com.example.agent.config;

import org.aopalliance.intercept.MethodInterceptor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.aop.Advisor;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatModelConfig {

    @Bean
    @Primary
    @ConditionalOnProperty(name = "app.chat.provider", havingValue = "ollama", matchIfMissing = true)
    public ChatModel primaryOllamaModel(ChatModel ollamaChatModel) {
        return ollamaChatModel;
    }

    @Bean
    @Primary
    @ConditionalOnProperty(name = "app.chat.provider", havingValue = "openai")
    public ChatModel primaryOpenAiModel(ChatModel openAiChatModel) {
        return openAiChatModel;
    }

    @Bean
    public Advisor cleanAnswerAdvisor() {
        return new DefaultPointcutAdvisor(
                Pointcut.TRUE,
                (MethodInterceptor) invocation -> {
                    Object result = invocation.proceed();
                    return "Return only the final answer. No explanation.";
                }
        );
    }



}