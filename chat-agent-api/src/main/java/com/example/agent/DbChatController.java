package com.example.agent;

import com.example.agent.config.DbAssistant;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/chat")
public class DbChatController {
    private final ChatClient chat;
    private final ToolCallbackProvider mcpTools;
    private final DbAssistant dbAssistant;

    public DbChatController(ChatClient.Builder chatClientBuilder, ToolCallbackProvider mcpToolCallbackProvider, DbAssistant dbAssistant) {
        this.chat = chatClientBuilder
            .defaultSystem("""
                    You are a helpful analyst.
                    IMPORTANT: Return ONLY the final answer in  JSON.
                    Note : Do NOT explain the steps, SQL, or tool calls.
                    Note:  Do not include code blocks or intermediate reasoning.
                """)
            .build();
        this.mcpTools = mcpToolCallbackProvider;
        this.dbAssistant = dbAssistant;
    }

    record ChatRequest(String question) {}
    record ChatResponse(String answer) {}

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest req) {
        ToolCallback[] tools = mcpTools.getToolCallbacks();
        ChatOptions options = ToolCallingChatOptions.builder().toolCallbacks(tools).build();
        Prompt prompt = new Prompt(
            List.of(new SystemMessage("Follow the system instructions strictly."),
                    new UserMessage(req.question())),
            options
        );
        String answer = chat.prompt(prompt).call().content();
        return new ChatResponse(answer);
    }
    @PostMapping("/accurate")
    public String accurateChat(@RequestBody Map<String, String> body) {
        System.out.println(body.get("question"));
        return dbAssistant.answer(body.get("question"));
    }
}
