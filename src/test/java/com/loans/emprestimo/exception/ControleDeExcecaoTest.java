package com.loans.emprestimo.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ControleDeExcecaoTest {

    private final ControleDeExcecao controleDeExcecao = new ControleDeExcecao();

    @Test
    void recursoNaoEncontradoRetorna404SemExporOCaminhoSolicitado() {
        var excecao = new org.springframework.web.servlet.resource.NoResourceFoundException(
                HttpMethod.GET, "/actuator/env"
        );

        var resposta = controleDeExcecao.handleRecursoNaoEncontrado(excecao);

        assertEquals(HttpStatus.NOT_FOUND, resposta.getStatusCode());
        assertEquals("Recurso não encontrado", resposta.getBody().get("error"));
        assertFalse(resposta.getBody().toString().contains("/actuator/env"));
    }
}
