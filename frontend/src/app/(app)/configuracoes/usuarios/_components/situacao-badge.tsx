import { Badge } from '@/components/ui/badge'

type Props = {
  bloqueado: boolean
  pendenteAtivacao: boolean
}

type SituacaoInfo = { label: string; className: string }

export function resolveSituacao(bloqueado: boolean, pendenteAtivacao: boolean): SituacaoInfo {
  if (bloqueado) return { label: 'Inativo', className: 'rounded-full bg-red-500/10 text-red-400' }
  if (pendenteAtivacao)
    return { label: 'Pendente', className: 'rounded-full bg-yellow-500/10 text-yellow-400' }
  return { label: 'Ativo', className: 'rounded-full bg-green-500/10 text-green-400' }
}

export function SituacaoBadge({ bloqueado, pendenteAtivacao }: Readonly<Props>) {
  const { label, className } = resolveSituacao(bloqueado, pendenteAtivacao)
  return (
    <Badge
      label={label}
      className={className}
    />
  )
}
