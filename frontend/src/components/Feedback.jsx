export function Alerta({ tipo = 'erro', children, onFechar }) {
  if (!children) return null
  return (
    <div className={`alerta ${tipo}`} role={tipo === 'erro' ? 'alert' : 'status'}>
      <span>{children}</span>
      {onFechar && <button className="fechar" onClick={onFechar} aria-label="Fechar">×</button>}
    </div>
  )
}

export function Status({ valor, rotulo }) {
  return <span className={`status s-${String(valor).toLowerCase()}`}>{rotulo ?? valor}</span>
}

export function Vazio({ children }) {
  return <p className="vazio">{children}</p>
}
