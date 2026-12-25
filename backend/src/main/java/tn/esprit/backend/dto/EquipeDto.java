package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Equipe;

// Only the fields a client is allowed to send.
public record EquipeDto(Long id, String nom, String specialite, EntrepriseDto entreprise) {

    public Equipe toEntity() {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite(specialite);
        e.setEntreprise(entreprise == null ? null : entreprise.toEntity());
        return e;
    }
}
