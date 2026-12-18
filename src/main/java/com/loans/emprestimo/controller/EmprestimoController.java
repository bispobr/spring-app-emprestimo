package com.loans.emprestimo.controller;

import com.loans.emprestimo.dto.ClienteRequisicaoDTO;
import com.loans.emprestimo.services.EmprestimoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/customer-loans")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @PostMapping
    @Operation(description = "Determina as modalidades de empréstimo disponíveis para o cliente")
    @ApiResponse(responseCode = "200", description = "Modalidades de empréstimo determinadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados enviados não atendem aos requisitos")
    @ApiResponse(responseCode = "500", description = "Erro interno")
    public ResponseEntity<Map<String, Object>> getEmprestimoDisponivel(
            @RequestBody @Valid ClienteRequisicaoDTO clienteRequisicaoDTO
    ) {
        log.info("Requisição de análise de empréstimo recebida");
        Map<String, Object> emprestimo = emprestimoService.definirEmprestimo(clienteRequisicaoDTO);
        return ResponseEntity.ok(emprestimo);
    }
}
