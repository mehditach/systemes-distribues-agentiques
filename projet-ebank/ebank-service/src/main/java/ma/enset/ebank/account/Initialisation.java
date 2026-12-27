package ma.enset.ebank.account;

import ma.enset.ebank.account.entities.AccountType;
import ma.enset.ebank.account.entities.BankAccount;
import ma.enset.ebank.account.repositories.BankAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Instant;

/** Données de démonstration : deux comptes pour chacun des trois clients. */
@Configuration
public class Initialisation {
    @Bean
    CommandLineRunner comptes(BankAccountRepository comptes) {
        return args -> {
            for (long client = 1; client <= 3; client++) {
                for (AccountType type : AccountType.values()) {
                    int numero = (int) ((client - 1) * 2 + type.ordinal() + 1);
                    comptes.save(BankAccount.builder()
                            .id("CPT-00" + numero).createdAt(Instant.now())
                            .balance(BigDecimal.valueOf(5000L * numero))
                            .type(type).customerId(client).build());
                }
            }
        };
    }
}
