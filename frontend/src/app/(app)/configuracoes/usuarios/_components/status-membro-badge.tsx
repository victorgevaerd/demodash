type StatusMembro = 'ATIVO' | 'SENIOR' | 'INCOMPLETO' | null

const config: Record<NonNullable<StatusMembro>, { label: string; className: string }> = {
  ATIVO: {
    label: 'Ativo',
    className: 'bg-green-500/10 text-green-400',
  },
  SENIOR: {
    label: 'Sênior',
    className: 'bg-blue-500/10 text-blue-400',
  },
  INCOMPLETO: {
    label: 'Incompleto',
    className: 'bg-surface text-text-secondary',
  },
}

type Props = { status: StatusMembro }

export function StatusMembroBadge({ status }: Readonly<Props>) {
  if (!status) return null
  const { label, className } = config[status]
  return (
    <span
      className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${className}`}
    >
      {label}
    </span>
  )
}
