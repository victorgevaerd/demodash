import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { isSuperuser } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { getMinhaFrequencia } from './_actions'
import { HistoricoFrequenciaCard } from './_components/historico-frequencia'

export default async function MinhaFrequenciaPage() {
  const me = await requireMe()

  if (isSuperuser(me)) {
    return (
      <main className="p-4 md:p-8">
        <Breadcrumbs items={[{ label: 'Frequência' }]} />
        <h1 className="text-2xl font-bold text-text-primary">Minha Frequência</h1>
        <div className="mt-6 rounded-xl border border-white/10 bg-surface p-6">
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
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-text-primary">Minha Frequência</h1>
        <p className="mt-1 text-sm text-text-secondary">
          Seu histórico de presença em eventos e sessões
        </p>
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
