package ma.enset.compte.events;

import java.math.BigDecimal;
import ma.enset.compte.common.AccountStatus;

public record AccountCreatedEvent(String id, BigDecimal soldeInitial, String devise, AccountStatus statut) {}
