import type { ReactNode } from 'react'

import { BackLink } from './back-link'
import type { BreadcrumbItem } from './breadcrumbs'
import { Breadcrumbs } from './breadcrumbs'

type PageHeaderProps = {
  /** Breadcrumbs de navegação estrutural. */
  breadcrumbs?: BreadcrumbItem[]
  /** Href do link "Voltar". */
  backHref: string
  /** Título principal da página (h1). */
  title: string
  /** Descrição opcional abaixo do título. */
  description?: string
  /** Elementos adicionais ao lado do título (badges, botões de ação, etc.). */
  actions?: ReactNode
}

/**
 * Cabeçalho de página padrão: Breadcrumbs + BackLink + h1.
 * Para cabeçalhos com ações complexas no mesmo nível do título,
 * use BackLink diretamente e componha o cabeçalho manualmente.
 */
export function PageHeader({
  breadcrumbs,
  backHref,
  title,
  description,
  actions,
}: Readonly<PageHeaderProps>) {
  return (
    <div className="mb-6">
      {breadcrumbs && <Breadcrumbs items={breadcrumbs} />}
      <BackLink href={backHref} />
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">{title}</h1>
          {description && <p className="mt-1 text-sm text-text-secondary">{description}</p>}
        </div>
        {actions}
      </div>
    </div>
  )
}
