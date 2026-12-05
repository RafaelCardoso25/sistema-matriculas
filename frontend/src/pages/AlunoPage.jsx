import { useCallback, useEffect, useMemo, useState } from 'react'
import { api, fmtData, fmtMoeda, STATUS_DISCIPLINA } from '../api'
import { Alerta, Status, Vazio } from '../components/Feedback'

const LIMITE = { OBRIGATORIA: 4, OPTATIVA: 2 }

export default function AlunoPage() {
  const [periodo, setPeriodo] = useState(undefined)
  const [ofertas, setOfertas] = useState([])
  const [matriculas, setMatriculas] = useState([])
  const [erro, setErro] = useState('')
  const [ok, setOk] = useState('')
  const [ocupado, setOcupado] = useState(null)

  const carregar = useCallback(async () => {
    try {
      const [p, m] = await Promise.all([api('/aluno/periodo'), api('/aluno/matriculas')])
      setPeriodo(p)
      setMatriculas(m)
      setOfertas(p ? await api('/aluno/disciplinas-ofertadas') : [])
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => { carregar() }, [carregar])

  const doSemestre = useMemo(
    () => matriculas.filter((m) => periodo && m.semestre === periodo.semestre && m.status === 'ATIVA'),
    [matriculas, periodo],
  )
  const usados = {
    OBRIGATORIA: doSemestre.filter((m) => m.tipo === 'OBRIGATORIA').length,
    OPTATIVA: doSemestre.filter((m) => m.tipo === 'OPTATIVA').length,
  }
  const matriculadoEm = new Set(doSemestre.map((m) => m.disciplinaId))
  const valorPorDisciplina = Object.fromEntries(ofertas.map((d) => [d.id, d.valor]))
  const total = doSemestre.reduce((s, m) => s + Number(valorPorDisciplina[m.disciplinaId] ?? 0), 0)

  const executar = async (chave, acao, mensagem) => {
    setErro(''); setOk(''); setOcupado(chave)
    try {
      await acao()
      setOk(mensagem)
      await carregar()
    } catch (e) {
      setErro(e.message)
    } finally {
      setOcupado(null)
    }
  }

  const matricular = (d, tipo) => executar(d.id + tipo,
    () => api('/aluno/matriculas', { method: 'POST', body: { disciplinaId: d.id, tipo } }),
    `Matrícula em ${d.nome} realizada. O sistema de cobranças foi notificado.`)

  const cancelar = (m) => {
    if (!confirm(`Cancelar a matrícula em ${m.disciplinaNome}?`)) return
    executar(m.id, () => api(`/aluno/matriculas/${m.id}`, { method: 'DELETE' }),
      `Matrícula em ${m.disciplinaNome} cancelada.`)
  }

  if (periodo === undefined && !erro) return <p className="centro">Carregando…</p>

  return (
    <>
      <section className="faixa">
        {periodo ? (
          <>
            <div>
              <h2>Matrículas {periodo.semestre}</h2>
              <p>Período aberto de {fmtData(periodo.dataInicio)} a {fmtData(periodo.dataFim)}</p>
            </div>
            <div className="contadores">
              <Contador rotulo="Obrigatórias" usado={usados.OBRIGATORIA} limite={LIMITE.OBRIGATORIA} />
              <Contador rotulo="Optativas" usado={usados.OPTATIVA} limite={LIMITE.OPTATIVA} />
              <div className="contador"><strong>{fmtMoeda(total)}</strong><span>valor do semestre</span></div>
            </div>
          </>
        ) : (
          <div>
            <h2>Nenhum período de matrículas aberto</h2>
            <p>Você pode consultar suas matrículas abaixo. Novas inscrições e cancelamentos só são possíveis durante o período.</p>
          </div>
        )}
      </section>

      <Alerta onFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="ok" onFechar={() => setOk('')}>{ok}</Alerta>

      {periodo && (
        <section className="painel">
          <h3>Disciplinas ofertadas</h3>
          {ofertas.length === 0 ? <Vazio>Nenhuma disciplina ofertada para o seu curso neste semestre.</Vazio> : (
            <div className="tabela-wrap">
              <table>
                <thead>
                  <tr><th>Código</th><th>Disciplina</th><th>Professor</th><th>Créd.</th><th>Valor</th><th>Vagas</th><th>Situação</th><th></th></tr>
                </thead>
                <tbody>
                  {ofertas.map((d) => {
                    const ja = matriculadoEm.has(d.id)
                    const fechada = d.status !== 'ABERTA'
                    return (
                      <tr key={d.id}>
                        <td className="mono">{d.codigo}</td>
                        <td>{d.nome}</td>
                        <td>{d.professorNome ?? '—'}</td>
                        <td>{d.creditos}</td>
                        <td>{fmtMoeda(d.valor)}</td>
                        <td>{d.vagasRestantes}/60</td>
                        <td><Status valor={d.status} rotulo={STATUS_DISCIPLINA[d.status]} /></td>
                        <td className="acoes">
                          {ja ? <span className="tag">Matriculado</span> : (
                            <>
                              <button className="btn primario pequeno"
                                disabled={fechada || usados.OBRIGATORIA >= 4 || ocupado}
                                onClick={() => matricular(d, 'OBRIGATORIA')}>Obrigatória</button>
                              <button className="btn secundario pequeno"
                                disabled={fechada || usados.OPTATIVA >= 2 || ocupado}
                                onClick={() => matricular(d, 'OPTATIVA')}>Optativa</button>
                            </>
                          )}
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>
      )}

      <section className="painel">
        <h3>Minhas matrículas</h3>
        {matriculas.length === 0 ? <Vazio>Você ainda não possui matrículas.</Vazio> : (
          <div className="tabela-wrap">
            <table>
              <thead>
                <tr><th>Semestre</th><th>Disciplina</th><th>Tipo</th><th>Matrícula</th><th>Disciplina</th><th></th></tr>
              </thead>
              <tbody>
                {matriculas.map((m) => (
                  <tr key={m.id} className={m.status === 'CANCELADA' ? 'apagada' : ''}>
                    <td>{m.semestre}</td>
                    <td><span className="mono">{m.disciplinaCodigo}</span> {m.disciplinaNome}</td>
                    <td>{m.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
                    <td><Status valor={m.status} rotulo={m.status === 'ATIVA' ? 'Ativa' : 'Cancelada'} /></td>
                    <td>{m.disciplinaStatus && <Status valor={m.disciplinaStatus} rotulo={STATUS_DISCIPLINA[m.disciplinaStatus]} />}</td>
                    <td className="acoes">
                      {periodo && m.status === 'ATIVA' && m.semestre === periodo.semestre && (
                        <button className="btn perigo pequeno" disabled={ocupado} onClick={() => cancelar(m)}>Cancelar</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  )
}

function Contador({ rotulo, usado, limite }) {
  return (
    <div className={`contador ${usado >= limite ? 'cheio' : ''}`}>
      <strong>{usado}/{limite}</strong>
      <span>{rotulo}</span>
    </div>
  )
}
