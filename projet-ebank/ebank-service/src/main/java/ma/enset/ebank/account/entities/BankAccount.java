package ma.enset.ebank.account.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.ebank.account.model.Customer;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BankAccount {
    @Id
    private String id;
    private Instant createdAt;
    private BigDecimal balance;
    @Enumerated(EnumType.STRING)
    private AccountType type;
    private Long customerId;
    /** Non enregistré : vient de customer-service. */
    @Transient
    private Customer customer;
}
