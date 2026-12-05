package br.pucminas.matriculas.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PeriodoRequest(@NotBlank @Pattern(regexp = "\\d{4}/[12]", message = "use o formato AAAA/1 ou AAAA/2")
                             String semestre,
                             @NotNull LocalDate dataInicio,
                             @NotNull LocalDate dataFim) {
}
