package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.security.UsuarioLogado;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import jakarta.validation.Valid;

/** Funcionalidades do aluno: ver ofertas, matricular-se e cancelar matrículas. */
@RestController
@RequestMapping("/api/aluno")
public class AlunoAreaController {

    private final MatriculaService matriculaService;
    private final PeriodoMatriculaService periodoService;

    public AlunoAreaController(MatriculaService matriculaService, PeriodoMatriculaService periodoService) {
        this.matriculaService = matriculaService;
        this.periodoService = periodoService;
    }

    @GetMapping("/periodo")
    public ResponseEntity<PeriodoMatricula> periodo() {
        return periodoService.periodoAberto().map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/disciplinas-ofertadas")
    public List<DisciplinaResponse> ofertadas(@AuthenticationPrincipal Jwt jwt) {
        return matriculaService.disciplinasOfertadas(UsuarioLogado.id(jwt));
    }

    @GetMapping("/matriculas")
    public List<MatriculaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
        return matriculaService.listarDoAluno(UsuarioLogado.id(jwt));
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public Matricula matricular(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MatriculaRequest req) {
        return matriculaService.matricular(UsuarioLogado.id(jwt), req.disciplinaId(), req.tipo());
    }

    @DeleteMapping("/matriculas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        matriculaService.cancelar(UsuarioLogado.id(jwt), id);
    }
}
