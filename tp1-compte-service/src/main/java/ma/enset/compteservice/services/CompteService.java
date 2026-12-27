package ma.enset.compteservice.services;

import ma.enset.compteservice.dto.CompteRequestDTO;
import ma.enset.compteservice.dto.CompteResponseDTO;

import java.util.List;

public interface CompteService {
    List<CompteResponseDTO> listerComptes();
    CompteResponseDTO consulterCompte(String id);
    CompteResponseDTO ajouterCompte(CompteRequestDTO demande);
    CompteResponseDTO modifierCompte(String id, CompteRequestDTO demande);
    void supprimerCompte(String id);
}
