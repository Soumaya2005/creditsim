package com.emsi.creditsim;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests de l'API REST : authentification par session et contrôle d'accès par rôle. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void apiProtegeeRepond401SansConnexion() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/client/demandes")).andExpect(status().isUnauthorized());
    }

    @Test
    void connexionAvecMauvaisMotDePasseRepond401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", "admin@creditsim.com")
                        .param("password", "faux"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void inscriptionPuisConnexionClient() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Test Client\",\"email\":\"client.test@creditsim.com\",\"motDePasse\":\"secret123\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CLIENT"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());

        // Le même email ne peut pas être réutilisé
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Autre\",\"email\":\"client.test@creditsim.com\",\"motDePasse\":\"secret123\"}"))
                .andExpect(status().isConflict());

        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("email", "client.test@creditsim.com")
                        .param("password", "secret123"))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client.test@creditsim.com"));

        mvc.perform(get("/api/client/demandes").session(session)).andExpect(status().isOk());
        // Un client n'a accès ni à l'espace gestionnaire ni à l'espace admin
        mvc.perform(get("/api/gestionnaire/demandes").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/utilisateurs").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void demandeInvalideRepond400() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"\",\"email\":\"pas-un-email\",\"motDePasse\":\"1\"}"))
                .andExpect(status().isBadRequest());
    }
}
