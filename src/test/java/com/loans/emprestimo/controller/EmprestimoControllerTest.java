package com.loans.emprestimo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.loans.emprestimo.dto.ClienteRequisicaoDTO;
import com.loans.emprestimo.dto.DTO;
import com.loans.emprestimo.exception.ControleDeExcecao;
import com.loans.emprestimo.model.LoanType;
import com.loans.emprestimo.services.EmprestimoService;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EmprestimoControllerTest {

    @Mock
    private EmprestimoService emprestimoService;

    @InjectMocks
    private EmprestimoController emprestimoController;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        LocalValidatorFactoryBean validatorFactory = new LocalValidatorFactoryBean();
        validatorFactory.afterPropertiesSet();

        Validator validator = validatorFactory.getValidator();
        mockMvc = MockMvcBuilders.standaloneSetup(emprestimoController)
                .setControllerAdvice(new ControleDeExcecao())
                .setValidator(validator)
                .build();
    }

    @Test
    void dadosValidosRetornam200() throws Exception {
        ClienteRequisicaoDTO requisicao = new ClienteRequisicaoDTO(
                30, 2500.0, "RJ", "João", "000.000.000-00"
        );
        Map<String, Object> resposta = Map.of(
                "customer", "João",
                "loans", List.of(new DTO(LoanType.PERSONAL, 4))
        );
        when(emprestimoService.definirEmprestimo(requisicao)).thenReturn(resposta);

        mockMvc.perform(post("/customer-loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer").value("João"))
                .andExpect(jsonPath("$.loans[0].type").value("PERSONAL"))
                .andExpect(jsonPath("$.loans[0].interesRate").value(4));
    }

    @Test
    void cpfComOnzeDigitosSemPontuacaoTambemEValido() throws Exception {
        ClienteRequisicaoDTO requisicao = new ClienteRequisicaoDTO(
                30, 2500.0, "RJ", "João", "00000000000"
        );
        when(emprestimoService.definirEmprestimo(requisicao))
                .thenReturn(Map.of("customer", "João", "loans", List.of()));

        mockMvc.perform(post("/customer-loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isOk());
    }

    @Test
    void idadeAbaixoDeDezoitoRetorna400() throws Exception {
        verificarRequisicaoInvalida("""
                {"age":17,"income":2500,"location":"RJ","name":"João","cpf":"00000000000"}
                """);
    }

    @Test
    void rendaZeroRetorna400() throws Exception {
        verificarRequisicaoInvalida("""
                {"age":18,"income":0,"location":"RJ","name":"João","cpf":"00000000000"}
                """);
    }

    @Test
    void rendaNegativaRetorna400() throws Exception {
        verificarRequisicaoInvalida("""
                {"age":18,"income":-1,"location":"RJ","name":"João","cpf":"00000000000"}
                """);
    }

    @Test
    void cpfForaDosFormatosAceitosRetorna400() throws Exception {
        verificarRequisicaoInvalida("""
                {"age":18,"income":1,"location":"RJ","name":"João","cpf":"123.456.789-0A"}
                """);
    }

    @Test
    void idadeMinimaERendaPositivaSaoAceitas() throws Exception {
        ClienteRequisicaoDTO requisicao = new ClienteRequisicaoDTO(
                18, 0.01, "RJ", "João", "12345678901"
        );
        when(emprestimoService.definirEmprestimo(requisicao))
                .thenReturn(Map.of("customer", "João", "loans", List.of()));

        mockMvc.perform(post("/customer-loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isOk());
    }

    @Test
    void erroInternoNaoExpoeMensagemDaExcecao() throws Exception {
        ClienteRequisicaoDTO requisicao = new ClienteRequisicaoDTO(
                30, 2500.0, "RJ", "João", "00000000000"
        );
        when(emprestimoService.definirEmprestimo(requisicao))
                .thenThrow(new IllegalStateException("detalhe interno sensível"));

        mockMvc.perform(post("/customer-loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Erro interno ao processar a solicitação"))
                .andExpect(jsonPath("$.correlationId").isNotEmpty())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("detalhe interno sensível")
                )));
    }

    private void verificarRequisicaoInvalida(String json) throws Exception {
        mockMvc.perform(post("/customer-loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Dados inválidos"));
    }
}
