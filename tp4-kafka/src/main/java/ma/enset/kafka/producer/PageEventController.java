package ma.enset.kafka.producer;

import ma.enset.kafka.events.PageEvent;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Service Producer : publie un événement dans le topic demandé, à la demande (REST). */
@RestController
public class PageEventController {
    private final StreamBridge streamBridge;

    public PageEventController(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @GetMapping("/publish/{topic}/{page}")
    public PageEvent publier(@PathVariable String topic, @PathVariable String page) {
        PageEvent evenement = PageEvent.aleatoire(page);
        streamBridge.send(topic, evenement);
        return evenement;
    }
}
