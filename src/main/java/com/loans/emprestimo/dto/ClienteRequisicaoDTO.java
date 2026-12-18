package com.loans.emprestimo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ClienteRequisicaoDTO(
        @NotNull(message = "A idade é obrigatória")
        @Min(value = 18, message = "A idade mínima permitida é 18 anos")
        Integer age,

        @NotNull(message = "A renda é obrigatória")
        @DecimalMin(value = "0.0", inclusive = false, message = "A renda deve ser maior que zero")
        Double income,

        @NotBlank(message = "A localização é obrigatória")
        String location,

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @NotBlank(message = "O CPF é obrigatório")
        @Pattern(
                regexp = "(?:\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})",
                message = "O CPF deve estar no formato 00000000000 ou 000.000.000-00"
        )
        String cpf
) {
}
