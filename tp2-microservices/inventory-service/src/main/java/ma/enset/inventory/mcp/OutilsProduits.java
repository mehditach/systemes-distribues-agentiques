package ma.enset.inventory.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.inventory.entities.Product;
import ma.enset.inventory.repositories.ProductRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP du service produits. */
@Component
@RequiredArgsConstructor
public class OutilsProduits {
    private final ProductRepository repository;

    @Tool(description = "Liste tous les produits avec leur prix en MAD et la quantité en stock")
    public List<Product> listerProduits() {
        return repository.findAll();
    }
}
