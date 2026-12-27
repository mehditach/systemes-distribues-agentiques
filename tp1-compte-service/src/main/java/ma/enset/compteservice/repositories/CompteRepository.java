package ma.enset.compteservice.repositories;

import ma.enset.compteservice.entities.Compte;
import ma.enset.compteservice.enums.TypeCompte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;

@RepositoryRestResource
public interface CompteRepository extends JpaRepository<Compte, String> {

    /** Exposée sur /data/comptes/search/parType?type=COMPTE_COURANT */
    @RestResource(path = "parType")
    List<Compte> findByType(@Param("type") TypeCompte type);
}
