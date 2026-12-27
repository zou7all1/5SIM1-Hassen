package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    private static final String JSON = "{\"id\":1,\"nom\":\"Equipe A\"}";

    @Mock
    private IEquipeService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EquipeController(service)).build();
    }

    private static Equipe sample() {
        return Equipe.builder().id(1L).nom("Equipe A").build();
    }

    @Test
    void addReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.addEquipe(argThat(e -> "Equipe A".equals(e.getNom())))).thenReturn(sample());

        mockMvc.perform(post("/equipe/add").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Equipe A"));
    }

    @Test
    void updateReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.updateEquipe(argThat(e -> Long.valueOf(1L).equals(e.getId())))).thenReturn(sample());

        mockMvc.perform(put("/equipe/update").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Equipe A"));
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mockMvc.perform(delete("/equipe/delete/3")).andExpect(status().isOk());

        verify(service).deleteEquipe(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() throws Exception {
        when(service.getEquipeById(1L)).thenReturn(sample());

        mockMvc.perform(get("/equipe/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Equipe A"));
    }

    @Test
    void getAllReturnsTheWholeList() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of(sample(), sample()));

        mockMvc.perform(get("/equipe/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getByEntrepriseReturnsItsTeams() throws Exception {
        when(service.getEquipesByEntreprise(5L)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/equipe/by-entreprise/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("Equipe A"));
    }

    @Test
    void assignToEntrepriseSendsBothIdsInOrder() throws Exception {
        when(service.assignEquipeToEntreprise(1L, 5L)).thenReturn(sample());

        mockMvc.perform(put("/equipe/assign-entreprise/1/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void assignToProjetSendsBothIdsInOrder() throws Exception {
        when(service.assignEquipeToProjet(1L, 7L)).thenReturn(sample());

        mockMvc.perform(put("/equipe/assign-projet/1/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}
