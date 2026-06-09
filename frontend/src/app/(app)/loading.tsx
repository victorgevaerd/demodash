'use client'

export default function AppLoading() {
  return (
    <div className="flex h-full flex-col gap-6">
      {/* Skeleton do Título da Página */}
      <div className="h-9 w-64 animate-pulse rounded-md bg-surface/50"></div>

      {/* Skeleton do Conteúdo Principal */}
      <div className="h-full min-h-[70vh] w-full animate-pulse rounded-lg bg-surface/50"></div>
    </div>
  )
}
