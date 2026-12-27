package ma.enset.compteservice.mappers;

import ma.enset.compteservice.dto.CompteResponseDTO;
import ma.enset.compteservice.entities.Compte;
import org.springframework.stereotype.Component;

@Component
public class CompteMapper {
    public CompteResponseDTO versDTO(Compte compte) {
        return new CompteResponseDTO(compte.getId(), compte.getDateCreation(), compte.getSolde(),
                compte.getDevise(), compte.getType());
    }
}
