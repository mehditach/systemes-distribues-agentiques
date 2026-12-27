package ma.enset.billing.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.billing.model.Product;

@Entity @Getter @Setter @NoArgsConstructor
public class ProductItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    private int quantity;
    private double unitPrice;
    /** Non enregistré : rempli à partir de inventory-service. */
    @Transient
    private Product product;
}
