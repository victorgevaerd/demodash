'use client'

import { useClientStars } from '@/app/login/_hooks/use-client-stars'
import { cn } from '@/lib/utils'

export function StarsBackground() {
  const { stars, isClient } = useClientStars()

  // Não mostra nada até que estejamos nos client components
  if (!isClient) {
    return null
  }

  return (
    <div className="absolute inset-0 -z-10 overflow-hidden">
      {stars.map(star => (
        <div
          key={star.id}
          className={cn('absolute animate-star-shine rounded-full bg-brand-light-gray', star.size)}
          style={star.style}
        />
      ))}
    </div>
  )
}
