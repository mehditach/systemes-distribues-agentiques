package ma.enset.kafka.analytics;

import java.time.Duration;
import java.util.function.Function;
import ma.enset.kafka.events.PageEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;

/** Data Analytics en temps réel : nombre de visites par page sur les 5 dernières secondes. */
@Configuration
public class AnalyticsService {
    public static final String MAGASIN = "compteur-pages";
    public static final Duration FENETRE = Duration.ofSeconds(5);

    @Bean
    public Function<KStream<String, PageEvent>, KStream<String, Long>> pageEventAnalytics() {
        return entree -> entree
                .filter((cle, e) -> e.duration() > 100)
                .map((cle, e) -> new KeyValue<>(e.name(), e.duration()))
                .groupByKey(Grouped.with(Serdes.String(), Serdes.Long()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(FENETRE))
                .count(Materialized.as(MAGASIN))
                .toStream()
                .map((fenetre, total) -> new KeyValue<>(fenetre.key(), total));
    }

    @Bean
    public JsonSerde<PageEvent> pageEventSerde() {
        return new JsonSerde<>(PageEvent.class);
    }
}
