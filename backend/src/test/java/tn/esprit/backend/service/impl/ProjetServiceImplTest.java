package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    private ProjetRepository repository;

    @InjectMocks
    private ProjetServiceImpl service;

    private final Projet projet = new Projet();

    @Test
    void addSavesAndReturnsTheResult() {
        Projet saved = Projet.builder().id(1L).sujet("DevOps").build();
        when(repository.save(projet)).thenReturn(saved);

        assertThat(service.addProjet(projet)).isSameAs(saved);
    }

    @Test
    void updateSavesAndReturnsTheResult() {
        when(repository.save(projet)).thenReturn(projet);

        assertThat(service.updateProjet(projet)).isSameAs(projet);
    }

    @Test
    void deleteRemovesById() {
        service.deleteProjet(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() {
        when(repository.findById(1L)).thenReturn(Optional.of(projet));

        assertThat(service.getProjetById(1L)).isSameAs(projet);
    }

    @Test
    void getByIdReturnsNullWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getProjetById(9L)).isNull();
    }

    @Test
    void getAllReturnsEverything() {
        when(repository.findAll()).thenReturn(List.of(projet));

        assertThat(service.getAllProjets()).containsExactly(projet);
    }
}
