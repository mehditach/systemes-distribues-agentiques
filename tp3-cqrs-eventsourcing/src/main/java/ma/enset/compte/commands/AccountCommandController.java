package ma.enset.compte.commands;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import ma.enset.compte.common.AccountStatus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Côté écriture : chaque requête devient une commande envoyée par le CommandGateway. */
@RestController
@RequestMapping("/commands/accounts")
public class AccountCommandController {
    record NouveauCompte(BigDecimal soldeInitial, String devise) {}
    record Operation(BigDecimal montant, String devise) {}
    record Evenement(long numero, String type, Object contenu) {}

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public AccountCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping
    public CompletableFuture<String> creer(@RequestBody NouveauCompte demande) {
        String id = UUID.randomUUID().toString();
        return commandGateway.send(new AddAccountCommand(id, demande.soldeInitial(), demande.devise()))
                .thenApply(resultat -> id);
    }

    @PostMapping("/{id}/credit")
    public CompletableFuture<Void> crediter(@PathVariable String id, @RequestBody Operation o) {
        return commandGateway.send(new CreditAccountCommand(id, o.montant(), o.devise()));
    }

    @PostMapping("/{id}/debit")
    public CompletableFuture<Void> debiter(@PathVariable String id, @RequestBody Operation o) {
        return commandGateway.send(new DebitAccountCommand(id, o.montant(), o.devise()));
    }

    @PutMapping("/{id}/statut")
    public CompletableFuture<Void> modifierStatut(@PathVariable String id, @RequestParam AccountStatus statut) {
        return commandGateway.send(new UpdateAccountStatusCommand(id, statut));
    }

    /** Historique des événements d'un agrégat, lu dans l'Event Store. */
    @GetMapping("/{id}/evenements")
    public List<Evenement> evenements(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> new Evenement(e.getSequenceNumber(), e.getPayloadType().getSimpleName(), e.getPayload()))
                .toList();
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String erreur(Exception e) {
        Throwable cause = e.getCause() != null && e instanceof java.util.concurrent.CompletionException ? e.getCause() : e;
        return cause.getMessage();
    }
}
