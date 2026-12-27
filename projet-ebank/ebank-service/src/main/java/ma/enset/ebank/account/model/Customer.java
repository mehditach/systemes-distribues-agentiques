package ma.enset.ebank.account.model;

/** Vue du client renvoyée par customer-service (ce n'est pas une entité JPA). */
public record Customer(Long id, String name, String email) {
}
