package ma.enset.compte.query;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.compte.common.TypeOperation;

@Entity
@Getter @Setter @NoArgsConstructor
public class AccountOperation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant date;
    private BigDecimal montant;
    @Enumerated(EnumType.STRING)
    private TypeOperation type;
    @ManyToOne(fetch = FetchType.LAZY)
    private Account compte;
}
