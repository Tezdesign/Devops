package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;
import tn.esprit.backend.service.impl.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit tests: repositories are mocked, so no database is needed.
@ExtendWith(MockitoExtension.class)
class ServicesImplTest {

    @Mock EntrepriseRepository entrepriseRepository;
    @Mock EquipeRepository equipeRepository;
    @Mock ProjetRepository projetRepository;
    @Mock ProjetDetailleRepository projetDetailleRepository;

    @InjectMocks EntrepriseServiceImpl entrepriseService;
    @InjectMocks EquipeServiceImpl equipeService;
    @InjectMocks ProjetServiceImpl projetService;
    @InjectMocks ProjetDetailleServiceImpl projetDetailleService;

    @Test
    void entrepriseCrud() {
        Entreprise e = new Entreprise();
        when(entrepriseRepository.save(e)).thenReturn(e);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findAll()).thenReturn(List.of(e));

        assertSame(e, entrepriseService.addEntreprise(e));
        assertSame(e, entrepriseService.updateEntreprise(e));
        assertSame(e, entrepriseService.getEntrepriseById(1L));
        assertEquals(List.of(e), entrepriseService.getAllEntreprises());
        entrepriseService.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void equipeCrudAndAssignments() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        Projet projet = new Projet();
        when(equipeRepository.save(equipe)).thenReturn(equipe);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(equipeRepository.findAll()).thenReturn(List.of(equipe));
        when(equipeRepository.findByEntrepriseId(2L)).thenReturn(List.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));

        assertSame(equipe, equipeService.addEquipe(equipe));
        assertSame(equipe, equipeService.updateEquipe(equipe));
        assertSame(equipe, equipeService.getEquipeById(1L));
        assertEquals(List.of(equipe), equipeService.getAllEquipes());
        assertEquals(List.of(equipe), equipeService.getEquipesByEntreprise(2L));
        assertSame(entreprise, equipeService.assignEquipeToEntreprise(1L, 2L).getEntreprise());
        assertTrue(equipeService.assignEquipeToProjet(1L, 3L).getProjets().contains(projet));
        equipeService.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void projetCrud() {
        Projet p = new Projet();
        when(projetRepository.save(p)).thenReturn(p);
        when(projetRepository.findById(1L)).thenReturn(Optional.of(p));
        when(projetRepository.findAll()).thenReturn(List.of(p));

        assertSame(p, projetService.addProjet(p));
        assertSame(p, projetService.updateProjet(p));
        assertSame(p, projetService.getProjetById(1L));
        assertEquals(List.of(p), projetService.getAllProjets());
        projetService.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }

    @Test
    void projetDetailleCrudAndAssignment() {
        ProjetDetaille pd = new ProjetDetaille();
        Projet projet = new Projet();
        when(projetDetailleRepository.save(pd)).thenReturn(pd);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(pd));
        when(projetDetailleRepository.findAll()).thenReturn(List.of(pd));
        when(projetDetailleRepository.findByProjetId(2L)).thenReturn(List.of(pd));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));

        assertSame(pd, projetDetailleService.addProjetDetaille(pd));
        assertSame(pd, projetDetailleService.updateProjetDetaille(pd));
        assertSame(pd, projetDetailleService.getProjetDetailleById(1L));
        assertEquals(List.of(pd), projetDetailleService.getAllProjetsDetailles());
        assertEquals(List.of(pd), projetDetailleService.getProjetDetaillesByProjet(2L));
        assertSame(projet, projetDetailleService.assignProjetDetailleToProjet(1L, 2L).getProjet());
        projetDetailleService.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }
}
