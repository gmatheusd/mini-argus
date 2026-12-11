package com.gmatheusd.miniargus.shared.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(GlobalExceptionHandlerTest.ControllerDeTeste.class)
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void deveRetornar404QuandoRecursoNaoExiste() throws Exception {
        mockMvc.perform(get("/teste/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail").value("Carteira não encontrado(a): 99"));
    }

    @Test
    void deveRetornar400ComListaDeCamposInvalidos() throws Exception {
        mockMvc.perform(post("/teste")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de validação"))
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.quantidade").exists());
    }

    @RestController
    static class ControllerDeTeste {

        @GetMapping("/teste/{id}")
        String buscar(@PathVariable Long id) {
            throw new RecursoNaoEncontradoException("Carteira", id);
        }

        @PostMapping("/teste")
        void criar(@Valid @RequestBody Requisicao requisicao) {
        }
    }

    record Requisicao(@NotBlank String nome, @Positive Integer quantidade) {
    }
}