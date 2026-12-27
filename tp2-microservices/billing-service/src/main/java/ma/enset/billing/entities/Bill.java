package ma.enset.billing.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.billing.model.Customer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity @Getter @Setter @NoArgsConstructor
public class Bill {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate billingDate;
    private Long customerId;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "bill_id")
    private List<ProductItem> productItems = new ArrayList<>();
    /** Non enregistré : rempli à partir de customer-service. */
    @Transient
    private Customer customer;
}
