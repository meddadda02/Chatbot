package org.example.bot.config;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.WebFluxSseClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class BotConfig {

    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }

    @Bean
    public McpSyncClient mcpSyncClient(ObjectMapper objectMapper) {
        WebFluxSseClientTransport transport = new WebFluxSseClientTransport(WebClient.builder()
                .baseUrl("http://localhost:8081"), objectMapper, "/sse");
        McpSyncClient client = McpClient.sync(transport).build();
        client.initialize();
        return client;
    }

    @Bean
    public List<FunctionCallback> toolCallbacks(McpSyncClient mcpSyncClient, ObjectMapper objectMapper) {
        List<McpSchema.Tool> tools = mcpSyncClient.listTools().tools();
        System.out.println(
                "Discovered tools: " + tools.stream().map(McpSchema.Tool::name).collect(Collectors.joining(", ")));
        return tools.stream()
                .map(tool -> new FunctionCallback() {
                    @Override
                    public String getName() {
                        return tool.name();
                    }

                    @Override
                    public String getDescription() {
                        return tool.description();
                    }

                    @Override
                    public String getInputTypeSchema() {
                        try {
                            return objectMapper.writeValueAsString(tool.inputSchema());
                        } catch (Exception e) {
                            return "{\"type\":\"object\",\"properties\":{}}";
                        }
                    }

                    @Override
                    public String call(String arguments) {
                        try {
                            // MCP callTool expects arguments as a Map or JSON string depending on
                            // implementation
                            // the SDK usually handles conversion if we pass the right object
                            McpSchema.CallToolRequest request = new McpSchema.CallToolRequest(tool.name(), arguments);
                            McpSchema.CallToolResult result = mcpSyncClient.callTool(request);
                            return objectMapper.writeValueAsString(result.content());
                        } catch (Exception e) {
                            return "Error calling tool: " + e.getMessage();
                        }
                    }
                })
                .collect(Collectors.toList());
    }
}
