import { useEffect, useState } from 'react'
import { api, STATUS_DISCIPLINA } from '../api'
import { Alerta, Status, Vazio } from '../components/Feedback'

export default function ProfessorPage() {
  const [disciplinas, setDisciplinas] = useState(null)
  const [selecionada, setSelecionada] = useState(null)
  const [alunos, setAlunos] = useState([])
  const [erro, setErro] = useState('')

  useEffect(() => {
    api('/professor/disciplinas').then(setDisciplinas).catch((e) => setErro(e.message))
  }, [])

  const abrir = async (d) => {
    setSelecionada(d)
    setAlunos(null)
    try {
      setAlunos(await api(`/professor/disciplinas/${d.id}/alunos`))
    } catch (e) {
      setErro(e.message)
      setAlunos([])
    }
  }

  if (!disciplinas) return erro ? <Alerta>{erro}</Alerta> : <p className="centro">Carregando…</p>

  return (
    <>
      <section className="faixa">
        <div>
          <h2>Minhas disciplinas</h2>
          <p>Selecione uma disciplina para ver os alunos matriculados.</p>
        </div>
      </section>
      <Alerta onFechar={() => setErro('')}>{erro}</Alerta>
      <div className="duas-colunas">
        <section className="painel">
          {disciplinas.length === 0 ? <Vazio>Nenhuma disciplina atribuída a você.</Vazio> : (
            <ul className="lista-cartoes">
              {disciplinas.map((d) => (
                <li key={d.id}>
                  <button className={`cartao ${selecionada?.id === d.id ? 'ativo' : ''}`} onClick={() => abrir(d)}>
                    <span className="mono">{d.codigo}</span>
                    <strong>{d.nome}</strong>
                    <span className="linha">
                      <Status valor={d.status} rotulo={STATUS_DISCIPLINA[d.status]} />
                      <span>{d.totalInscritos} aluno(s)</span>
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>
        <section className="painel">
          {!selecionada ? <Vazio>Nenhuma disciplina selecionada.</Vazio> : (
            <>
              <h3>{selecionada.nome}</h3>
              {alunos === null ? <p>Carregando…</p> : alunos.length === 0 ? <Vazio>Nenhum aluno matriculado.</Vazio> : (
                <div className="tabela-wrap">
                  <table>
                    <thead><tr><th>#</th><th>Matrícula</th><th>Nome</th><th>E-mail</th></tr></thead>
                    <tbody>
                      {alunos.map((a, i) => (
                        <tr key={a.id}><td>{i + 1}</td><td className="mono">{a.matricula}</td><td>{a.nome}</td><td>{a.email ?? '—'}</td></tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </>
          )}
        </section>
      </div>
    </>
  )
}
