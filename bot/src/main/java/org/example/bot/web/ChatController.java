package org.example.bot.web;

import org.example.bot.agents.AiAgent;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@CrossOrigin("*")
public class ChatController {
    private final AiAgent agent;
    private final List<FunctionCallback> toolCallbacks;

    public ChatController(AiAgent agent, List<FunctionCallback> toolCallbacks) {
        this.agent = agent;
        this.toolCallbacks = toolCallbacks;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public String chat(String query) {
        return agent.askAgent(query);
    }

    @GetMapping("/verify-mcp")
    public String verifyMcp() {
        StringBuilder sb = new StringBuilder("=== Vérification Réelle de la Liaison MCP ===\n");
        for (FunctionCallback callback : toolCallbacks) {
            sb.append("\nOutil trouvé : ").append(callback.getName());
            sb.append("\nDescription : ").append(callback.getDescription());
            if (callback.getName().equals("getEmployee")) {
                sb.append("\nTest d'appel (Hajar) : ").append(callback.call("{\"name\":\"Hajar\"}"));
            }
            sb.append("\n-------------------------");
        }
        return sb.toString();
    }
}