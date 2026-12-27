package ma.enset.compteservice.entities;

import ma.enset.compteservice.enums.TypeCompte;
import org.springframework.data.rest.core.config.Projection;

/** Vue réduite d'un compte : /data/comptes?projection=resume */
@Projection(name = "resume", types = Compte.class)
public interface CompteProjection {
    String getId();
    double getSolde();
    TypeCompte getType();
}
