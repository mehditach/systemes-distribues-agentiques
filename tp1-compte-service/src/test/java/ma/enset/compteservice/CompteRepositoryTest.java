package ma.enset.compteservice;

import ma.enset.compteservice.entities.Compte;
import ma.enset.compteservice.enums.TypeCompte;
import ma.enset.compteservice.repositories.CompteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** Test de la couche DAO. */
@DataJpaTest
class CompteRepositoryTest {

    @Autowired
    private CompteRepository repository;

    @Test
    void enregistrerEtRechercherParType() {
        repository.deleteAll(); // retire les comptes de démonstration

        repository.save(new Compte("c1", LocalDate.now(), 500, TypeCompte.COMPTE_COURANT, "MAD"));
        repository.save(new Compte("c2", LocalDate.now(), 900, TypeCompte.COMPTE_EPARGNE, "MAD"));

        assertThat(repository.findById("c1")).isPresent();
        assertThat(repository.findByType(TypeCompte.COMPTE_EPARGNE))
                .extracting(Compte::getId)
                .containsExactly("c2");
    }
}
