import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Layout from './components/Layout'
import Login from './pages/Login'
import AlunoPage from './pages/AlunoPage'
import ProfessorPage from './pages/ProfessorPage'
import SecretariaPage from './pages/SecretariaPage'

const HOME = { ALUNO: '/aluno', PROFESSOR: '/professor', SECRETARIA: '/secretaria' }

function Protegida({ perfil, children }) {
  const { usuario, carregando } = useAuth()
  if (carregando) return <p className="centro">Carregando…</p>
  if (!usuario) return <Navigate to="/login" replace />
  if (usuario.perfil !== perfil) return <Navigate to={HOME[usuario.perfil]} replace />
  return <Layout>{children}</Layout>
}

export default function App() {
  const { usuario, carregando } = useAuth()
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/aluno" element={<Protegida perfil="ALUNO"><AlunoPage /></Protegida>} />
      <Route path="/professor" element={<Protegida perfil="PROFESSOR"><ProfessorPage /></Protegida>} />
      <Route path="/secretaria" element={<Protegida perfil="SECRETARIA"><SecretariaPage /></Protegida>} />
      <Route
        path="*"
        element={carregando ? null : <Navigate to={usuario ? HOME[usuario.perfil] : '/login'} replace />}
      />
    </Routes>
  )
}
