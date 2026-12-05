package br.pucminas.matriculas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.model.NotificacaoCobranca;
import br.pucminas.matriculas.repository.NotificacaoCobrancaRepository;

/**
 * Implementação do protótipo: o sistema de cobranças real é externo, então a notificação é
 * registrada na coleção "notificacoes_cobranca" (outbox) e no log. Trocar por um cliente HTTP
 * ou fila não afeta o restante do sistema.
 */
@Component
public class SistemaCobrancasAdapter implements SistemaCobrancas {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancasAdapter.class);

    private final NotificacaoCobrancaRepository repository;

    public SistemaCobrancasAdapter(NotificacaoCobrancaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void notificar(NotificacaoCobranca n) {
        repository.save(n);
        log.info("[COBRANCA] evento={} aluno={} semestre={} disciplinas={} total=R$ {}",
                n.getEvento(), n.getAlunoId(), n.getSemestre(), n.getDisciplinaIds().size(), n.getValorTotal());
    }
}
