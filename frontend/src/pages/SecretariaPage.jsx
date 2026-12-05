import { useCallback, useEffect, useState } from 'react'
import { api, fmtData, fmtMoeda, STATUS_DISCIPLINA } from '../api'
import Crud from '../components/Crud'
import { Alerta, Status, Vazio } from '../components/Feedback'

const ABAS = ['Períodos', 'Currículos', 'Disciplinas', 'Cursos', 'Professores', 'Alunos', 'Cobranças']

export default function SecretariaPage() {
  const [aba, setAba] = useState('Períodos')
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [disciplinas, setDisciplinas] = useState([])

  const recarregarApoio = useCallback(() => {
    Promise.all([api('/secretaria/cursos'), api('/secretaria/professores'), api('/secretaria/disciplinas')])
      .then(([c, p, d]) => { setCursos(c); setProfessores(p); setDisciplinas(d) })
      .catch(() => {})
  }, [])

  useEffect(() => { recarregarApoio() }, [recarregarApoio, aba])

  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome ?? '—'
  const opcoesCurso = cursos.map((c) => ({ valor: c.id, rotulo: c.nome }))
  const opcoesProf = professores.map((p) => ({ valor: p.id, rotulo: p.nome }))

  return (
    <>
      <nav className="abas" role="tablist">
        {ABAS.map((a) => (
          <button key={a} role="tab" aria-selected={aba === a} className={aba === a ? 'ativa' : ''} onClick={() => setAba(a)}>{a}</button>
        ))}
      </nav>

      {aba === 'Períodos' && <Periodos />}
      {aba === 'Currículos' && <Curriculos cursos={cursos} disciplinas={disciplinas} nomeCurso={nomeCurso} />}

      {aba === 'Disciplinas' && (
        <Crud
          titulo="Disciplinas"
          endpoint="/secretaria/disciplinas"
          aoMudar={recarregarApoio}
          inicial={{ codigo: '', nome: '', creditos: 4, valor: 0, cursoId: '', professorId: '' }}
          paraForm={(d) => ({ codigo: d.codigo, nome: d.nome, creditos: d.creditos, valor: d.valor, cursoId: d.cursoId, professorId: d.professorId ?? '' })}
          campos={[
            { nome: 'codigo', rotulo: 'Código', obrigatorio: true },
            { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
            { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
            { nome: 'valor', rotulo: 'Valor (R$)', tipo: 'number', obrigatorio: true },
            { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', opcoes: opcoesCurso, obrigatorio: true },
            { nome: 'professorId', rotulo: 'Professor', tipo: 'select', opcoes: opcoesProf },
          ]}
          colunas={[
            { rotulo: 'Código', render: (d) => <span className="mono">{d.codigo}</span> },
            { rotulo: 'Nome', render: (d) => d.nome },
            { rotulo: 'Curso', render: (d) => d.cursoNome ?? '—' },
            { rotulo: 'Professor', render: (d) => d.professorNome ?? '—' },
            { rotulo: 'Créd.', render: (d) => d.creditos },
            { rotulo: 'Valor', render: (d) => fmtMoeda(d.valor) },
            { rotulo: 'Inscritos', render: (d) => `${d.totalInscritos}/60` },
            { rotulo: 'Situação', render: (d) => <Status valor={d.status} rotulo={STATUS_DISCIPLINA[d.status]} /> },
          ]}
          acoesExtras={(d) => <AlunosDaDisciplina disciplina={d} />}
        />
      )}

      {aba === 'Cursos' && (
        <Crud
          titulo="Cursos"
          endpoint="/secretaria/cursos"
          aoMudar={recarregarApoio}
          inicial={{ nome: '', creditos: 240 }}
          paraForm={(c) => ({ nome: c.nome, creditos: c.creditos })}
          campos={[
            { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
            { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
          ]}
          colunas={[
            { rotulo: 'Nome', render: (c) => c.nome },
            { rotulo: 'Créditos', render: (c) => c.creditos },
            { rotulo: 'Disciplinas', render: (c) => c.disciplinaIds.length },
          ]}
        />
      )}

      {aba === 'Professores' && (
        <Crud
          titulo="Professores"
          endpoint="/secretaria/professores"
          aoMudar={recarregarApoio}
          inicial={{ nome: '', login: '', senha: '', email: '', titulacao: '' }}
          paraForm={(p) => ({ nome: p.nome, login: p.login, senha: '', email: p.email ?? '', titulacao: p.titulacao ?? '' })}
          campos={[
            { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
            { nome: 'login', rotulo: 'Login', obrigatorio: true },
            { nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true, dica: 'mínimo 6 caracteres' },
            { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
            { nome: 'titulacao', rotulo: 'Titulação' },
          ]}
          colunas={[
            { rotulo: 'Nome', render: (p) => p.nome },
            { rotulo: 'Login', render: (p) => <span className="mono">{p.login}</span> },
            { rotulo: 'E-mail', render: (p) => p.email ?? '—' },
            { rotulo: 'Titulação', render: (p) => p.titulacao ?? '—' },
          ]}
        />
      )}

      {aba === 'Alunos' && (
        <Crud
          titulo="Alunos"
          endpoint="/secretaria/alunos"
          inicial={{ nome: '', login: '', senha: '', email: '', matricula: '', cursoId: '' }}
          paraForm={(a) => ({ nome: a.nome, login: a.login, senha: '', email: a.email ?? '', matricula: a.matricula, cursoId: a.cursoId })}
          campos={[
            { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
            { nome: 'matricula', rotulo: 'Nº de matrícula', obrigatorio: true },
            { nome: 'cursoId', rotulo: 'Curso', tipo: 'select', opcoes: opcoesCurso, obrigatorio: true },
            { nome: 'login', rotulo: 'Login', obrigatorio: true },
            { nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true, dica: 'mínimo 6 caracteres' },
            { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
          ]}
          colunas={[
            { rotulo: 'Matrícula', render: (a) => <span className="mono">{a.matricula}</span> },
            { rotulo: 'Nome', render: (a) => a.nome },
            { rotulo: 'Curso', render: (a) => nomeCurso(a.cursoId) },
            { rotulo: 'Login', render: (a) => <span className="mono">{a.login}</span> },
          ]}
        />
      )}

      {aba === 'Cobranças' && <Cobrancas />}
    </>
  )
}

function AlunosDaDisciplina({ disciplina }) {
  const [alunos, setAlunos] = useState(null)
  if (alunos) {
    return (
      <div className="popover" role="dialog">
        <div className="painel-topo"><strong>{disciplina.nome}</strong><button className="fechar" onClick={() => setAlunos(null)} aria-label="Fechar">×</button></div>
        {alunos.length === 0 ? <Vazio>Nenhum aluno matriculado.</Vazio> : (
          <ol>{alunos.map((a) => <li key={a.id}>{a.matricula} — {a.nome}</li>)}</ol>
        )}
      </div>
    )
  }
  return (
    <button className="btn fantasma pequeno"
      onClick={() => api(`/secretaria/disciplinas/${disciplina.id}/alunos`).then(setAlunos)}>Alunos</button>
  )
}

function Periodos() {
  const [periodos, setPeriodos] = useState(null)
  const [form, setForm] = useState({ semestre: '', dataInicio: '', dataFim: '' })
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')

  const carregar = useCallback(() => api('/secretaria/periodos').then(setPeriodos).catch((e) => setErro(e.message)), [])
  useEffect(() => { carregar() }, [carregar])

  const abrir = async (e) => {
    e.preventDefault(); setErro(''); setOk('')
    try {
      await api('/secretaria/periodos', { method: 'POST', body: form })
      setOk(`Período ${form.semestre} aberto.`)
      setForm({ semestre: '', dataInicio: '', dataFim: '' })
      carregar()
    } catch (err) { setErro(err.message) }
  }

  const encerrar = async (p) => {
    if (!confirm(`Encerrar o período ${p.semestre}? Disciplinas com menos de 3 alunos serão canceladas.`)) return
    setErro(''); setOk('')
    try {
      await api(`/secretaria/periodos/${p.id}/encerrar`, { method: 'POST' })
      setOk(`Período ${p.semestre} encerrado. Disciplinas ativadas/canceladas e sistema de cobranças notificado.`)
      carregar()
    } catch (err) { setErro(err.message) }
  }

  return (
    <section className="painel">
      <h3>Períodos de matrícula</h3>
      <Alerta onFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="ok" onFechar={() => setOk('')}>{ok}</Alerta>
      <form className="formulario em-linha" onSubmit={abrir}>
        <label>Semestre<input required placeholder="2027/1" pattern="\d{4}/[12]" value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} /></label>
        <label>Início<input required type="date" value={form.dataInicio} onChange={(e) => setForm({ ...form, dataInicio: e.target.value })} /></label>
        <label>Fim<input required type="date" value={form.dataFim} onChange={(e) => setForm({ ...form, dataFim: e.target.value })} /></label>
        <div className="form-acoes"><button className="btn primario">Abrir período</button></div>
      </form>
      {periodos === null ? <p>Carregando…</p> : periodos.length === 0 ? <Vazio>Nenhum período cadastrado.</Vazio> : (
        <div className="tabela-wrap">
          <table>
            <thead><tr><th>Semestre</th><th>Início</th><th>Fim</th><th>Situação</th><th></th></tr></thead>
            <tbody>
              {periodos.map((p) => (
                <tr key={p.id}>
                  <td>{p.semestre}</td><td>{fmtData(p.dataInicio)}</td><td>{fmtData(p.dataFim)}</td>
                  <td><Status valor={p.status} rotulo={p.status === 'ABERTO' ? 'Aberto' : 'Encerrado'} /></td>
                  <td className="acoes">{p.status === 'ABERTO' && <button className="btn perigo pequeno" onClick={() => encerrar(p)}>Encerrar período</button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function Curriculos({ cursos, disciplinas, nomeCurso }) {
  const [curriculos, setCurriculos] = useState(null)
  const [form, setForm] = useState({ semestre: '', cursoId: '', disciplinaIds: [] })
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')

  const carregar = useCallback(() => api('/secretaria/curriculos').then(setCurriculos).catch((e) => setErro(e.message)), [])
  useEffect(() => { carregar() }, [carregar])

  const doCurso = disciplinas.filter((d) => d.cursoId === form.cursoId)
  const nomeDisc = (id) => disciplinas.find((d) => d.id === id)?.codigo ?? '?'

  const alternar = (id) => setForm((f) => ({
    ...f,
    disciplinaIds: f.disciplinaIds.includes(id) ? f.disciplinaIds.filter((x) => x !== id) : [...f.disciplinaIds, id],
  }))

  const gerar = async (e) => {
    e.preventDefault(); setErro(''); setOk('')
    try {
      await api('/secretaria/curriculos', { method: 'POST', body: form })
      setOk(`Currículo ${form.semestre} de ${nomeCurso(form.cursoId)} gerado.`)
      carregar()
    } catch (err) { setErro(err.message) }
  }

  return (
    <section className="painel">
      <h3>Gerar currículo do semestre</h3>
      <Alerta onFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="ok" onFechar={() => setOk('')}>{ok}</Alerta>
      <form className="formulario" onSubmit={gerar}>
        <label>Semestre<input required placeholder="2027/1" pattern="\d{4}/[12]" value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} /></label>
        <label>Curso
          <select required value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value, disciplinaIds: [] })}>
            <option value="">— selecione —</option>
            {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </label>
        {form.cursoId && (
          <fieldset className="checks">
            <legend>Disciplinas ofertadas</legend>
            {doCurso.length === 0 && <Vazio>O curso não possui disciplinas.</Vazio>}
            {doCurso.map((d) => (
              <label key={d.id} className="check">
                <input type="checkbox" checked={form.disciplinaIds.includes(d.id)} onChange={() => alternar(d.id)} />
                <span className="mono">{d.codigo}</span> {d.nome}
              </label>
            ))}
          </fieldset>
        )}
        <div className="form-acoes"><button className="btn primario" disabled={form.disciplinaIds.length === 0}>Gerar currículo</button></div>
      </form>
      <h3>Currículos gerados</h3>
      {curriculos === null ? <p>Carregando…</p> : curriculos.length === 0 ? <Vazio>Nenhum currículo gerado.</Vazio> : (
        <div className="tabela-wrap">
          <table>
            <thead><tr><th>Semestre</th><th>Curso</th><th>Disciplinas</th></tr></thead>
            <tbody>
              {curriculos.map((c) => (
                <tr key={c.id}><td>{c.semestre}</td><td>{nomeCurso(c.cursoId)}</td><td className="mono">{c.disciplinaIds.map(nomeDisc).join(', ')}</td></tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

function Cobrancas() {
  const [itens, setItens] = useState(null)
  const [alunos, setAlunos] = useState({})
  useEffect(() => {
    api('/secretaria/cobrancas').then(setItens)
    api('/secretaria/alunos').then((l) => setAlunos(Object.fromEntries(l.map((a) => [a.id, a.nome]))))
  }, [])
  const EVENTO = { MATRICULA: 'Matrícula', CANCELAMENTO: 'Cancelamento', ENCERRAMENTO_PERIODO: 'Encerramento do período' }
  return (
    <section className="painel">
      <h3>Notificações enviadas ao sistema de cobranças</h3>
      {itens === null ? <p>Carregando…</p> : itens.length === 0 ? <Vazio>Nenhuma notificação enviada.</Vazio> : (
        <div className="tabela-wrap">
          <table>
            <thead><tr><th>Data</th><th>Evento</th><th>Aluno</th><th>Semestre</th><th>Disciplinas</th><th>Total</th></tr></thead>
            <tbody>
              {itens.map((n) => (
                <tr key={n.id}>
                  <td>{new Date(n.dataEnvio).toLocaleString('pt-BR')}</td>
                  <td>{EVENTO[n.evento]}</td>
                  <td>{alunos[n.alunoId] ?? n.alunoId}</td>
                  <td>{n.semestre}</td>
                  <td>{n.disciplinaIds.length}</td>
                  <td>{fmtMoeda(n.valorTotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
