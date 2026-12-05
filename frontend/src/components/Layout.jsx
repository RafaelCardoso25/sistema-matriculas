import { useAuth } from '../AuthContext'

const ROTULO = { ALUNO: 'Aluno', PROFESSOR: 'Professor', SECRETARIA: 'Secretaria' }

export default function Layout({ children }) {
  const { usuario, logout } = useAuth()
  return (
    <div className="app">
      <header className="topo">
        <div className="marca">
          <img src="/favicon.svg" alt="" width="28" height="28" />
          <span>Sistema de Matrículas</span>
        </div>
        <div className="usuario">
          <span className="selo">{ROTULO[usuario.perfil]}</span>
          <span className="nome">{usuario.nome}</span>
          <button className="btn fantasma" onClick={logout}>Sair</button>
        </div>
      </header>
      <main className="conteudo">{children}</main>
    </div>
  )
}
