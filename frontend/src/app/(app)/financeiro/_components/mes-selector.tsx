'use client'

import ChevronLeftOutlined from '@mui/icons-material/ChevronLeftOutlined'
import ChevronRightOutlined from '@mui/icons-material/ChevronRightOutlined'
import { useRouter } from 'next/navigation'

import { mesAnterior, proximoMes } from '../_utils'

type Props = {
  mes: string
}

export function MesSelector({ mes }: Readonly<Props>) {
  const router = useRouter()

  const irPara = (novoMes: string) => {
    router.push(`/financeiro?mes=${novoMes}`)
  }

  return (
    <div className="flex items-center gap-1 rounded-lg border border-white/10 bg-surface p-1">
      <button
        type="button"
        aria-label="Mês anterior"
        onClick={() => {
          irPara(mesAnterior(mes))
        }}
        className="rounded-md p-1.5 text-text-secondary transition-colors hover:bg-background hover:text-text-primary"
      >
        <ChevronLeftOutlined fontSize="small" />
      </button>
      <input
        type="month"
        aria-label="Selecionar mês"
        value={mes}
        onChange={e => {
          if (e.target.value) irPara(e.target.value)
        }}
        className="rounded-md bg-transparent px-2 py-1 text-sm text-text-primary [color-scheme:dark]"
      />
      <button
        type="button"
        aria-label="Próximo mês"
        onClick={() => {
          irPara(proximoMes(mes))
        }}
        className="rounded-md p-1.5 text-text-secondary transition-colors hover:bg-background hover:text-text-primary"
      >
        <ChevronRightOutlined fontSize="small" />
      </button>
    </div>
  )
}
