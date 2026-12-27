package ma.enset.compte.events;

import java.math.BigDecimal;

public record AccountCreditedEvent(String id, BigDecimal montant, String devise) {}
