package ma.enset.compte.commands;

import java.math.BigDecimal;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreditAccountCommand(@TargetAggregateIdentifier String id, BigDecimal montant, String devise) {}
