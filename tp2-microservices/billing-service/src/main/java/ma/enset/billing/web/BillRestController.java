package ma.enset.billing.web;

import lombok.RequiredArgsConstructor;
import ma.enset.billing.clients.CustomerClient;
import ma.enset.billing.clients.ProductClient;
import ma.enset.billing.entities.Bill;
import ma.enset.billing.repositories.BillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillRestController {

    private final BillRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    @GetMapping
    public List<Bill> lister() {
        return repository.findAll().stream().map(this::completer).toList();
    }

    @GetMapping("/{id}")
    public Bill consulter(@PathVariable Long id) {
        return repository.findById(id).map(this::completer)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable"));
    }

    /** Ajoute le détail du client et des produits via OpenFeign. */
    private Bill completer(Bill facture) {
        facture.setCustomer(customerClient.trouver(facture.getCustomerId()));
        facture.getProductItems().forEach(l -> l.setProduct(productClient.trouver(l.getProductId())));
        return facture;
    }
}
