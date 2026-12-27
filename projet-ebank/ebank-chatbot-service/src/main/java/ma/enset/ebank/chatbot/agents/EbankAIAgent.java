package ma.enset.ebank.chatbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/** Agent IA : le modèle choisit les outils MCP à appeler. */
@Service
public class EbankAIAgent {

    private final ChatClient chatClient;

    public EbankAIAgent(ChatClient.Builder builder, ToolCallbackProvider outils) {
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant d'une banque. Réponds en français, brièvement.
                        Utilise toujours les outils pour obtenir les clients et les comptes. N'invente rien.
                        Les montants sont en dirhams marocains (MAD).
                        Ne fais un versement, un retrait, un virement ou un ajout que si l'utilisateur le demande.
                        Seulement si la question n'a aucun rapport avec la banque, réponds : JE NE SAIS PAS
                        """)
                .defaultToolCallbacks(outils)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
                .build();
    }

    /** Chaque conversation (web, Telegram, Discord) garde sa propre mémoire. */
    public String chat(String question, String conversation) {
        return requete(question, conversation).call().content();
    }

    public Flux<String> chatStream(String question, String conversation) {
        return requete(question, conversation).stream().content();
    }

    private ChatClient.ChatClientRequestSpec requete(String question, String conversation) {
        return chatClient.prompt()
                .user(question)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversation));
    }
}
