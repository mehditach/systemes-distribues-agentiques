package ma.enset.compte.query;

import java.math.BigDecimal;
import java.time.Instant;
import ma.enset.compte.common.TypeOperation;
import ma.enset.compte.events.*;
import ma.enset.compte.query.Requetes.*;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Projette les événements dans la base de lecture. */
@Service
@Transactional
public class AccountEventHandler {
    private final AccountRepository comptes;
    private final AccountOperationRepository operations;
    private final QueryUpdateEmitter emetteur;

    public AccountEventHandler(AccountRepository comptes, AccountOperationRepository operations, QueryUpdateEmitter emetteur) {
        this.comptes = comptes;
        this.operations = operations;
        this.emetteur = emetteur;
    }

    @EventHandler
    public void quand(AccountCreatedEvent e, @Timestamp Instant date) {
        Account compte = new Account();
        compte.setId(e.id());
        compte.setSolde(e.soldeInitial());
        compte.setDevise(e.devise());
        compte.setStatut(e.statut());
        compte.setDateCreation(date);
        comptes.save(compte);
    }

    @EventHandler
    public void quand(AccountActivatedEvent e) {
        comptes.findById(e.id()).orElseThrow().setStatut(e.statut());
    }

    @EventHandler
    public void quand(AccountStatusUpdatedEvent e) {
        comptes.findById(e.id()).orElseThrow().setStatut(e.nouveauStatut());
    }

    @EventHandler
    public void quand(AccountCreditedEvent e, @Timestamp Instant date) {
        enregistrer(e.id(), e.montant(), TypeOperation.CREDIT, date);
    }

    @EventHandler
    public void quand(AccountDebitedEvent e, @Timestamp Instant date) {
        enregistrer(e.id(), e.montant(), TypeOperation.DEBIT, date);
    }

    private void enregistrer(String id, BigDecimal montant, TypeOperation type, Instant date) {
        Account compte = comptes.findById(id).orElseThrow();
        compte.setSolde(type == TypeOperation.CREDIT ? compte.getSolde().add(montant) : compte.getSolde().subtract(montant));
        AccountOperation operation = new AccountOperation();
        operation.setCompte(compte);
        operation.setMontant(montant);
        operation.setType(type);
        operation.setDate(date);
        operations.save(operation);
        // Pousse l'opération vers les clients abonnés (temps réel)
        emetteur.emit(WatchAccountQuery.class, q -> q.id().equals(id),
                new OperationDto(date, montant, type, compte.getSolde()));
    }
}
