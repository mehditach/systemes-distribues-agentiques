package ma.enset.inventory;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import ma.enset.inventory.entities.Product;
import ma.enset.inventory.repositories.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    /** Publie les outils sur le serveur MCP. */
    @Bean
    ToolCallbackProvider outilsMcp(ma.enset.inventory.mcp.OutilsProduits outils) {
        return MethodToolCallbackProvider.builder().toolObjects(outils).build();
    }

    @Bean
    RepositoryRestConfigurer exposerIds() {
        return RepositoryRestConfigurer.withConfig((RepositoryRestConfiguration c) -> c.exposeIdsFor(Product.class));
    }

    @Bean
    CommandLineRunner initialiser(ProductRepository repository) {
        return args -> {
            repository.save(new Product("P01", "Ordinateur", 8000, 10));
            repository.save(new Product("P02", "Imprimante", 1500, 5));
            repository.save(new Product("P03", "Clavier", 200, 40));
        };
    }
}
