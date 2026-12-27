package ma.enset.compte.commands;

import java.math.BigDecimal;
import ma.enset.compte.common.AccountStatus;
import ma.enset.compte.events.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

/** Agrégat : les @CommandHandler décident, les @EventSourcingHandler font évoluer l'état. */
@Aggregate
public class AccountAggregate {
    @AggregateIdentifier
    private String id;
    private BigDecimal solde;
    private AccountStatus statut;

    protected AccountAggregate() {
        // requis par Axon pour reconstruire l'agrégat à partir des événements
    }

    @CommandHandler
    public AccountAggregate(AddAccountCommand commande) {
        if (commande.soldeInitial() == null || commande.soldeInitial().signum() < 0)
            throw new IllegalArgumentException("Le solde initial ne peut pas être négatif");
        apply(new AccountCreatedEvent(commande.id(), commande.soldeInitial(), commande.devise(), AccountStatus.CREE));
        apply(new AccountActivatedEvent(commande.id(), AccountStatus.ACTIVE));
    }

    @CommandHandler
    public void traiter(CreditAccountCommand commande) {
        verifierOperation(commande.montant());
        apply(new AccountCreditedEvent(id, commande.montant(), commande.devise()));
    }

    @CommandHandler
    public void traiter(DebitAccountCommand commande) {
        verifierOperation(commande.montant());
        if (solde.compareTo(commande.montant()) < 0) throw new IllegalStateException("Solde insuffisant");
        apply(new AccountDebitedEvent(id, commande.montant(), commande.devise()));
    }

    @CommandHandler
    public void traiter(UpdateAccountStatusCommand commande) {
        if (commande.statut() == null || commande.statut() == statut)
            throw new IllegalStateException("Nouveau statut invalide");
        apply(new AccountStatusUpdatedEvent(id, statut, commande.statut()));
    }

    private void verifierOperation(BigDecimal montant) {
        if (statut != AccountStatus.ACTIVE) throw new IllegalStateException("Le compte n'est pas activé");
        if (montant == null || montant.signum() <= 0) throw new IllegalArgumentException("Le montant doit être positif");
    }

    @EventSourcingHandler
    void evoluer(AccountCreatedEvent e) {
        id = e.id();
        solde = e.soldeInitial();
        statut = e.statut();
    }

    @EventSourcingHandler
    void evoluer(AccountActivatedEvent e) {
        statut = e.statut();
    }

    @EventSourcingHandler
    void evoluer(AccountCreditedEvent e) {
        solde = solde.add(e.montant());
    }

    @EventSourcingHandler
    void evoluer(AccountDebitedEvent e) {
        solde = solde.subtract(e.montant());
    }

    @EventSourcingHandler
    void evoluer(AccountStatusUpdatedEvent e) {
        statut = e.nouveauStatut();
    }
}
