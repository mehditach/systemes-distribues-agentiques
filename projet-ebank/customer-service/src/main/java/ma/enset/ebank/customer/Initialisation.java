package ma.enset.ebank.customer;

import ma.enset.ebank.customer.services.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Données de démonstration. */
@Configuration
public class Initialisation {
    @Bean
    CommandLineRunner clients(CustomerService service) {
        return args -> List.of("Mohamed", "Imane", "Yassine")
                .forEach(nom -> service.addCustomer(nom, nom.toLowerCase() + "@example.com"));
    }
}
