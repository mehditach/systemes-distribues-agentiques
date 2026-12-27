package ma.enset.kafka.events;

import java.util.Date;
import java.util.Random;

/** Visite d'une page par un utilisateur. */
public record PageEvent(String name, String user, Date date, long duration) {

    public static PageEvent aleatoire(String page) {
        Random hasard = new Random();
        return new PageEvent(page, hasard.nextBoolean() ? "U1" : "U2", new Date(), 10 + hasard.nextInt(5000));
    }
}
