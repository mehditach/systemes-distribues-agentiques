package ma.enset.compteservice.dto;

import ma.enset.compteservice.enums.TypeCompte;

import java.time.LocalDate;

/** Données renvoyées au client. */
public record CompteResponseDTO(String id, LocalDate dateCreation, double solde, String devise, TypeCompte type) {
}
