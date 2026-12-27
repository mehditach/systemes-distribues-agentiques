package ma.enset.agent;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AgentController {

    private final AgentService agent;

    public AgentController(AgentService agent) {
        this.agent = agent;
    }

    @GetMapping(value = "/chat", produces = "text/plain;charset=UTF-8")
    public String discuter(@RequestParam String message,
                           @RequestParam(defaultValue = "defaut") String conversation) {
        return agent.repondre(message, conversation);
    }
}
