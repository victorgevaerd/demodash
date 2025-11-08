'use client'

import { useEffect, useState } from 'react'

import { SeededRandom } from '../../../lib/seeded-random'

type Star = {
  id: number
  style: React.CSSProperties
  size: string
}

function generateStars(timestamp: number): Star[] {
  const random = new SeededRandom(timestamp)
  return Array.from({ length: 100 }).map((_, i) => ({
    id: i,
    style: {
      left: `${random.nextRange(0, 100).toFixed(8)}%`,
      top: `${random.nextRange(0, 100).toFixed(8)}%`,
      animationDelay: `${random.nextRange(0, 2).toFixed(8)}s`,
      animationDuration: `${random.nextRange(1.5, 3).toFixed(8)}s`,
    } as React.CSSProperties,
    size: random.next() > 0.7 ? 'w-1 h-1' : 'w-0.5 h-0.5',
  }))
}

// Semente inicial para SSR
const INITIAL_SEED = 12345

export function useClientStars() {
  // Gera estrelas iniciais com semente fixa
  const [stars, setStars] = useState(() => generateStars(INITIAL_SEED))
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    if (!mounted) {
      requestAnimationFrame(() => {
        setMounted(true)
        setStars(generateStars(Math.floor(Math.random() * Number.MAX_SAFE_INTEGER)))
      })
    }
  }, [mounted])

  return { stars, isClient: mounted }
}
