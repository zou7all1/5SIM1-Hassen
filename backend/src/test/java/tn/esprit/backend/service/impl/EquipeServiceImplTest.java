package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository repository;

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private EquipeServiceImpl service;

    private final Equipe equipe = new Equipe();

    @Test
    void addSavesAndReturnsTheResult() {
        Equipe saved = Equipe.builder().id(1L).nom("Equipe A").build();
        when(repository.save(equipe)).thenReturn(saved);

        assertThat(service.addEquipe(equipe)).isSameAs(saved);
    }

    @Test
    void updateSavesAndReturnsTheResult() {
        when(repository.save(equipe)).thenReturn(equipe);

        assertThat(service.updateEquipe(equipe)).isSameAs(equipe);
    }

    @Test
    void deleteRemovesById() {
        service.deleteEquipe(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() {
        when(repository.findById(1L)).thenReturn(Optional.of(equipe));

        assertThat(service.getEquipeById(1L)).isSameAs(equipe);
    }

    @Test
    void getByIdReturnsNullWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getEquipeById(9L)).isNull();
    }

    @Test
    void getAllReturnsEverything() {
        when(repository.findAll()).thenReturn(List.of(equipe));

        assertThat(service.getAllEquipes()).containsExactly(equipe);
    }

    @Test
    void getByEntrepriseFiltersOnTheCompany() {
        when(repository.findByEntrepriseId(5L)).thenReturn(List.of(equipe));

        assertThat(service.getEquipesByEntreprise(5L)).containsExactly(equipe);
    }

    @Test
    void assignToEntrepriseLinksAndSaves() {
        Entreprise entreprise = new Entreprise();
        when(repository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(5L)).thenReturn(Optional.of(entreprise));
        when(repository.save(equipe)).thenReturn(equipe);

        assertThat(service.assignEquipeToEntreprise(1L, 5L).getEntreprise()).isSameAs(entreprise);
        verify(repository).save(equipe);
    }

    @Test
    void assignToEntrepriseFailsWhenTeamIsMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.assignEquipeToEntreprise(1L, 5L)).hasMessage("Equipe not found");
        verify(repository, never()).save(any());
    }

    @Test
    void assignToEntrepriseFailsWhenCompanyIsMissing() {
        when(repository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.assignEquipeToEntreprise(1L, 5L)).hasMessage("Entreprise not found");
        verify(repository, never()).save(any());
    }

    @Test
    void assignToProjetAddsTheProjectAndSaves() {
        Projet projet = new Projet();
        when(repository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(repository.save(equipe)).thenReturn(equipe);

        assertThat(service.assignEquipeToProjet(1L, 7L).getProjets()).containsExactly(projet);
        verify(repository).save(equipe);
    }

    @Test
    void assignToProjetFailsWhenTeamIsMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.assignEquipeToProjet(1L, 7L)).hasMessage("Equipe not found");
        verify(repository, never()).save(any());
    }

    @Test
    void assignToProjetFailsWhenProjectIsMissing() {
        when(repository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.assignEquipeToProjet(1L, 7L)).hasMessage("Projet not found");
        verify(repository, never()).save(any());
    }
}
