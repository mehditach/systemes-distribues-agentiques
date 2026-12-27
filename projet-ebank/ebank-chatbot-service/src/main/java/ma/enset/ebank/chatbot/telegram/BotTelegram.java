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
    private final String adresse;

    public BotTelegram(EbankAIAgent agent, @Value("${TELEGRAM_BOT_TOKEN:}") String token,
                       @Value("${telegram.api-url:https://api.telegram.org}") String adresse) {
        this.agent = agent;
        this.token = token.trim();
        this.adresse = adresse;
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
        RestClient api = RestClient.create(adresse + "/bot" + token);
        long suivant = 0;
        log.info("Bot Telegram démarré");
        while (true) {
            try {
                JsonNode reponse = api.get().uri("/getUpdates?timeout=30&offset=" + suivant)
                        .retrieve().body(JsonNode.class);
                for (JsonNode maj : reponse.path("result")) {
                    suivant = maj.path("update_id").asLong() + 1;
                    JsonNode message = maj.path("message");
                    // Le texte d'une photo est dans "caption"
                    String texte = message.path("text").asText(message.path("caption").asText(""));
                    JsonNode photos = message.path("photo");
                    if (texte.isBlank() && photos.isEmpty()) continue;
                    long chat = message.path("chat").path("id").asLong();
                    api.post().uri("/sendChatAction").body(Map.of("chat_id", chat, "action", "typing"))
                            .retrieve().toBodilessEntity();
                    String retour = repondre(api, texte, photos, "telegram-" + chat);
                    // Telegram limite un message à 4096 caractères
                    retour = retour.substring(0, Math.min(retour.length(), 4096));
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

    private String repondre(RestClient api, String texte, JsonNode photos, String conversation) {
        try {
            if (photos.isEmpty()) return agent.chat(texte, conversation);
            if (!agent.litLesPhotos()) return "Le modèle actuel ne lit pas les photos.";
            // Telegram envoie plusieurs tailles : la dernière est la plus grande
            String fichier = photos.get(photos.size() - 1).path("file_id").asText();
            String chemin = api.get().uri("/getFile?file_id={id}", fichier)
                    .retrieve().body(JsonNode.class).path("result").path("file_path").asText();
            byte[] photo = RestClient.create(adresse + "/file/bot" + token).get().uri("/" + chemin)
                    .retrieve().body(byte[].class);
            return agent.chatPhoto(texte.isBlank() ? "Décris cette photo." : texte, photo, conversation);
        } catch (Exception e) {
            log.warn("Réponse impossible : {}", e.getClass().getSimpleName());
            return "Désolé, le chatbot ne répond pas pour le moment.";
        }
    }
}
