type Props = { ativo: boolean }

export function SituacaoBadge({ ativo }: Readonly<Props>) {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${
        ativo ? 'bg-green-500/10 text-green-400' : 'bg-yellow-500/10 text-yellow-400'
      }`}
    >
      {ativo ? 'Ativo' : 'Pendente'}
    </span>
  )
}
