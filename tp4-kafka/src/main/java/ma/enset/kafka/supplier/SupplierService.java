package ma.enset.kafka.supplier;

import java.util.Random;
import java.util.function.Supplier;
import ma.enset.kafka.events.PageEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;

/** Service Supplier : génère des visites en continu vers le topic R2. */
@Configuration
public class SupplierService {

    @Bean
    public Supplier<Message<PageEvent>> pageEventSupplier() {
        return () -> {
            PageEvent evenement = PageEvent.aleatoire(new Random().nextBoolean() ? "P1" : "P2");
            return MessageBuilder.withPayload(evenement)
                    .setHeader(KafkaHeaders.KEY, evenement.name().getBytes())
                    .build();
        };
    }
}
