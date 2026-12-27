package ma.enset.ebank.account.clients;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import ma.enset.ebank.account.model.Customer;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Client REST déclaratif vers customer-service, protégé par un disjoncteur. */
@FeignClient(name = "customer-service")
public interface CustomerRestClient {

    @GetMapping("/customers/{id}")
    @CircuitBreaker(name = "customerService", fallbackMethod = "clientParDefaut")
    Customer getCustomerById(@PathVariable("id") Long id);

    /** Réponse de secours quand customer-service est indisponible. */
    default Customer clientParDefaut(Long id, Exception e) {
        if (e instanceof FeignException.NotFound introuvable) throw introuvable;
        return new Customer(id, "non disponible", "non disponible");
    }
}
