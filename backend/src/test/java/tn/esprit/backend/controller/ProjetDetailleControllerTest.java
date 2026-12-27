package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleControllerTest {

    private static final String JSON = "{\"id\":1,\"technologie\":\"Spring Boot\"}";

    @Mock
    private IProjetDetailleService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjetDetailleController(service)).build();
    }

    private static ProjetDetaille sample() {
        return ProjetDetaille.builder().id(1L).technologie("Spring Boot").build();
    }

    @Test
    void addReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.addProjetDetaille(argThat(e -> "Spring Boot".equals(e.getTechnologie())))).thenReturn(sample());

        mockMvc.perform(post("/projet-detaille/add").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Spring Boot"));
    }

    @Test
    void updateReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.updateProjetDetaille(argThat(e -> Long.valueOf(1L).equals(e.getId())))).thenReturn(sample());

        mockMvc.perform(put("/projet-detaille/update").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.technologie").value("Spring Boot"));
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mockMvc.perform(delete("/projet-detaille/delete/3")).andExpect(status().isOk());

        verify(service).deleteProjetDetaille(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() throws Exception {
        when(service.getProjetDetailleById(1L)).thenReturn(sample());

        mockMvc.perform(get("/projet-detaille/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.technologie").value("Spring Boot"));
    }

    @Test
    void getAllReturnsTheWholeList() throws Exception {
        when(service.getAllProjetsDetailles()).thenReturn(List.of(sample(), sample()));

        mockMvc.perform(get("/projet-detaille/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getByProjetReturnsItsDetails() throws Exception {
        when(service.getProjetDetaillesByProjet(7L)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/projet-detaille/by-projet/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].technologie").value("Spring Boot"));
    }

    @Test
    void assignToProjetSendsBothIdsInOrder() throws Exception {
        when(service.assignProjetDetailleToProjet(1L, 7L)).thenReturn(sample());

        mockMvc.perform(put("/projet-detaille/assign-projet/1/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void addKeepsTheProjectChosenInTheForm() throws Exception {
        ProjetDetaille saved = sample();
        saved.setProjet(Projet.builder().id(7L).build());
        when(service.addProjetDetaille(argThat(e -> e.getProjet() != null
                && Long.valueOf(7L).equals(e.getProjet().getId())))).thenReturn(saved);

        mockMvc.perform(post("/projet-detaille/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"technologie\":\"Spring Boot\",\"projet\":{\"id\":7}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projet.id").value(7));
    }
}
