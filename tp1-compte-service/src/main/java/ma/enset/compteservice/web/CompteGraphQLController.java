package ma.enset.compteservice.web;

import lombok.RequiredArgsConstructor;
import ma.enset.compteservice.dto.CompteRequestDTO;
import ma.enset.compteservice.dto.CompteResponseDTO;
import ma.enset.compteservice.services.CompteService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CompteGraphQLController {

    private final CompteService service;

    @QueryMapping
    public List<CompteResponseDTO> comptes() {
        return service.listerComptes();
    }

    @QueryMapping
    public CompteResponseDTO compte(@Argument String id) {
        return service.consulterCompte(id);
    }

    @MutationMapping
    public CompteResponseDTO ajouterCompte(@Argument CompteRequestDTO compte) {
        return service.ajouterCompte(compte);
    }

    @MutationMapping
    public CompteResponseDTO modifierCompte(@Argument String id, @Argument CompteRequestDTO compte) {
        return service.modifierCompte(id, compte);
    }

    @MutationMapping
    public boolean supprimerCompte(@Argument String id) {
        service.supprimerCompte(id);
        return true;
    }
}
