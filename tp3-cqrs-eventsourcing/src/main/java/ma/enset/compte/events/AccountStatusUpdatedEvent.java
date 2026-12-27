package ma.enset.compte.events;

import ma.enset.compte.common.AccountStatus;

public record AccountStatusUpdatedEvent(String id, AccountStatus ancienStatut, AccountStatus nouveauStatut) {}
