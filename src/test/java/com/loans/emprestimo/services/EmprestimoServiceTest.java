package com.loans.emprestimo.services;

import com.loans.emprestimo.dto.DTO;
import com.loans.emprestimo.mapper.CustomerMapper;
import com.loans.emprestimo.model.Customer;
import com.loans.emprestimo.model.LoanType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class EmprestimoServiceTest {

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private EmprestimoService service;

    @Test
    void rendaAteTresMilRetornaPessoalEGarantido() {
        assertEquals(List.of(
                new DTO(LoanType.PERSONAL, 4),
                new DTO(LoanType.GUARANTEED, 3)
        ), service.modalidades(cliente(35, 3000.00, "RJ")));
    }

    @Test
    void rendaAcimaDeTresMilAbaixoDeCincoMilComMenosDeTrintaAnosEmSpRetornaDuasModalidades() {
        assertEquals(List.of(
                new DTO(LoanType.PERSONAL, 4),
                new DTO(LoanType.GUARANTEED, 3)
        ), service.modalidades(cliente(29, 3000.01, "SP")));
        assertEquals(List.of(
                new DTO(LoanType.PERSONAL, 4),
                new DTO(LoanType.GUARANTEED, 3)
        ), service.modalidades(cliente(29, 4999.99, "SP")));
    }

    @Test
    void rendaMediaComTrintaAnosNaoRecebeModalidade() {
        assertEquals(List.of(new DTO(LoanType.NENHUM, 0)),
                service.modalidades(cliente(30, 4000.00, "SP")));
    }

    @Test
    void rendaMediaForaDeSpNaoRecebeModalidade() {
        assertEquals(List.of(new DTO(LoanType.NENHUM, 0)),
                service.modalidades(cliente(25, 4000.00, "RJ")));
    }

    @Test
    void rendaMediaComSpAceitaLocalizacaoSemDiferenciarMaiusculas() {
        assertEquals(List.of(
                new DTO(LoanType.PERSONAL, 4),
                new DTO(LoanType.GUARANTEED, 3)
        ), service.modalidades(cliente(29, 4500.00, "sp")));
    }

    @Test
    void rendaIgualACincoMilRetornaSomenteConsignado() {
        assertEquals(List.of(new DTO(LoanType.CONSIGNMENT, 2)),
                service.modalidades(cliente(29, 5000.00, "SP")));
    }

    @Test
    void rendaAcimaDeCincoMilRetornaSomenteConsignado() {
        assertEquals(List.of(new DTO(LoanType.CONSIGNMENT, 2)),
                service.modalidades(cliente(22, 6500.00, "SP")));
    }

    @Test
    void rendaZeroOuNegativaNaoGeraModalidadeNoServico() {
        assertEquals(List.of(new DTO(LoanType.NENHUM, 0)),
                service.modalidades(cliente(35, 0.00, "RJ")));
        assertEquals(List.of(new DTO(LoanType.NENHUM, 0)),
                service.modalidades(cliente(35, -1.00, "RJ")));
    }

    private Customer cliente(int idade, double renda, String localizacao) {
        return new Customer(idade, renda, localizacao, "Cliente de teste", "00000000000");
    }
}
