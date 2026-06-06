import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'

type BackLinkProps = {
  href: string
  label?: string
}

/**
 * Link "Voltar" com ícone de seta, presente em todas as páginas de
 * detalhe/edição. Garante visibilidade consistente em mobile e desktop.
 */
export function BackLink({ href, label = 'Voltar' }: Readonly<BackLinkProps>) {
  return (
    <Link
      href={href}
      className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
    >
      <ArrowBackOutlined fontSize="small" />
      {label}
    </Link>
  )
}
