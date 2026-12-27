package ma.enset.billing.clients;

import ma.enset.billing.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service")
public interface ProductClient {
    @GetMapping("/api/products/{id}")
    Product trouver(@PathVariable("id") String id);
}
