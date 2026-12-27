package ma.enset.ebank.account.services;

import feign.FeignException;
import jakarta.transaction.Transactional;
import ma.enset.ebank.account.clients.CustomerRestClient;
import ma.enset.ebank.account.entities.AccountOperation;
import ma.enset.ebank.account.entities.AccountType;
import ma.enset.ebank.account.entities.BankAccount;
import ma.enset.ebank.account.entities.OperationType;
import ma.enset.ebank.account.model.Customer;
import ma.enset.ebank.account.repositories.AccountOperationRepository;
import ma.enset.ebank.account.repositories.BankAccountRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Couche métier des comptes. Les annotations @McpTool exposent ces méthodes à l'agent IA. */
@Service
@Transactional
public class EbankService {

    private final BankAccountRepository comptes;
    private final AccountOperationRepository operations;
    private final CustomerRestClient clients;

    public EbankService(BankAccountRepository comptes, AccountOperationRepository operations,
                        CustomerRestClient clients) {
        this.comptes = comptes;
        this.operations = operations;
        this.clients = clients;
    }

    @McpTool(description = "Liste tous les comptes bancaires avec leur solde (en MAD) et l'identifiant du client")
    public List<BankAccount> getAllBankAccounts() {
        return comptes.findAll();
    }

    @McpTool(description = "Liste les comptes bancaires d'un client")
    public List<BankAccount> getAccountsOfCustomer(
            @McpToolParam(description = "Identifiant du client, ex : 1") Long customerId) {
        return comptes.findByCustomerId(customerId);
    }

    @McpTool(description = "Détails d'un compte bancaire : solde, type et informations du client")
    public BankAccount getBankAccountById(@McpToolParam(description = "Identifiant du compte") String accountId) {
        BankAccount compte = charger(accountId);
        compte.setCustomer(clients.getCustomerById(compte.getCustomerId()));
        return compte;
    }

    @McpTool(description = "Relevé : liste des opérations d'un compte, de la plus récente à la plus ancienne")
    public List<AccountOperation> getOperations(@McpToolParam(description = "Identifiant du compte") String accountId) {
        charger(accountId);
        return operations.findByAccountIdOrderByIdDesc(accountId);
    }

    @McpTool(description = "Crée un compte bancaire pour un client existant")
    public BankAccount createAccount(
            @McpToolParam(description = "Identifiant du client") Long customerId,
            @McpToolParam(description = "Solde initial en MAD") BigDecimal balance,
            @McpToolParam(description = "CURRENT_ACCOUNT ou SAVING_ACCOUNT") AccountType type) {
        if (customerId == null || type == null || balance == null || balance.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client, type et solde positif obligatoires");
        }
        // Les bases sont séparées : c'est le code qui vérifie que le client existe
        Customer client = verifierClient(customerId);
        BankAccount compte = comptes.save(BankAccount.builder()
                .id(UUID.randomUUID().toString()).createdAt(Instant.now())
                .balance(balance).type(type).customerId(customerId).build());
        compte.setCustomer(client);
        return compte;
    }

    @McpTool(description = "Versement (dépôt d'argent) sur un compte")
    public BankAccount credit(@McpToolParam(description = "Identifiant du compte") String accountId,
                              @McpToolParam(description = "Montant en MAD") BigDecimal amount) {
        return enregistrer(accountId, OperationType.CREDIT, amount, "Versement");
    }

    @McpTool(description = "Retrait d'argent d'un compte")
    public BankAccount debit(@McpToolParam(description = "Identifiant du compte") String accountId,
                             @McpToolParam(description = "Montant en MAD") BigDecimal amount) {
        return enregistrer(accountId, OperationType.DEBIT, amount, "Retrait");
    }

    @McpTool(description = "Virement d'un compte vers un autre compte")
    public String transfer(@McpToolParam(description = "Compte à débiter") String sourceId,
                           @McpToolParam(description = "Compte à créditer") String destinationId,
                           @McpToolParam(description = "Montant en MAD") BigDecimal amount) {
        if (sourceId.equals(destinationId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Les deux comptes doivent être différents");
        }
        // Une seule transaction : si une étape échoue, tout est annulé
        BankAccount source = enregistrer(sourceId, OperationType.DEBIT, amount, "Virement vers " + destinationId);
        BankAccount destination = enregistrer(destinationId, OperationType.CREDIT, amount, "Virement de " + sourceId);
        return "Virement de " + amount + " MAD effectué. Nouveaux soldes : " + sourceId + " = "
                + source.getBalance() + " MAD, " + destinationId + " = " + destination.getBalance() + " MAD";
    }

    private BankAccount enregistrer(String accountId, OperationType type, BigDecimal montant, String libelle) {
        if (montant == null || montant.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le montant doit être positif");
        }
        BankAccount compte = charger(accountId);
        if (type == OperationType.DEBIT && compte.getBalance().compareTo(montant) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solde insuffisant");
        }
        compte.setBalance(type == OperationType.CREDIT
                ? compte.getBalance().add(montant) : compte.getBalance().subtract(montant));
        operations.save(AccountOperation.builder()
                .accountId(accountId).date(Instant.now()).type(type).amount(montant).label(libelle).build());
        return compte;
    }

    private BankAccount charger(String accountId) {
        return comptes.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte introuvable : " + accountId));
    }

    private Customer verifierClient(Long customerId) {
        try {
            Customer client = clients.getCustomerById(customerId);
            if ("non disponible".equals(client.name())) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Service clients indisponible : compte non créé");
            }
            return client;
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable : " + customerId);
        }
    }
}
