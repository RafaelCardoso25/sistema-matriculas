package br.pucminas.matriculas.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;

/**
 * Popula um banco vazio com dados de demonstração (senhas gravadas com BCrypt).
 * Desligue com APP_SEED=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoRepository curriculoRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public DataSeeder(UsuarioRepository usuarioRepository, CursoRepository cursoRepository,
                      DisciplinaRepository disciplinaRepository, CurriculoRepository curriculoRepository,
                      PeriodoMatriculaRepository periodoRepository, PasswordEncoder encoder, Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.periodoRepository = periodoRepository;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        log.info("Banco vazio: criando dados de demonstração.");

        usuarioRepository.save(new Secretaria("Secretaria Acadêmica", "secretaria", encoder.encode("secretaria123"),
                "secretaria@universidade.edu", "Registro Acadêmico"));
        Professor ana = usuarioRepository.save(new Professor("Ana Ribeiro", "ana", encoder.encode("prof123"),
                "ana@universidade.edu", "Doutora"));
        Professor carlos = usuarioRepository.save(new Professor("Carlos Mendes", "carlos", encoder.encode("prof123"),
                "carlos@universidade.edu", "Mestre"));

        Curso es = cursoRepository.save(new Curso("Engenharia de Software", 240));

        String[][] dados = {
                {"ES101", "Algoritmos e Estruturas de Dados", "4", "820.00", "A"},
                {"ES102", "Programação Orientada a Objetos", "4", "820.00", "C"},
                {"ES103", "Banco de Dados", "4", "820.00", "A"},
                {"ES104", "Engenharia de Requisitos", "2", "410.00", "C"},
                {"ES105", "Arquitetura de Software", "4", "820.00", "A"},
                {"ES106", "Desenvolvimento Web", "4", "820.00", "C"},
                {"ES201", "Computação em Nuvem", "2", "410.00", "A"},
                {"ES202", "Inteligência Artificial", "2", "410.00", "C"},
                {"ES203", "Libras", "2", "410.00", "A"},
        };
        List<String> ids = new ArrayList<>();
        for (String[] d : dados) {
            String prof = d[4].equals("A") ? ana.getId() : carlos.getId();
            Disciplina disc = disciplinaRepository.save(new Disciplina(d[0], d[1], Integer.parseInt(d[2]),
                    new BigDecimal(d[3]), es.getId(), prof));
            ids.add(disc.getId());
        }
        es.setDisciplinaIds(ids);
        cursoRepository.save(es);

        String[][] alunos = {
                {"Beatriz Souza", "beatriz", "2027001"},
                {"Daniel Lima", "daniel", "2027002"},
                {"Eduarda Alves", "eduarda", "2027003"},
                {"Felipe Costa", "felipe", "2027004"},
        };
        for (String[] a : alunos) {
            usuarioRepository.save(new Aluno(a[0], a[1], encoder.encode("aluno123"), a[1] + "@aluno.universidade.edu",
                    a[2], es.getId()));
        }

        LocalDate hoje = LocalDate.now(clock);
        String semestre = (hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1");
        curriculoRepository.save(new Curriculo(semestre, es.getId(), ids));
        periodoRepository.save(new PeriodoMatricula(semestre, hoje.minusDays(1), hoje.plusDays(30)));
        log.info("Dados de demonstração criados. Período de matrículas {} aberto.", semestre);
    }
}
