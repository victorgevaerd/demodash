'use client'

import CloseOutlined from '@mui/icons-material/CloseOutlined'
import { useState } from 'react'

type Option = { value: string; label: string }

type Props = {
  options: Option[]
  selected: string[]
  onChange: (selected: string[]) => void
  placeholder?: string
}

export function MultiCombobox({ options, selected, onChange, placeholder }: Readonly<Props>) {
  const [busca, setBusca] = useState('')

  const filtradas = options.filter(o => o.label.toLowerCase().includes(busca.toLowerCase()))

  const alternar = (value: string) => {
    if (selected.includes(value)) {
      onChange(selected.filter(v => v !== value))
    } else {
      onChange([...selected, value])
    }
  }

  return (
    <div>
      {selected.length > 0 && (
        <div className="mb-2 flex flex-wrap gap-1">
          {selected.map(value => {
            const opcao = options.find(o => o.value === value)
            return (
              <span
                key={value}
                className="flex items-center gap-1 rounded-full bg-action-primary/10 px-2 py-0.5 text-xs text-action-primary"
              >
                {opcao?.label ?? value}
                <button
                  type="button"
                  onClick={() => {
                    alternar(value)
                  }}
                  aria-label={`Remover ${opcao?.label ?? value}`}
                  className="rounded-full hover:bg-action-primary/20 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary"
                >
                  <CloseOutlined sx={{ fontSize: 14 }} />
                </button>
              </span>
            )
          })}
        </div>
      )}

      <input
        type="text"
        value={busca}
        onChange={e => {
          setBusca(e.target.value)
        }}
        placeholder={placeholder}
        className="block w-full rounded-md border-0 bg-background/70 py-2 pl-3 pr-3 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-inset focus:ring-primary"
      />

      <div className="mt-1 max-h-36 overflow-y-auto rounded-md border border-white/10">
        {filtradas.length === 0 && (
          <p className="px-3 py-2 text-xs text-text-secondary">Nenhuma opção encontrada</p>
        )}
        {filtradas.map(opcao => (
          <label
            key={opcao.value}
            className="flex items-center gap-2 px-3 py-1.5 text-sm text-text-primary transition-colors hover:bg-background"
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
    </div>
  )
}
