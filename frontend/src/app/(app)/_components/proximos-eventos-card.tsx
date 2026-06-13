import CalendarTodayOutlined from '@mui/icons-material/CalendarTodayOutlined'
import Link from 'next/link'

import { Badge } from '@/components/ui/badge'
import { formatDateTime } from '@/utils/formatters'

import type { EventoItem, TipoEvento } from '../calendario/_types'
import { TIPO_EVENTO_LABELS } from '../calendario/_types'

const TIPO_EVENTO_BADGE_COR: Record<TipoEvento, string> = {
  SESSAO: 'rounded bg-brand-primary/20 text-brand-primary',
  REUNIAO: 'rounded bg-action-primary/20 text-action-primary',
  SOCIAL: 'rounded bg-success-400/20 text-success-400',
  EXTERNO: 'rounded bg-warning/20 text-warning',
  OUTRO: 'rounded bg-white/10 text-text-secondary',
}

type Props = {
  eventos: EventoItem[]
}

export function ProximosEventosCard({ eventos }: Readonly<Props>) {
  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4">
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-sm font-semibold text-text-primary">Próximos Eventos</h2>
        <Link
          href="/calendario"
          className="text-xs text-brand-primary hover:underline"
        >
          Ver todos
        </Link>
      </div>

      {eventos.length === 0 ? (
        <div className="py-6 text-center">
          <CalendarTodayOutlined
            className="text-text-secondary/40"
            fontSize="large"
          />
          <p className="mt-2 text-sm text-text-secondary">Nenhum evento próximo.</p>
        </div>
      ) : (
        <div className="space-y-2">
          {eventos.map(evento => (
            <div
              key={evento.id}
              className="flex items-start gap-3 rounded-lg border border-white/5 p-3"
            >
              <div className="min-w-0 flex-1">
                <div className="flex flex-wrap items-center gap-1.5">
                  <Badge
                    label={TIPO_EVENTO_LABELS[evento.tipo]}
                    className={TIPO_EVENTO_BADGE_COR[evento.tipo]}
                  />
                  <p className="truncate text-sm font-medium text-text-primary">{evento.titulo}</p>
                </div>
                <p className="mt-0.5 text-xs text-text-secondary">
                  {evento.dia_inteiro ? 'Dia inteiro' : formatDateTime(evento.data_inicio)}
                </p>
                {evento.local && (
                  <p className="mt-0.5 truncate text-xs text-text-secondary">{evento.local}</p>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
