import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'
import { Alerta } from '../components/Feedback'

const HOME = { ALUNO: '/aluno', PROFESSOR: '/professor', SECRETARIA: '/secretaria' }

export default function Login() {
  const { usuario, login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (usuario) return <Navigate to={HOME[usuario.perfil]} replace />

  const enviar = async (e) => {
    e.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const u = await login(form.login.trim(), form.senha)
      navigate(HOME[u.perfil], { replace: true })
    } catch (err) {
      setErro(err.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="login-tela">
      <form className="login-cartao" onSubmit={enviar}>
        <img src="/favicon.svg" alt="" width="48" height="48" />
        <h1>Sistema de Matrículas</h1>
        <p className="sub">Acesso de alunos, professores e secretaria</p>
        <Alerta>{erro}</Alerta>
        <label>
          Usuário
          <input autoFocus required autoComplete="username" value={form.login}
            onChange={(e) => setForm({ ...form, login: e.target.value })} />
        </label>
        <label>
          Senha
          <input type="password" required autoComplete="current-password" value={form.senha}
            onChange={(e) => setForm({ ...form, senha: e.target.value })} />
        </label>
        <button className="btn primario largo" disabled={enviando}>
          {enviando ? 'Entrando…' : 'Entrar'}
        </button>
      </form>
    </div>
  )
}
