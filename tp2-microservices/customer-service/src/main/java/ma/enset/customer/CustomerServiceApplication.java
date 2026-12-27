package ma.enset.customer;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import ma.enset.customer.entities.Customer;
import ma.enset.customer.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@SpringBootApplication
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    /** Ajoute l'identifiant dans les réponses JSON. */
    /** Publie les outils sur le serveur MCP. */
    @Bean
    ToolCallbackProvider outilsMcp(ma.enset.customer.mcp.OutilsClients outils) {
        return MethodToolCallbackProvider.builder().toolObjects(outils).build();
    }

    @Bean
    RepositoryRestConfigurer exposerIds() {
        return RepositoryRestConfigurer.withConfig((RepositoryRestConfiguration c) -> c.exposeIdsFor(Customer.class));
    }

    @Bean
    CommandLineRunner initialiser(CustomerRepository repository) {
        return args -> {
            repository.save(new Customer(null, "Amine", "amine@exemple.ma"));
            repository.save(new Customer(null, "Sara", "sara@exemple.ma"));
            repository.save(new Customer(null, "Youssef", "youssef@exemple.ma"));
        };
    }
}
