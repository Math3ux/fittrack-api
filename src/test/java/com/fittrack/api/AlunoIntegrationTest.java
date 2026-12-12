package com.fittrack.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fittrack.api.dto.AlunoRequestDTO;
import com.fittrack.api.dto.LoginRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AlunoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String obterTokenJwt() throws Exception {
        LoginRequestDTO login = new LoginRequestDTO("admin", "fittrack123");
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    @Test
    void deveBloquearAcessoAoCrudEExportacaoSemToken() throws Exception {
        mockMvc.perform(get("/api/alunos"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/alunos/export"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveExecutarCicloCompletoCrudExportacaoELogoutSeguro() throws Exception {
        String token = obterTokenJwt();
        String bearer = "Bearer " + token;

        // 1. Validação de entrada inválida (400 Bad Request)
        AlunoRequestDTO invalido = new AlunoRequestDTO("Jo", "email-invalido");
        mockMvc.perform(post("/api/alunos")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest());

        // 2. Create (POST)
        AlunoRequestDTO novoAluno = new AlunoRequestDTO("Fernanda Lima", "fernanda@fittrack.com");
        MvcResult createResult = mockMvc.perform(post("/api/alunos")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novoAluno)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Fernanda Lima"))
                .andReturn();

        long idCriado = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").asLong();

        // 3. Update (PUT)
        AlunoRequestDTO atualizado = new AlunoRequestDTO("Fernanda Lima Souza", "fernanda@fittrack.com");
        mockMvc.perform(put("/api/alunos/" + idCriado)
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Fernanda Lima Souza"));

        // 4. Exportação protegida por JWT (GET /export)
        mockMvc.perform(get("/api/alunos/export")
                        .header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("alunos_fittrack.csv")))
                .andExpect(content().string(containsString("Fernanda Lima Souza")));

        // 5. Delete (DELETE)
        mockMvc.perform(delete("/api/alunos/" + idCriado)
                        .header("Authorization", bearer))
                .andExpect(status().isNoContent());

        // 6. Logout seguro e tentativa de reuso do mesmo token (401 Unauthorized)
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", bearer))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/alunos")
                        .header("Authorization", bearer))
                .andExpect(status().isUnauthorized());
    }
}