package ma.enset.ebank.customer.controllers;

import jakarta.validation.Valid;
import ma.enset.ebank.customer.entities.Customer;
import ma.enset.ebank.customer.services.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CustomerRestController {

    private final CustomerService service;

    public CustomerRestController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/customers")
    public List<Customer> tous() {
        return service.getAllCustomers();
    }

    @GetMapping("/customers/{id}")
    public Customer un(@PathVariable Long id) {
        return service.findCustomerById(id);
    }

    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.CREATED)
    public Customer ajouter(@Valid @RequestBody Customer customer) {
        return service.addCustomer(customer.getName(), customer.getEmail());
    }
}
