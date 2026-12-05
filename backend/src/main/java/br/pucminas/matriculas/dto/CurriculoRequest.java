package br.pucminas.matriculas.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

public record CurriculoRequest(@NotBlank @Pattern(regexp = "\\d{4}/[12]", message = "use o formato AAAA/1 ou AAAA/2")
                               String semestre,
                               @NotBlank String cursoId,
                               @NotEmpty List<String> disciplinaIds) {
}
