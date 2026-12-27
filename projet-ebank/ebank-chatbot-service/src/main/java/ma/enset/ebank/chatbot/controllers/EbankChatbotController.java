package ma.enset.ebank.chatbot.controllers;

import ma.enset.ebank.chatbot.agents.EbankAIAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class EbankChatbotController {

    private final EbankAIAgent agent;

    public EbankChatbotController(EbankAIAgent agent) {
        this.agent = agent;
    }

    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public String chat(@RequestParam String query, @RequestParam(defaultValue = "web") String conversation) {
        return agent.chat(query, conversation);
    }

    /** Réponse envoyée morceau par morceau, au rythme du modèle. */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public Flux<String> chatStream(@RequestParam String query,
                                   @RequestParam(defaultValue = "web") String conversation) {
        return agent.chatStream(query, conversation);
    }
}
