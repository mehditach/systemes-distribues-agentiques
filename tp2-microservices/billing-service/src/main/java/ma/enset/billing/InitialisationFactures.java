package ma.enset.billing;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.billing.clients.CustomerClient;
import ma.enset.billing.clients.ProductClient;
import ma.enset.billing.entities.Bill;
import ma.enset.billing.entities.ProductItem;
import ma.enset.billing.model.Product;
import ma.enset.billing.repositories.BillRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Crée des factures de démonstration dès que les deux autres services répondent. */
@Slf4j
@Component
@EnableAsync
@RequiredArgsConstructor
public class InitialisationFactures {

    private final BillRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void initialiser() throws InterruptedException {
        for (int essai = 1; essai <= 40; essai++) {
            try {
                for (long idClient = 1; idClient <= 3; idClient++) {
                    Bill facture = new Bill();
                    facture.setBillingDate(LocalDate.now());
                    facture.setCustomerId(customerClient.trouver(idClient).id());
                    for (String idProduit : new String[]{"P01", "P02"}) {
                        Product produit = productClient.trouver(idProduit);
                        ProductItem ligne = new ProductItem();
                        ligne.setProductId(produit.id());
                        ligne.setQuantity((int) idClient);
                        ligne.setUnitPrice(produit.price());
                        facture.getProductItems().add(ligne);
                    }
                    repository.save(facture);
                }
                log.info("Factures de démonstration créées");
                return;
            } catch (Exception e) {
                repository.deleteAll();
                log.info("Services pas encore disponibles, nouvel essai ({})", essai);
                Thread.sleep(3000);
            }
        }
    }
}
