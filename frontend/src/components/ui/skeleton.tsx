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
