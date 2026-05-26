export function SkeletonList({ count = 5 }: Readonly<{ count?: number }>) {
  return (
    <div className="space-y-2">
      {Array.from({ length: count }).map((_, i) => (
        <div
          key={i}
          className="h-12 animate-pulse rounded-lg bg-surface"
        />
      ))}
    </div>
  )
}
