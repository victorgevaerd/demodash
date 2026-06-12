import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority, isSuperuser } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'
import { formatarDataLocal } from '@/utils/formatters'

import { MinhaFrequenciaCard } from './_components/minha-frequencia-card'
import { MiniCalendario } from './_components/mini-calendario'
import { ProximosEventosCard } from './_components/proximos-eventos-card'
import { listarEventos } from './calendario/_actions'
import { chaveDiaLocal, primeiroDiaDoMes, ultimoDiaDoMes } from './calendario/_utils/calendario-datas'
import { getMinhaFrequencia } from './frequencia/_actions'

export default async function HomePage() {
  const me = await requireMe()
  const agora = new Date()
  const ano = agora.getFullYear()
  const mes = agora.getMonth()
  const hoje = formatarDataLocal(agora)

  const podeVerCalendario = hasAuthority(me, Permissions.CALENDARIO_LER)
  const eSuperuser = isSuperuser(me)

  const [eventosResult, frequenciaResult] = await Promise.all([
    podeVerCalendario
      ? listarEventos(primeiroDiaDoMes(ano, mes), ultimoDiaDoMes(ano, mes), undefined, 0, 50)
      : Promise.resolve(null),
    !eSuperuser ? getMinhaFrequencia() : Promise.resolve(null),
  ])

  const eventosDoMes = eventosResult?.success ? eventosResult.data.content : []
  const proximosEventos = eventosDoMes
    .filter(e => chaveDiaLocal(e.data_inicio) >= hoje)
    .slice(0, 5)

  const frequencia = frequenciaResult?.success ? frequenciaResult.data : null
  const frequenciaErro =
    frequenciaResult && !frequenciaResult.success ? frequenciaResult.error.message : undefined

  return (
    <main className="p-4 md:p-8">
      <h1 className="mb-6 text-2xl font-bold text-text-primary">Início</h1>
      <div className="space-y-6">
        {podeVerCalendario && (
          <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
            <MiniCalendario
              eventos={eventosDoMes}
              ano={ano}
              mes={mes}
              hoje={hoje}
            />
            <ProximosEventosCard eventos={proximosEventos} />
          </div>
        )}
        <MinhaFrequenciaCard
          isSuperuser={eSuperuser}
          frequencia={frequencia}
          erro={frequenciaErro}
        />
      </div>
    </main>
  )
}
