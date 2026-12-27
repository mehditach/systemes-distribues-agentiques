package ma.enset.kafka.consumer;

import java.util.function.Consumer;
import ma.enset.kafka.events.PageEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Service Consumer : affiche les événements reçus du topic R1. */
@Configuration
public class ConsumerService {
    private static final Logger journal = LoggerFactory.getLogger(ConsumerService.class);

    @Bean
    public Consumer<PageEvent> pageEventConsumer() {
        return evenement -> journal.info("Événement reçu : {}", evenement);
    }
}
