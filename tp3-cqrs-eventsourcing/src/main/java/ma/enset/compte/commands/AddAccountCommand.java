package ma.enset.compte.commands;

import java.math.BigDecimal;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record AddAccountCommand(@TargetAggregateIdentifier String id, BigDecimal soldeInitial, String devise) {}
