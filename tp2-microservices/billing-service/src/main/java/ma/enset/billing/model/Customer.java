package ma.enset.billing.model;

/** Client tel que renvoyé par customer-service. */
public record Customer(Long id, String name, String email) {
}
