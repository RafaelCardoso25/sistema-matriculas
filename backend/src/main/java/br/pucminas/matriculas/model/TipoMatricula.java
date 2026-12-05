package br.pucminas.matriculas.model;

public enum TipoMatricula {
    /** 1ª opção. */
    OBRIGATORIA(4),
    /** Alternativas. */
    OPTATIVA(2);

    private final int limite;

    TipoMatricula(int limite) {
        this.limite = limite;
    }

    public int getLimite() {
        return limite;
    }
}
