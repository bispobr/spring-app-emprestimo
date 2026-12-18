package com.loans.emprestimo.dto;

import com.loans.emprestimo.model.LoanType;

public record DTO(LoanType type, int interesRate) {
}
