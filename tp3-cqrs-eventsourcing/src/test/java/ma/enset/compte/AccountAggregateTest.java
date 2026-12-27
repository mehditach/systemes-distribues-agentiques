package ma.enset.compte;

import java.math.BigDecimal;
import ma.enset.compte.commands.*;
import ma.enset.compte.common.AccountStatus;
import ma.enset.compte.events.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.Test;

class AccountAggregateTest {
    private final AggregateTestFixture<AccountAggregate> banc = new AggregateTestFixture<>(AccountAggregate.class);
    private final BigDecimal cent = new BigDecimal("100");

    @Test
    void creationActiveLeCompte() {
        banc.givenNoPriorActivity()
                .when(new AddAccountCommand("c1", cent, "MAD"))
                .expectEvents(new AccountCreatedEvent("c1", cent, "MAD", AccountStatus.CREE),
                        new AccountActivatedEvent("c1", AccountStatus.ACTIVE));
    }

    @Test
    void debitRefuseSiSoldeInsuffisant() {
        banc.given(new AccountCreatedEvent("c1", cent, "MAD", AccountStatus.CREE),
                        new AccountActivatedEvent("c1", AccountStatus.ACTIVE))
                .when(new DebitAccountCommand("c1", new BigDecimal("500"), "MAD"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void creditRefuseSurCompteSuspendu() {
        banc.given(new AccountCreatedEvent("c1", cent, "MAD", AccountStatus.CREE),
                        new AccountStatusUpdatedEvent("c1", AccountStatus.ACTIVE, AccountStatus.SUSPENDU))
                .when(new CreditAccountCommand("c1", cent, "MAD"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }
}
