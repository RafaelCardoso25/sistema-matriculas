package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.NotificacaoCobranca;

/** Porta para o sistema de cobranças externo, notificado pelo sistema de matrículas. */
public interface SistemaCobrancas {

    void notificar(NotificacaoCobranca notificacao);
}
