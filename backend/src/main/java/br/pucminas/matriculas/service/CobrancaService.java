package br.pucminas.matriculas.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.EventoCobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.NotificacaoCobranca;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.NotificacaoCobrancaRepository;

/** Monta a notificação com as disciplinas ativas do aluno no semestre e envia ao sistema de cobranças. */
@Service
public class CobrancaService {

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaService disciplinaService;
    private final SistemaCobrancas sistemaCobrancas;
    private final NotificacaoCobrancaRepository notificacaoRepository;

    public CobrancaService(MatriculaRepository matriculaRepository, DisciplinaService disciplinaService,
                           SistemaCobrancas sistemaCobrancas, NotificacaoCobrancaRepository notificacaoRepository) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaService = disciplinaService;
        this.sistemaCobrancas = sistemaCobrancas;
        this.notificacaoRepository = notificacaoRepository;
    }

    public void notificar(String alunoId, String semestre, EventoCobranca evento) {
        List<String> ids = matriculaRepository
                .findByAlunoIdAndSemestreAndStatus(alunoId, semestre, StatusMatricula.ATIVA).stream()
                .map(Matricula::getDisciplinaId)
                .toList();
        Map<String, Disciplina> disciplinas = disciplinaService.mapaPorId(ids);
        BigDecimal total = ids.stream()
                .map(disciplinas::get)
                .filter(d -> d != null && d.getValor() != null)
                .map(Disciplina::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        sistemaCobrancas.notificar(new NotificacaoCobranca(alunoId, semestre, ids, total, evento));
    }

    public List<NotificacaoCobranca> listar() {
        return notificacaoRepository.findAllByOrderByDataEnvioDesc();
    }
}
