'use client'

import ExpandMoreOutlined from '@mui/icons-material/ExpandMoreOutlined'
import * as Popover from '@radix-ui/react-popover'
import { useState } from 'react'

import { inputBaseClass } from '@/lib/ui-classes'
import { cn } from '@/lib/utils'
import { normalizarTexto } from '@/utils/texto'

type Option = { value: string; label: string; group?: string }

type Props = {
  options: Option[]
  selected: string[]
  onChange: (selected: string[]) => void
  placeholder?: string
}

export function MultiCombobox({ options, selected, onChange, placeholder }: Readonly<Props>) {
  const [open, setOpen] = useState(false)
  const [busca, setBusca] = useState('')

  const filtradas = options.filter(o => normalizarTexto(o.label).includes(normalizarTexto(busca)))

  const grupos = filtradas.reduce<{ group?: string; itens: Option[] }[]>((acc, opcao) => {
    const grupoAtual = acc.at(-1)
    if (grupoAtual && grupoAtual.group === opcao.group) {
      grupoAtual.itens.push(opcao)
    } else {
      acc.push({ group: opcao.group, itens: [opcao] })
    }
    return acc
  }, [])

  const alternar = (value: string) => {
    if (selected.includes(value)) {
      onChange(selected.filter(v => v !== value))
    } else {
      onChange([...selected, value])
    }
  }

  const resumo =
    selected.length === 0
      ? (placeholder ?? 'Selecionar')
      : options
          .filter(o => selected.includes(o.value))
          .map(o => o.label)
          .join(', ')

  return (
    <Popover.Root
      open={open}
      onOpenChange={setOpen}
    >
      <Popover.Trigger asChild>
        <button
          type="button"
          className={cn(
            inputBaseClass,
            'flex w-full items-center justify-between gap-2 py-2 pl-3 pr-3 text-left text-sm focus:outline-none',
            selected.length === 0 ? 'text-text-secondary' : 'text-text-primary'
          )}
        >
          <span className="min-w-0 truncate">{resumo}</span>
          <ExpandMoreOutlined
            fontSize="small"
            className={`shrink-0 text-text-secondary transition-transform duration-200 ${open ? 'rotate-180' : ''}`}
          />
        </button>
      </Popover.Trigger>

      <Popover.Portal>
        <Popover.Content
          align="start"
          sideOffset={4}
          className="z-50 w-[var(--radix-popover-trigger-width)] rounded-md border border-white/10 bg-surface p-2 shadow-lg"
        >
          <input
            type="text"
            value={busca}
            onChange={e => {
              setBusca(e.target.value)
            }}
            placeholder="Buscar..."
            className={cn(
              inputBaseClass,
              'mb-2 block w-full px-3 py-1.5 text-sm text-text-primary focus:outline-none'
            )}
          />
          <div className="max-h-40 overflow-y-auto">
            {filtradas.length === 0 && (
              <p className="px-2 py-1.5 text-xs text-text-secondary">Nenhuma opção encontrada</p>
            )}
            {grupos.map((grupo, index) => (
              <div key={grupo.group ?? index}>
                {grupo.group && (
                  <p className="px-2 pb-1 pt-2 text-xs font-semibold uppercase tracking-wide text-text-secondary">
                    {grupo.group}
                  </p>
                )}
                {grupo.itens.map(opcao => (
                  <label
                    key={opcao.value}
                    className="flex items-center gap-2 rounded px-2 py-1.5 text-sm text-text-primary transition-colors hover:bg-background"
                  >
                    <input
                      type="checkbox"
                      checked={selected.includes(opcao.value)}
                      onChange={() => {
                        alternar(opcao.value)
                      }}
                      className="rounded border-white/20 bg-background/70 text-action-primary focus:ring-primary"
                    />
                    {opcao.label}
                  </label>
                ))}
              </div>
            ))}
          </div>
        </Popover.Content>
      </Popover.Portal>
    </Popover.Root>
  )
}
