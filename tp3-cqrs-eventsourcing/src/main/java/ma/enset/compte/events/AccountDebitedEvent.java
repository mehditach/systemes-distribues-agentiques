package ma.enset.compte.events;

import java.math.BigDecimal;

public record AccountDebitedEvent(String id, BigDecimal montant, String devise) {}
