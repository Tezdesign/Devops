package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Entreprise;

// Only the fields a client is allowed to send.
public record EntrepriseDto(Long id, String nom, String adresse) {

    public Entreprise toEntity() {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse(adresse);
        return e;
    }
}
