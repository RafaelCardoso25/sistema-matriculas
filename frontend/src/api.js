const BASE = import.meta.env.VITE_API_URL || ''
const TOKEN_KEY = 'matriculas.token'

export const tokenStore = {
  get: () => { try { return localStorage.getItem(TOKEN_KEY) } catch { return null } },
  set: (t) => { try { localStorage.setItem(TOKEN_KEY, t) } catch { /* sem storage */ } },
  clear: () => { try { localStorage.removeItem(TOKEN_KEY) } catch { /* sem storage */ } },
}

let onUnauthorized = () => {}
export function setUnauthorizedHandler(fn) { onUnauthorized = fn }

export async function api(path, { method = 'GET', body } = {}) {
  const headers = { 'Content-Type': 'application/json' }
  const token = tokenStore.get()
  if (token) headers.Authorization = `Bearer ${token}`

  const res = await fetch(`${BASE}/api${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })

  if (res.status === 401 && path !== '/auth/login') {
    onUnauthorized()
    throw new Error('Sessão expirada. Faça login novamente.')
  }
  if (res.status === 204) return null

  const data = await res.json().catch(() => null)
  if (!res.ok) throw new Error(data?.mensagem || `Erro ${res.status}`)
  return data
}

export const fmtMoeda = (v) =>
  Number(v ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

export const fmtData = (iso) => {
  if (!iso) return '—'
  const [a, m, d] = iso.slice(0, 10).split('-')
  return `${d}/${m}/${a}`
}

export const STATUS_DISCIPLINA = {
  ABERTA: 'Inscrições abertas',
  LOTADA: 'Lotada (60/60)',
  ATIVA: 'Ativa',
  CANCELADA: 'Cancelada',
}
