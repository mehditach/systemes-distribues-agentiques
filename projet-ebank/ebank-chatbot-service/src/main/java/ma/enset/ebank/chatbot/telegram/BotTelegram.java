package ma.enset.ebank.chatbot.telegram;

import com.fasterxml.jackson.databind.JsonNode;
import ma.enset.ebank.chatbot.agents.EbankAIAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** Client Telegram (long polling). Actif seulement si TELEGRAM_BOT_TOKEN est défini. */
@Component
public class BotTelegram {

    private static final Logger log = LoggerFactory.getLogger(BotTelegram.class);
    private final EbankAIAgent agent;
    private final String token;

    public BotTelegram(EbankAIAgent agent, @Value("${TELEGRAM_BOT_TOKEN:}") String token) {
        this.agent = agent;
        this.token = token.trim();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void demarrer() {
        if (token.isEmpty()) {
            log.info("Bot Telegram désactivé (aucun token)");
            return;
        }
        Thread fil = new Thread(this::ecouter, "bot-telegram");
        fil.setDaemon(true);
        fil.start();
    }

    private void ecouter() {
        RestClient api = RestClient.create("https://api.telegram.org/bot" + token);
        long suivant = 0;
        log.info("Bot Telegram démarré");
        while (true) {
            try {
                JsonNode reponse = api.get().uri("/getUpdates?timeout=30&offset=" + suivant)
                        .retrieve().body(JsonNode.class);
                for (JsonNode maj : reponse.path("result")) {
                    suivant = maj.path("update_id").asLong() + 1;
                    String texte = maj.path("message").path("text").asText("");
                    long chat = maj.path("message").path("chat").path("id").asLong();
                    if (texte.isBlank()) continue;
                    String retour = agent.chat(texte, "telegram-" + chat);
                    api.post().uri("/sendMessage").body(Map.of("chat_id", chat, "text", retour))
                            .retrieve().toBodilessEntity();
                    log.info("Message Telegram traité");
                }
            } catch (Exception e) {
                // Le message d'erreur peut contenir l'adresse avec le token : on ne l'écrit pas
                log.warn("Erreur Telegram : {}", e.getClass().getSimpleName());
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException i) {
                    return;
                }
            }
        }
    }
}
