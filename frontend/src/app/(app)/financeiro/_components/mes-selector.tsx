'use client'

import ChevronLeftOutlined from '@mui/icons-material/ChevronLeftOutlined'
import ChevronRightOutlined from '@mui/icons-material/ChevronRightOutlined'
import { useRouter } from 'next/navigation'
import { useRef } from 'react'

import { formatarMesLabel, mesAnterior, proximoMes } from '../_utils'

type Props = {
  mes: string
  basePath?: string
}

export function MesSelector({ mes, basePath = '/financeiro' }: Readonly<Props>) {
  const router = useRouter()
  const inputRef = useRef<HTMLInputElement>(null)

  const irPara = (novoMes: string) => {
    router.push(`${basePath}?mes=${novoMes}`)
  }

  return (
    <div className="flex items-center gap-1 rounded-lg border border-white/10 bg-surface p-1 focus-within:border-primary">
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
      <button
        type="button"
        onClick={() => inputRef.current?.showPicker()}
        className="min-w-[6.5rem] rounded-md px-2 py-1 text-center text-sm font-medium text-text-primary transition-colors hover:bg-background"
      >
        {formatarMesLabel(mes)}
      </button>
      <input
        ref={inputRef}
        type="month"
        aria-label="Selecionar mês"
        value={mes}
        onChange={e => {
          if (e.target.value) irPara(e.target.value)
        }}
        className="sr-only"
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
