type SkeletonListProps = {
  count?: number
}

export function SkeletonList({ count = 5 }: Readonly<SkeletonListProps>) {
  return (
    <div className="space-y-2">
      {Array.from({ length: count }).map((_, i) => (
        <div
          key={i}
          className="h-12 animate-pulse rounded-lg border border-white/5 bg-white/10"
        />
      ))}
    </div>
  )
}

/** Skeleton com o formato de um gráfico: um bloco retangular alto e uma linha de legenda. */
export function SkeletonChart() {
  return (
    <div className="space-y-2">
      <div className="h-[300px] animate-pulse rounded-lg border border-white/5 bg-white/10" />
      <div className="flex flex-wrap justify-center gap-4">
        {Array.from({ length: 3 }).map((_, i) => (
          <div
            key={i}
            className="h-4 w-20 animate-pulse rounded bg-white/10"
          />
        ))}
      </div>
    </div>
  )
}
