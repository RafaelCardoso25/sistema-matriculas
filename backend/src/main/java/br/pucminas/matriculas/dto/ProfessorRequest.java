package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Senha é obrigatória só na criação; na edição, vazia mantém a atual. */
public record ProfessorRequest(@NotBlank String nome, @NotBlank String login, String senha, @Email String email,
                               String titulacao) {
}
