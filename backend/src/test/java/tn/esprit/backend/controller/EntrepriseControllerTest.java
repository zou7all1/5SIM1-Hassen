package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EntrepriseControllerTest {

    private static final String JSON = "{\"id\":1,\"nom\":\"Esprit\"}";

    @Mock
    private IEntrepriseService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EntrepriseController(service)).build();
    }

    private static Entreprise sample() {
        return Entreprise.builder().id(1L).nom("Esprit").build();
    }

    @Test
    void addReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.addEntreprise(argThat(e -> "Esprit".equals(e.getNom())))).thenReturn(sample());

        mockMvc.perform(post("/entreprise/add").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void updateReadsTheJsonBodyAndReturnsTheResult() throws Exception {
        when(service.updateEntreprise(argThat(e -> Long.valueOf(1L).equals(e.getId())))).thenReturn(sample());

        mockMvc.perform(put("/entreprise/update").contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void deleteUsesTheIdFromTheUrl() throws Exception {
        mockMvc.perform(delete("/entreprise/delete/3")).andExpect(status().isOk());

        verify(service).deleteEntreprise(3L);
    }

    @Test
    void getByIdReturnsTheMatchingObject() throws Exception {
        when(service.getEntrepriseById(1L)).thenReturn(sample());

        mockMvc.perform(get("/entreprise/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nom").value("Esprit"));
    }

    @Test
    void getAllReturnsTheWholeList() throws Exception {
        when(service.getAllEntreprises()).thenReturn(List.of(sample(), sample()));

        mockMvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
