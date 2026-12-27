package ma.enset.compte.query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import ma.enset.compte.common.AccountStatus;
import ma.enset.compte.common.TypeOperation;

/** Requêtes et DTO du côté lecture. */
public final class Requetes {
    public record GetAllAccountsQuery() {}
    public record GetAccountStatementQuery(String id) {}
    public record WatchAccountQuery(String id) {}

    public record CompteDto(String id, BigDecimal solde, String devise, AccountStatus statut, Instant dateCreation) {
        static CompteDto de(Account c) {
            return new CompteDto(c.getId(), c.getSolde(), c.getDevise(), c.getStatut(), c.getDateCreation());
        }
    }

    public record OperationDto(Instant date, BigDecimal montant, TypeOperation type, BigDecimal soldeApres) {}

    /** Enveloppe nécessaire pour que les éléments gardent leur type en JSON à travers Axon Server. */
    public record ListeComptes(List<CompteDto> comptes) {}

    public record Releve(CompteDto compte, List<OperationDto> operations) {}

    private Requetes() {}
}
