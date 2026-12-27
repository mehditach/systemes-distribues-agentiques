package ma.enset.compteservice.web;

import lombok.RequiredArgsConstructor;
import ma.enset.compteservice.dto.CompteRequestDTO;
import ma.enset.compteservice.dto.CompteResponseDTO;
import ma.enset.compteservice.services.CompteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comptes")
@RequiredArgsConstructor
public class CompteRestController {

    private final CompteService service;

    @GetMapping
    public List<CompteResponseDTO> lister() {
        return service.listerComptes();
    }

    @GetMapping("/{id}")
    public CompteResponseDTO consulter(@PathVariable String id) {
        return service.consulterCompte(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompteResponseDTO ajouter(@RequestBody CompteRequestDTO demande) {
        return service.ajouterCompte(demande);
    }

    @PutMapping("/{id}")
    public CompteResponseDTO modifier(@PathVariable String id, @RequestBody CompteRequestDTO demande) {
        return service.modifierCompte(id, demande);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable String id) {
        service.supprimerCompte(id);
    }
}
