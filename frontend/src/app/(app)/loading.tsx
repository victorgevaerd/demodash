'use client'

export default function AppLoading() {
  return (
    <div className="flex h-full flex-col gap-6">
      {/* Skeleton do Título da Página */}
      <div className="h-9 w-64 animate-pulse rounded-md bg-surface/50"></div>

      {/* Skeleton de um Card ou Conteúdo Principal */}
      <div className="h-full min-h-[70vh] w-full animate-pulse rounded-lg bg-surface/50"></div>

      {/* Skeleton de Conteúdo Secundário (se houver) */}
      <div className="flex gap-4">
        <div className="h-24 w-1/2 animate-pulse rounded-lg bg-surface/50"></div>
        <div className="h-24 w-1/2 animate-pulse rounded-lg bg-surface/50"></div>
      </div>
    </div>
  )
}
