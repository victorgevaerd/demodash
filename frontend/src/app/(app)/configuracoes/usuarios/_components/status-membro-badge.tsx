import { Badge } from '@/components/ui/badge'

type StatusMembro = 'ATIVO' | 'SENIOR' | 'INCOMPLETO' | null

const config: Record<NonNullable<StatusMembro>, { label: string; className: string }> = {
  ATIVO: {
    label: 'Ativo',
    className: 'rounded-full bg-green-500/10 text-green-400',
  },
  SENIOR: {
    label: 'Sênior',
    className: 'rounded-full bg-blue-500/10 text-blue-400',
  },
  INCOMPLETO: {
    label: 'Incompleto',
    className: 'rounded-full bg-surface text-text-secondary',
  },
}

type Props = { status: StatusMembro }

export function StatusMembroBadge({ status }: Readonly<Props>) {
  if (!status) return null
  const { label, className } = config[status]
  return (
    <Badge
      label={label}
      className={className}
    />
  )
}
