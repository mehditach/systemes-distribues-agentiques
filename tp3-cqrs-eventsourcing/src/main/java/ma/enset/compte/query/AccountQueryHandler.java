package ma.enset.compte.query;

import java.util.List;
import ma.enset.compte.query.Requetes.*;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Répond aux requêtes à partir de la base de lecture. */
@Service
@Transactional(readOnly = true)
public class AccountQueryHandler {
    private final AccountRepository comptes;
    private final AccountOperationRepository operations;

    public AccountQueryHandler(AccountRepository comptes, AccountOperationRepository operations) {
        this.comptes = comptes;
        this.operations = operations;
    }

    @QueryHandler
    public ListeComptes traiter(GetAllAccountsQuery requete) {
        return new ListeComptes(comptes.findAll().stream().map(CompteDto::de).toList());
    }

    @QueryHandler
    public Releve traiter(GetAccountStatementQuery requete) {
        Account compte = comptes.findById(requete.id())
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable"));
        List<OperationDto> lignes = operations.findByCompteIdOrderById(requete.id()).stream()
                .map(o -> new OperationDto(o.getDate(), o.getMontant(), o.getType(), null))
                .toList();
        return new Releve(CompteDto.de(compte), lignes);
    }

    @QueryHandler
    public OperationDto traiter(WatchAccountQuery requete) {
        return null; // pas de résultat initial : seules les nouvelles opérations sont envoyées
    }
}
