package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Senha é obrigatória só na criação; na edição, vazia mantém a atual. */
public record AlunoRequest(@NotBlank String nome, @NotBlank String login, String senha, @Email String email,
                           @NotBlank String matricula, @NotBlank String cursoId) {
}
