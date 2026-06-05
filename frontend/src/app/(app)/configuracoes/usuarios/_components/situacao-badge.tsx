type Props = {
  bloqueado: boolean
  pendente_ativacao: boolean
}

type SituacaoInfo = { label: string; className: string }

export function resolveSituacao(bloqueado: boolean, pendente_ativacao: boolean): SituacaoInfo {
  if (bloqueado) return { label: 'Inativo', className: 'bg-red-500/10 text-red-400' }
  if (pendente_ativacao) return { label: 'Pendente', className: 'bg-yellow-500/10 text-yellow-400' }
  return { label: 'Ativo', className: 'bg-green-500/10 text-green-400' }
}

export function SituacaoBadge({ bloqueado, pendente_ativacao }: Readonly<Props>) {
  const { label, className } = resolveSituacao(bloqueado, pendente_ativacao)
  return (
    <span
      className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${className}`}
    >
      {label}
    </span>
  )
}
