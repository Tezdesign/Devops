package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.backend.dto.*;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.service.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Unit tests: services are mocked. They check the DTO mapping and the delegation.
class ControllersTest {

    @Test
    void entreprise() {
        IEntrepriseService service = mock(IEntrepriseService.class);
        EntrepriseController controller = new EntrepriseController(service);
        when(service.addEntreprise(any())).thenAnswer(i -> i.getArgument(0));
        when(service.updateEntreprise(any())).thenAnswer(i -> i.getArgument(0));
        when(service.getEntrepriseById(1L)).thenReturn(new Entreprise());
        when(service.getAllEntreprises()).thenReturn(List.of());
        EntrepriseDto dto = new EntrepriseDto(1L, "A", "Tunis");

        Entreprise added = controller.addEntreprise(dto);
        assertEquals("A", added.getNom());
        assertEquals("Tunis", added.getAdresse());
        assertEquals(1L, controller.updateEntreprise(dto).getId());
        assertNotNull(controller.getEntrepriseById(1L));
        assertTrue(controller.getAllEntreprises().isEmpty());
        controller.deleteEntreprise(1L);
        verify(service).deleteEntreprise(1L);
    }

    @Test
    void equipe() {
        IEquipeService service = mock(IEquipeService.class);
        EquipeController controller = new EquipeController(service);
        when(service.addEquipe(any())).thenAnswer(i -> i.getArgument(0));
        when(service.updateEquipe(any())).thenAnswer(i -> i.getArgument(0));
        EquipeDto dto = new EquipeDto(1L, "E", "dev", new EntrepriseDto(2L, "A", "Tunis"));

        Equipe added = controller.addEquipe(dto);
        assertEquals("dev", added.getSpecialite());
        assertEquals(2L, added.getEntreprise().getId());
        assertNull(controller.updateEquipe(new EquipeDto(1L, "E", "dev", null)).getEntreprise());

        controller.getEquipeById(1L);
        controller.getAllEquipes();
        controller.getEquipesByEntreprise(2L);
        controller.assignEquipeToEntreprise(1L, 2L);
        controller.assignEquipeToProjet(1L, 3L);
        controller.deleteEquipe(1L);
        verify(service).assignEquipeToProjet(1L, 3L);
        verify(service).deleteEquipe(1L);
    }

    @Test
    void projet() {
        IProjetService service = mock(IProjetService.class);
        ProjetController controller = new ProjetController(service);
        when(service.addProjet(any())).thenAnswer(i -> i.getArgument(0));
        when(service.updateProjet(any())).thenAnswer(i -> i.getArgument(0));
        ProjetDto dto = new ProjetDto(1L, "S");

        assertEquals("S", controller.addProjet(dto).getSujet());
        assertEquals(1L, controller.updateProjet(dto).getId());
        controller.getProjetById(1L);
        controller.getAllProjets();
        controller.deleteProjet(1L);
        verify(service).deleteProjet(1L);
    }

    @Test
    void projetDetaille() {
        IProjetDetailleService service = mock(IProjetDetailleService.class);
        ProjetDetailleController controller = new ProjetDetailleController(service);
        when(service.addProjetDetaille(any())).thenAnswer(i -> i.getArgument(0));
        when(service.updateProjetDetaille(any())).thenAnswer(i -> i.getArgument(0));
        ProjetDetailleDto dto = new ProjetDetailleDto(1L, "d", "java", 10.5, LocalDate.of(2026, 12, 25));

        ProjetDetaille added = controller.addProjetDetaille(dto);
        assertEquals("java", added.getTechnologie());
        assertEquals(10.5, added.getCoutProvisoire());
        assertEquals(dto.dateDebut(), controller.updateProjetDetaille(dto).getDateDebut());
        controller.getProjetDetailleById(1L);
        controller.getAllProjetsDetailles();
        controller.getProjetDetaillesByProjet(2L);
        controller.assignProjetDetailleToProjet(1L, 2L);
        controller.deleteProjetDetaille(1L);
        verify(service).deleteProjetDetaille(1L);
    }
}
