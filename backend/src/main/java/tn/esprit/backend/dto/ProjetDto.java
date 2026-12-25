package tn.esprit.backend.dto;

import tn.esprit.backend.entity.Projet;

// Only the fields a client is allowed to send.
public record ProjetDto(Long id, String sujet) {

    public Projet toEntity() {
        Projet e = new Projet();
        e.setId(id);
        e.setSujet(sujet);
        return e;
    }
}
