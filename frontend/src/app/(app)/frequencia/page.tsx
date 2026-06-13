import PeopleOutlined from '@mui/icons-material/PeopleOutlined'
import Link from 'next/link'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority, isSuperuser } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { getMinhaFrequencia } from './_actions'
import { HistoricoFrequenciaCard } from './_components/historico-frequencia'

export default async function MinhaFrequenciaPage() {
  const me = await requireMe()
  const temPermissaoRelatorio = hasAuthority(me, Permissions.FREQUENCIA_LER_TODOS)

  if (isSuperuser(me)) {
    return (
      <main className="p-4 md:p-8">
        <Breadcrumbs items={[{ label: 'Frequência' }]} />
        <div className="mb-6 flex flex-wrap items-start justify-between gap-3">
          <h1 className="text-2xl font-bold text-text-primary">Minha Frequência</h1>
          {temPermissaoRelatorio && (
            <Link
              href="/frequencia/membros"
              className="inline-flex items-center gap-1.5 rounded-lg bg-brand-primary/10 px-3 py-2 text-sm font-medium text-brand-primary hover:bg-brand-primary/20"
            >
              <PeopleOutlined fontSize="small" />
              Relatório de todos os membros
            </Link>
          )}
        </div>
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <p className="text-sm text-text-secondary">
            Superusuários não possuem registro de frequência. Esta funcionalidade é destinada aos
            membros do capítulo.
          </p>
        </div>
      </main>
    )
  }

  const result = await getMinhaFrequencia()

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs items={[{ label: 'Frequência' }]} />
      <div className="mb-6 flex flex-wrap items-start justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Minha Frequência</h1>
          <p className="mt-1 text-sm text-text-secondary">
            Seu histórico de presença em eventos e sessões
          </p>
        </div>
        {temPermissaoRelatorio && (
          <Link
            href="/frequencia/membros"
            className="inline-flex items-center gap-1.5 rounded-lg bg-brand-primary/10 px-3 py-2 text-sm font-medium text-brand-primary hover:bg-brand-primary/20"
          >
            <PeopleOutlined fontSize="small" />
            Relatório de todos os membros
          </Link>
        )}
      </div>

      {!result.success ? (
        <div
          role="alert"
          className="rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {result.error.message}
        </div>
      ) : (
        <HistoricoFrequenciaCard dados={result.data} />
      )}
    </main>
  )
}
