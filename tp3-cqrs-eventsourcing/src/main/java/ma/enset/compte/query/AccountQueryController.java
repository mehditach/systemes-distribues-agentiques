package ma.enset.compte.query;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import ma.enset.compte.query.Requetes.*;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/** Côté lecture : les requêtes passent par le QueryGateway. */
@RestController
@RequestMapping("/query/accounts")
public class AccountQueryController {
    private final QueryGateway queryGateway;

    public AccountQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<CompteDto>> tous() {
        return queryGateway.query(new GetAllAccountsQuery(), ListeComptes.class).thenApply(ListeComptes::comptes);
    }

    @GetMapping("/{id}/releve")
    public CompletableFuture<Releve> releve(@PathVariable String id) {
        return queryGateway.query(new GetAccountStatementQuery(id), Releve.class);
    }

    /** Flux SSE : chaque nouveau crédit ou débit est envoyé au navigateur. */
    @GetMapping(value = "/{id}/watch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<OperationDto> suivre(@PathVariable String id) {
        SubscriptionQueryResult<OperationDto, OperationDto> resultat = queryGateway.subscriptionQuery(
                new WatchAccountQuery(id),
                ResponseTypes.instanceOf(OperationDto.class),
                ResponseTypes.instanceOf(OperationDto.class));
        return resultat.updates().doFinally(signal -> resultat.close());
    }
}
