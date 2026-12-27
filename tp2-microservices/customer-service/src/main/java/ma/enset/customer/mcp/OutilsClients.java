package ma.enset.customer.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.customer.entities.Customer;
import ma.enset.customer.repositories.CustomerRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP du service clients. */
@Component
@RequiredArgsConstructor
public class OutilsClients {
    private final CustomerRepository repository;

    @Tool(description = "Liste tous les clients avec leur identifiant, nom et email")
    public List<Customer> listerClients() {
        return repository.findAll();
    }
}
