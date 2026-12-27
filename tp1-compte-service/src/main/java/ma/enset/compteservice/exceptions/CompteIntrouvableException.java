package ma.enset.compteservice.exceptions;

public class CompteIntrouvableException extends RuntimeException {
    public CompteIntrouvableException(String id) {
        super("Compte introuvable : " + id);
    }
}
