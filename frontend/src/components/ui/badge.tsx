type BadgeProps = {
  label: string
  className: string
}

/**
 * Primitiva base para badges de status/tag.
 * Fornece layout (inline-flex, alinhamento, tipografia) — o caller
 * passa as classes de cor, arredondamento e espaçamento específicos.
 */
export function Badge({ label, className }: Readonly<BadgeProps>) {
  return (
    <span className={`inline-flex items-center px-2 py-0.5 text-xs font-medium ${className}`}>
      {label}
    </span>
  )
}

type SistemaBadgeProps = { className?: string }

/**
 * Badge amarelo "Sistema" — indica perfis e permissões de sistema.
 * Aceita className opcional para sobrescrever layout no contexto de uso
 * (ex.: `className="ml-auto"` no permission-picker).
 */
export function SistemaBadge({ className }: Readonly<SistemaBadgeProps> = {}) {
  return (
    <span
      className={`rounded bg-yellow-500/20 px-1.5 py-0.5 text-xs text-yellow-400${className ? ` ${className}` : ''}`}
      aria-label="Perfil de sistema"
    >
      Sistema
    </span>
  )
}
