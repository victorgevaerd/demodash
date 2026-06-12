'use client'

import { useEffect, useState } from 'react'

/**
 * Retorna `true` quando o viewport for menor que o breakpoint `md` do Tailwind (< 768 px).
 * O estado inicial é lido diretamente do `matchMedia` (lazy initializer), sendo SSR-safe
 * pois o initializer retorna `false` no servidor (`typeof window === 'undefined'`).
 * Primeira exceção deliberada ao padrão Tailwind-only de responsividade do projeto:
 * necessária para escolher a visão padrão do calendário conforme o dispositivo.
 */
export function useIsMobile(): boolean {
  const [isMobile, setIsMobile] = useState<boolean>(() => {
    if (typeof window === 'undefined') return false
    return window.matchMedia('(max-width: 767px)').matches
  })

  useEffect(() => {
    const mq = window.matchMedia('(max-width: 767px)')
    const handler = (e: MediaQueryListEvent) => {
      setIsMobile(e.matches)
    }
    mq.addEventListener('change', handler)
    return () => {
      mq.removeEventListener('change', handler)
    }
  }, [])

  return isMobile
}
