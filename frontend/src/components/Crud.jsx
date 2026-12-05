import { useCallback, useEffect, useState } from 'react'
import { api } from '../api'
import { Alerta, Vazio } from './Feedback'

/**
 * Tabela + formulário de cadastro/edição reutilizado pelas telas da secretaria.
 * campos: [{ nome, rotulo, tipo: 'text'|'number'|'password'|'email'|'select', opcoes, obrigatorio, dica }]
 */
export default function Crud({ titulo, endpoint, colunas, campos, inicial, paraForm, acoesExtras, aoMudar }) {
  const [itens, setItens] = useState(null)
  const [form, setForm] = useState(null)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')

  const carregar = useCallback(() => {
    api(endpoint).then(setItens).catch((e) => setErro(e.message))
  }, [endpoint])

  useEffect(() => { carregar() }, [carregar])

  const novo = () => { setEditandoId(null); setForm({ ...inicial }); setErro('') }
  const editar = (item) => { setEditandoId(item.id); setForm(paraForm ? paraForm(item) : { ...item }); setErro('') }

  const salvar = async (e) => {
    e.preventDefault()
    setErro('')
    try {
      const body = { ...form }
      campos.filter((c) => c.tipo === 'number').forEach((c) => { body[c.nome] = Number(body[c.nome]) })
      await api(editandoId ? `${endpoint}/${editandoId}` : endpoint, { method: editandoId ? 'PUT' : 'POST', body })
      setForm(null)
      carregar()
      aoMudar?.()
    } catch (err) {
      setErro(err.message)
    }
  }

  const excluir = async (item) => {
    if (!confirm('Confirma a exclusão?')) return
    setErro('')
    try {
      await api(`${endpoint}/${item.id}`, { method: 'DELETE' })
      carregar()
      aoMudar?.()
    } catch (err) {
      setErro(err.message)
    }
  }

  return (
    <section className="painel">
      <div className="painel-topo">
        <h3>{titulo}</h3>
        {!form && <button className="btn primario" onClick={novo}>Novo</button>}
      </div>
      <Alerta onFechar={() => setErro('')}>{erro}</Alerta>

      {form && (
        <form className="formulario" onSubmit={salvar}>
          {campos.map((c) => (
            <label key={c.nome}>
              {c.rotulo}
              {c.tipo === 'select' ? (
                <select value={form[c.nome] ?? ''} required={c.obrigatorio}
                  onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })}>
                  <option value="">— selecione —</option>
                  {c.opcoes.map((o) => <option key={o.valor} value={o.valor}>{o.rotulo}</option>)}
                </select>
              ) : (
                <input type={c.tipo || 'text'} value={form[c.nome] ?? ''}
                  required={c.obrigatorio && !(c.tipo === 'password' && editandoId)}
                  step={c.tipo === 'number' ? 'any' : undefined}
                  placeholder={c.tipo === 'password' && editandoId ? 'deixe em branco para manter' : c.dica}
                  onChange={(e) => setForm({ ...form, [c.nome]: e.target.value })} />
              )}
            </label>
          ))}
          <div className="form-acoes">
            <button className="btn primario">{editandoId ? 'Salvar alterações' : 'Cadastrar'}</button>
            <button type="button" className="btn fantasma" onClick={() => setForm(null)}>Cancelar</button>
          </div>
        </form>
      )}

      {itens === null ? <p>Carregando…</p> : itens.length === 0 ? <Vazio>Nenhum registro.</Vazio> : (
        <div className="tabela-wrap">
          <table>
            <thead><tr>{colunas.map((c) => <th key={c.rotulo}>{c.rotulo}</th>)}<th></th></tr></thead>
            <tbody>
              {itens.map((item) => (
                <tr key={item.id}>
                  {colunas.map((c) => <td key={c.rotulo}>{c.render(item)}</td>)}
                  <td className="acoes">
                    {acoesExtras?.(item)}
                    <button className="btn secundario pequeno" onClick={() => editar(item)}>Editar</button>
                    <button className="btn perigo pequeno" onClick={() => excluir(item)}>Excluir</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
