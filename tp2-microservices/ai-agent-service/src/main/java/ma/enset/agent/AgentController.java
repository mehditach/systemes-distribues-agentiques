package ma.enset.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Agent conversationnel : le modèle choisit les outils MCP à appeler. */
@RestController
public class AgentController {

    private final ChatClient chatClient;

    public AgentController(ChatClient.Builder builder, ToolCallbackProvider outils) {
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant d'une application de facturation. Réponds en français, brièvement.
                        Utilise toujours les outils pour obtenir les données. N'invente rien.
                        Tous les montants sont en dirhams marocains : écris MAD, jamais euro ni dollar.
                        Si un outil ne renvoie rien, dis que tu n'as pas trouvé l'information.
                        """)
                .defaultToolCallbacks(outils)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
                .build();
    }

    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public String discuter(@RequestParam String message,
                           @RequestParam(defaultValue = "defaut") String conversation) {
        return chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversation))
                .call()
                .content();
    }
}
