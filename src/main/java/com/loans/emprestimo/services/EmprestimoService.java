package com.loans.emprestimo.services;

import com.loans.emprestimo.dto.ClienteRequisicaoDTO;
import com.loans.emprestimo.dto.DTO;
import com.loans.emprestimo.mapper.CustomerMapper;
import com.loans.emprestimo.model.Customer;
import com.loans.emprestimo.model.LoanType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class EmprestimoService {

    private final CustomerMapper customerMapper;

    public EmprestimoService(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    public Map<String, Object> definirEmprestimo(ClienteRequisicaoDTO clienteRequisicaoDTO) {
        Customer cliente = customerMapper.paraCustomer(clienteRequisicaoDTO);
        List<DTO> resultados = modalidades(cliente);

        log.info("Análise de elegibilidade de empréstimo concluída");
        return Map.of(
                "loans", resultados,
                "customer", clienteRequisicaoDTO.name()
        );
    }

    public List<DTO> modalidades(Customer cliente) {
        double renda = cliente.getIncome();

        if (renda > 0 && renda <= 3000) {
            return List.of(
                    new DTO(LoanType.PERSONAL, 4),
                    new DTO(LoanType.GUARANTEED, 3)
            );
        }

        if (renda > 3000 && renda < 5000
                && cliente.getAge() < 30
                && "SP".equalsIgnoreCase(cliente.getLocation())) {
            return List.of(
                    new DTO(LoanType.PERSONAL, 4),
                    new DTO(LoanType.GUARANTEED, 3)
            );
        }

        if (renda >= 5000) {
            return List.of(new DTO(LoanType.CONSIGNMENT, 2));
        }

        return List.of(new DTO(LoanType.NENHUM, 0));
    }
}
