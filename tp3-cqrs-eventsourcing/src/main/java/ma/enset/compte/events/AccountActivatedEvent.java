package ma.enset.compte.events;

import ma.enset.compte.common.AccountStatus;

public record AccountActivatedEvent(String id, AccountStatus statut) {}
