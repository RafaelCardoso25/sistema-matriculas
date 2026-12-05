package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.security.UsuarioLogado;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;

/** Professor consulta suas disciplinas e os alunos matriculados em cada uma. */
@RestController
@RequestMapping("/api/professor")
public class ProfessorAreaController {

    private final DisciplinaService disciplinaService;
    private final MatriculaService matriculaService;

    public ProfessorAreaController(DisciplinaService disciplinaService, MatriculaService matriculaService) {
        this.disciplinaService = disciplinaService;
        this.matriculaService = matriculaService;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> minhasDisciplinas(@AuthenticationPrincipal Jwt jwt) {
        return disciplinaService.listarPorProfessor(UsuarioLogado.id(jwt));
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<UsuarioResponse> alunos(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return matriculaService.listarAlunosDaDisciplina(id, UsuarioLogado.id(jwt));
    }
}
