package ma.enset.ebank.chatbot.discord;

import ma.enset.ebank.chatbot.agents.EbankAIAgent;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Client Discord. Actif seulement si DISCORD_BOT_TOKEN est défini. */
@Component
public class BotDiscord extends ListenerAdapter {

    private static final Logger log = LoggerFactory.getLogger(BotDiscord.class);
    private final EbankAIAgent agent;
    private final String token;
    private JDA jda;

    public BotDiscord(EbankAIAgent agent, @Value("${DISCORD_BOT_TOKEN:}") String token) {
        this.agent = agent;
        this.token = token.trim();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void demarrer() {
        if (token.isEmpty()) {
            log.info("Bot Discord désactivé (aucun token)");
            return;
        }
        try {
            jda = JDABuilder.createLight(token, GatewayIntent.GUILD_MESSAGES,
                            GatewayIntent.DIRECT_MESSAGES, GatewayIntent.MESSAGE_CONTENT)
                    .addEventListeners(this)
                    .build();
            log.info("Bot Discord démarré");
        } catch (Exception e) {
            log.warn("Connexion Discord impossible : {}", e.getClass().getSimpleName());
        }
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent evenement) {
        if (evenement.getAuthor().isBot()) return;
        // Sur un serveur, le bot ne répond que si on le mentionne ; en message privé, toujours
        if (evenement.isFromGuild()
                && !evenement.getMessage().getMentions().isMentioned(evenement.getJDA().getSelfUser(), Message.MentionType.USER)) return;
        String texte = evenement.getMessage().getContentDisplay().trim();
        if (texte.isEmpty()) return;
        evenement.getChannel().sendTyping().queue();
        String retour = agent.chat(texte, "discord-" + evenement.getChannel().getId());
        // Discord limite un message à 2000 caractères
        evenement.getChannel().sendMessage(retour.substring(0, Math.min(retour.length(), 2000))).queue();
        log.info("Message Discord traité");
    }
}
