package ma.enset.ebank.account.controllers;

import ma.enset.ebank.account.entities.AccountOperation;
import ma.enset.ebank.account.entities.AccountType;
import ma.enset.ebank.account.entities.BankAccount;
import ma.enset.ebank.account.services.EbankService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class EbankRestController {

    public record NouveauCompte(Long customerId, BigDecimal balance, AccountType type) {}
    public record Montant(BigDecimal amount) {}
    public record Virement(String sourceId, String destinationId, BigDecimal amount) {}

    private final EbankService service;

    public EbankRestController(EbankService service) {
        this.service = service;
    }

    @GetMapping("/accounts")
    public List<BankAccount> tous() {
        return service.getAllBankAccounts();
    }

    @GetMapping("/accounts/{id}")
    public BankAccount un(@PathVariable String id) {
        return service.getBankAccountById(id);
    }

    @GetMapping("/accounts/customer/{customerId}")
    public List<BankAccount> duClient(@PathVariable Long customerId) {
        return service.getAccountsOfCustomer(customerId);
    }

    @GetMapping("/accounts/{id}/operations")
    public List<AccountOperation> releve(@PathVariable String id) {
        return service.getOperations(id);
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public BankAccount creer(@RequestBody NouveauCompte c) {
        return service.createAccount(c.customerId(), c.balance(), c.type());
    }

    @PostMapping("/accounts/{id}/credit")
    public BankAccount versement(@PathVariable String id, @RequestBody Montant m) {
        return service.credit(id, m.amount());
    }

    @PostMapping("/accounts/{id}/debit")
    public BankAccount retrait(@PathVariable String id, @RequestBody Montant m) {
        return service.debit(id, m.amount());
    }

    @PostMapping("/accounts/transfer")
    public void virement(@RequestBody Virement v) {
        service.transfer(v.sourceId(), v.destinationId(), v.amount());
    }
}
