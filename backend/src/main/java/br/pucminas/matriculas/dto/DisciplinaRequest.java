package br.pucminas.matriculas.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record DisciplinaRequest(@NotBlank String codigo, @NotBlank String nome, @Positive int creditos,
                                @NotNull @PositiveOrZero BigDecimal valor, @NotBlank String cursoId,
                                String professorId) {
}
