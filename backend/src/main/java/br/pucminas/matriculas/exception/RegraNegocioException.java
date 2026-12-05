package br.pucminas.matriculas.exception;

/** Violação de regra de negócio (ex.: limite de disciplinas, período fechado). HTTP 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
