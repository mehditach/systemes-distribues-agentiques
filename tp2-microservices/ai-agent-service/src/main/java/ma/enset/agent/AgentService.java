package ma.enset.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

/** Agent conversationnel : le modèle choisit les outils MCP à appeler. */
@Service
public class AgentService {

    private final ChatClient chatClient;

    public AgentService(ChatClient.Builder builder, ToolCallbackProvider outils) {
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

    /** Chaque conversation (web, Telegram, Discord) garde sa propre mémoire. */
    public String repondre(String message, String conversation) {
        return chatClient.prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversation))
                .call()
                .content();
    }
}
