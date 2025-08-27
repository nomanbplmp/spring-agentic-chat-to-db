package com.example.agent.config;

import com.example.agent.component.DatabaseTool;
import com.example.agent.config.DbAssistant; // adjust if DbAssistant is in a different package
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangchainConfig {

    @Value("${ollama.base-url:http://host.docker.internal:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:llama3.1}")
    private String ollamaModel;

    @Bean
    public ChatModel chatModel() {
        return OllamaChatModel.builder()
                .baseUrl(ollamaBaseUrl)
                .modelName(ollamaModel)
                .build();
    }

    @Bean
    public DbAssistant dbAssistant(ChatModel chatModel, DatabaseTool databaseTool) {
        return AiServices.builder(DbAssistant.class)
                .chatModel(chatModel)
                .tools(databaseTool)
                .build();
    }
}