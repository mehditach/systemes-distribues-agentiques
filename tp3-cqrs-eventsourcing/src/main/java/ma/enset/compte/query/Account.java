package ma.enset.compte.query;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.compte.common.AccountStatus;

@Entity
@Getter @Setter @NoArgsConstructor
public class Account {
    @Id
    private String id;
    private BigDecimal solde;
    private String devise;
    @Enumerated(EnumType.STRING)
    private AccountStatus statut;
    private Instant dateCreation;
}
