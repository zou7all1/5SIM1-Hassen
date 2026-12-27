package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository repository;

    @InjectMocks
    private EntrepriseServiceImpl service;

    private final Entreprise entreprise = new Entreprise();

    @Test
    void addSavesAndReturnsTheResult() {
        Entreprise saved = Entreprise.builder().id(1L).nom("Esprit").build();
        when(repository.save(entreprise)).thenReturn(saved);

        assertThat(service.addEntreprise(entreprise)).isSameAs(saved);
    }

    @Test
    void updateSavesAndReturnsTheResult() {
        when(repository.save(entreprise)).thenReturn(entreprise);

        assertThat(service.updateEntreprise(entreprise)).isSameAs(entreprise);
    }

    @Test
    void deleteRemovesById() {
        service.deleteEntreprise(3L);

        verify(repository).deleteById(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() {
        when(repository.findById(1L)).thenReturn(Optional.of(entreprise));

        assertThat(service.getEntrepriseById(1L)).isSameAs(entreprise);
    }

    @Test
    void getByIdReturnsNullWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThat(service.getEntrepriseById(9L)).isNull();
    }

    @Test
    void getAllReturnsEverything() {
        when(repository.findAll()).thenReturn(List.of(entreprise));

        assertThat(service.getAllEntreprises()).containsExactly(entreprise);
    }
}
