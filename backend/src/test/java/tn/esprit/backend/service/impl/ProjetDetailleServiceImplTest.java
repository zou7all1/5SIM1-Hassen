package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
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
class ProjetDetailleServiceImplTest {

    @Mock
    private ProjetDetailleRepository repository;

    @Mock
    private ProjetRepository projetRepository;

    @InjectMocks
    private ProjetDetailleServiceImpl service;

    private final ProjetDetaille projetDetaille = new ProjetDetaille();

    @Test
    void addSavesAndReturnsTheResult() {
        ProjetDetaille saved = ProjetDetaille.builder().id(1L).technologie("Spring Boot").build();
        when(repository.save(projetDetaille)).thenReturn(saved);

        assertThat(service.addProjetDetaille(projetDetaille)).isSameAs(saved);
    }

    @Test
    void updateSavesAndReturnsTheResult() {
        when(repository.save(projetDetaille)).thenReturn(projetDetaille);

        assertThat(service.updateProjetDetaille(projetDetaille)).isSameAs(projetDetaille);
    }

    @Test
    void deleteRemovesById() {
        service.deleteProjetDetaille(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetDetaille));

        assertThat(service.getProjetDetailleById(1L)).isSameAs(projetDetaille);
    }

    @Test
    void getByIdFailsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProjetDetailleById(9L)).hasMessage("ProjetDetaille not found");
    }

    @Test
    void getAllReturnsEverything() {
        when(repository.findAll()).thenReturn(List.of(projetDetaille));

        assertThat(service.getAllProjetsDetailles()).containsExactly(projetDetaille);
    }

    @Test
    void getByProjetReturnsOnlyThatProjectsDetails() {
        when(repository.findByProjetId(7L)).thenReturn(List.of(projetDetaille));

        assertThat(service.getProjetDetaillesByProjet(7L)).containsExactly(projetDetaille);
        verify(repository, never()).findAll();
    }

    @Test
    void assignToProjetLinksAndSaves() {
        Projet projet = new Projet();
        when(repository.findById(1L)).thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(repository.save(projetDetaille)).thenReturn(projetDetaille);

        assertThat(service.assignProjetDetailleToProjet(1L, 7L).getProjet()).isSameAs(projet);
        verify(repository).save(projetDetaille);
    }

    @Test
    void assignToProjetFailsWhenDetailIsMissing() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.assignProjetDetailleToProjet(1L, 7L)).hasMessage("ProjetDetaille not found");
        verify(repository, never()).save(any());
    }

    @Test
    void assignToProjetFailsWhenProjectIsMissing() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetDetaille));
        when(projetRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.assignProjetDetailleToProjet(1L, 7L)).hasMessage("Projet not found");
        verify(repository, never()).save(any());
    }
}
