package ma.enset.ebank.customer.services;

import ma.enset.ebank.customer.entities.Customer;
import ma.enset.ebank.customer.repositories.CustomerRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Couche métier. Les annotations @McpTool exposent ces méthodes à l'agent IA. */
@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @McpTool(description = "Liste tous les clients de la banque")
    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    @McpTool(description = "Cherche un client par son identifiant numérique")
    public Customer findCustomerById(@McpToolParam(description = "Identifiant du client, ex : 1") Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable : " + id));
    }

    @McpTool(description = "Ajoute un nouveau client")
    public Customer addCustomer(@McpToolParam(description = "Nom du client") String name,
                                @McpToolParam(description = "Adresse e-mail du client") String email) {
        return repository.save(Customer.builder().name(name).email(email).build());
    }
}
