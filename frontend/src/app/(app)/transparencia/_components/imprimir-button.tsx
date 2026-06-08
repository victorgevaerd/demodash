'use client'

import PrintOutlined from '@mui/icons-material/PrintOutlined'

export function ImprimirButton() {
  return (
    <button
      onClick={() => {
        window.print()
      }}
      type="button"
      className="flex items-center gap-2 rounded-lg border border-white/20 bg-surface px-4 py-2 text-sm font-medium text-text-primary transition-colors hover:bg-surface/80 print:hidden"
    >
      <PrintOutlined fontSize="small" />
      Imprimir / Exportar PDF
    </button>
  )
}
