package tn.esprit.backend.dto;

import tn.esprit.backend.entity.ProjetDetaille;

import java.time.LocalDate;

// Only the fields a client is allowed to send.
public record ProjetDetailleDto(Long id, String description, String technologie, Double coutProvisoire, LocalDate dateDebut) {

    public ProjetDetaille toEntity() {
        ProjetDetaille e = new ProjetDetaille();
        e.setId(id);
        e.setDescription(description);
        e.setTechnologie(technologie);
        e.setCoutProvisoire(coutProvisoire);
        e.setDateDebut(dateDebut);
        return e;
    }
}
