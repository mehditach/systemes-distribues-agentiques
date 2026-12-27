package ma.enset.compteservice.dto;

import ma.enset.compteservice.enums.TypeCompte;

/** Données reçues pour créer ou modifier un compte. */
public record CompteRequestDTO(Double solde, String devise, TypeCompte type) {
}
