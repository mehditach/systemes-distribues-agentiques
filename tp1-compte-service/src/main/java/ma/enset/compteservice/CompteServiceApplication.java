package ma.enset.compteservice;

import ma.enset.compteservice.entities.Compte;
import ma.enset.compteservice.enums.TypeCompte;
import ma.enset.compteservice.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.UUID;

@SpringBootApplication
public class CompteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompteServiceApplication.class, args);
    }

    /** Insère des comptes de démonstration au démarrage. */
    @Bean
    CommandLineRunner initialiser(CompteRepository repository) {
        return args -> {
            for (int i = 1; i <= 10; i++) {
                repository.save(Compte.builder()
                        .id(UUID.randomUUID().toString())
                        .dateCreation(LocalDate.now())
                        .solde(Math.round(10000 + Math.random() * 90000))
                        .type(i % 2 == 0 ? TypeCompte.COMPTE_COURANT : TypeCompte.COMPTE_EPARGNE)
                        .devise("MAD")
                        .build());
            }
        };
    }
}
