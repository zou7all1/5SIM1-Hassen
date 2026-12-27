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
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProjetControllerTest {

    private static final String JSON = "{\"id\":1,\"sujet\":\"DevOps\"}";

    @Mock
    private IProjetService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjetController(service)).build();
    }

    private static Projet sample() {
        return Projet.builder().id(1L).sujet("DevOps").build();
    }

    @Test
    void addReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.addProjet(argThat(e -> "DevOps".equals(e.getSujet())))).thenReturn(sample());

        mockMvc.perform(post("/projet/add").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("DevOps"));
    }

    @Test
    void updateReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.updateProjet(argThat(e -> Long.valueOf(1L).equals(e.getId())))).thenReturn(sample());

        mockMvc.perform(put("/projet/update").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sujet").value("DevOps"));
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mockMvc.perform(delete("/projet/delete/3")).andExpect(status().isOk());

        verify(service).deleteProjet(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() throws Exception {
        when(service.getProjetById(1L)).thenReturn(sample());

        mockMvc.perform(get("/projet/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sujet").value("DevOps"));
    }

    @Test
    void getAllReturnsTheWholeList() throws Exception {
        when(service.getAllProjets()).thenReturn(List.of(sample(), sample()));

        mockMvc.perform(get("/projet/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
