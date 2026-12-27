package ma.enset.compteservice.services;

import lombok.RequiredArgsConstructor;
import ma.enset.compteservice.dto.CompteRequestDTO;
import ma.enset.compteservice.dto.CompteResponseDTO;
import ma.enset.compteservice.entities.Compte;
import ma.enset.compteservice.exceptions.CompteIntrouvableException;
import ma.enset.compteservice.mappers.CompteMapper;
import ma.enset.compteservice.repositories.CompteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class CompteServiceImpl implements CompteService {

    private final CompteRepository repository;
    private final CompteMapper mapper;

    @Override
    public List<CompteResponseDTO> listerComptes() {
        return repository.findAll().stream().map(mapper::versDTO).toList();
    }

    @Override
    public CompteResponseDTO consulterCompte(String id) {
        return mapper.versDTO(chercher(id));
    }

    @Override
    public CompteResponseDTO ajouterCompte(CompteRequestDTO demande) {
        Compte compte = Compte.builder()
                .id(UUID.randomUUID().toString())
                .dateCreation(LocalDate.now())
                .solde(demande.solde() == null ? 0 : demande.solde())
                .devise(demande.devise())
                .type(demande.type())
                .build();
        return mapper.versDTO(repository.save(compte));
    }

    /** Seuls les champs présents dans la demande sont modifiés. */
    @Override
    public CompteResponseDTO modifierCompte(String id, CompteRequestDTO demande) {
        Compte compte = chercher(id);
        if (demande.solde() != null) compte.setSolde(demande.solde());
        if (demande.devise() != null) compte.setDevise(demande.devise());
        if (demande.type() != null) compte.setType(demande.type());
        return mapper.versDTO(repository.save(compte));
    }

    @Override
    public void supprimerCompte(String id) {
        repository.delete(chercher(id));
    }

    private Compte chercher(String id) {
        return repository.findById(id).orElseThrow(() -> new CompteIntrouvableException(id));
    }
}
