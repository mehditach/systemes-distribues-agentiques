package ma.enset.kafka.analytics;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.cloud.stream.binder.kafka.streams.InteractiveQueryService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Envoie chaque seconde au navigateur (SSE) les compteurs lus dans le state store. */
@RestController
public class AnalyticsController {
    private final InteractiveQueryService requetes;

    public AnalyticsController(InteractiveQueryService requetes) {
        this.requetes = requetes;
    }

    @GetMapping(value = "/analytics", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter analytics() {
        SseEmitter emetteur = new SseEmitter(0L);
        Thread.ofVirtual().start(() -> {
            try {
                while (true) {
                    emetteur.send(compteurs());
                    Thread.sleep(1000);
                }
            } catch (Exception fin) {
                emetteur.completeWithError(fin); // navigateur fermé ou magasin indisponible
            }
        });
        return emetteur;
    }

    private Map<String, Long> compteurs() {
        ReadOnlyWindowStore<String, Long> magasin = requetes.getQueryableStore(
                AnalyticsService.MAGASIN, QueryableStoreTypes.windowStore());
        Map<String, Long> totaux = new TreeMap<>(Map.of("P1", 0L, "P2", 0L));
        Instant maintenant = Instant.now();
        try (var fenetres = magasin.fetchAll(maintenant.minus(Duration.ofSeconds(5)), maintenant)) {
            fenetres.forEachRemaining(f -> totaux.put(f.key.key(), f.value));
        }
        return totaux;
    }
}
