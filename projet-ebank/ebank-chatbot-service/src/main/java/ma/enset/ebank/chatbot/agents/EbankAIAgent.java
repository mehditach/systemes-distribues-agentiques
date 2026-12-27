package ma.enset.ebank.chatbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import reactor.core.publisher.Flux;

/** Agent IA : le modèle choisit les outils MCP à appeler. */
@Service
public class EbankAIAgent {

    private final ChatClient chatClient;
    private final String modele;

    public EbankAIAgent(ChatClient.Builder builder, ToolCallbackProvider outils,
                        @Value("${spring.ai.model.chat:ollama}") String modele) {
        this.modele = modele;
        this.chatClient = builder
                .defaultSystem("""
                        Tu es l'assistant d'une banque. Réponds brièvement, dans la langue de la question.
                        Utilise toujours les outils pour obtenir les clients et les comptes. N'invente rien.
                        Les montants sont en dirhams marocains (MAD).
                        Ne fais un versement, un retrait, un virement ou un ajout que si l'utilisateur le demande.
                        Seulement si la question n'a aucun rapport avec la banque, réponds : JE NE SAIS PAS
                        Exception : si l'utilisateur a envoyé une photo, réponds à ses questions sur cette photo.
                        """)
                .defaultToolCallbacks(outils)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
                .build();
    }

    /** Chaque conversation (web, Telegram, Discord) garde sa propre mémoire. */
    public String chat(String question, String conversation) {
        return requete(question, conversation).call().content();
    }

    /** Question sur une photo (modèle multimodal). La photo reste en mémoire pour les questions suivantes. */
    public String chatPhoto(String question, byte[] photo, String conversation) {
        return chatClient.prompt()
                .user(u -> u.text(question).media(MimeTypeUtils.IMAGE_JPEG, new ByteArrayResource(photo)))
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversation))
                .call().content();
    }

    /** Le petit modèle Ollama utilisé ici ne lit pas les images. */
    public boolean litLesPhotos() {
        return !"ollama".equals(modele);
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
