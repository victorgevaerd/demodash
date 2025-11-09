'use client'

export default function AppLoading() {
  return (
    <div className="flex h-full flex-col gap-6">
      {/* Skeleton do Título da Página */}
      <div className="bg-surface/50_animate-pulse h-9 w-64 rounded-md"></div>

      {/* Skeleton de um Card ou Conteúdo Principal */}
      <div className="bg-surface/50_animate-pulse h-full min-h-[70vh] w-full rounded-lg"></div>

      {/* Skeleton de Conteúdo Secundário (se houver) */}
      <div className="flex gap-4">
        <div className="bg-surface/50_animate-pulse h-24 w-1/2 rounded-lg"></div>
        <div className="bg-surface/50_animate-pulse h-24 w-1/2 rounded-lg"></div>
      </div>
    </div>
  )
}
