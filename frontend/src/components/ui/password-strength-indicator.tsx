export type Strength = 'fraca' | 'media' | 'forte'

export function calcularForca(senha: string): Strength {
  if (senha.length === 0) return 'fraca'
  const temLetra = /[a-zA-Z]/.test(senha)
  const temDigito = /\d/.test(senha)
  if (senha.length >= 12 && temLetra && temDigito) return 'forte'
  if (senha.length >= 8 && (temLetra || temDigito)) return 'media'
  return 'fraca'
}

const config: Record<Strength, { label: string; color: string; textColor: string; bars: number }> =
  {
    fraca: { label: 'Fraca', color: 'bg-error', textColor: 'text-error', bars: 1 },
    media: { label: 'Média', color: 'bg-yellow-400', textColor: 'text-yellow-400', bars: 2 },
    forte: { label: 'Forte', color: 'bg-green-500', textColor: 'text-green-400', bars: 3 },
  }

type Props = { senha: string }

export function PasswordStrengthIndicator({ senha }: Readonly<Props>) {
  if (!senha) return null

  const forca = calcularForca(senha)
  const { label, color, textColor, bars } = config[forca]

  return (
    <div
      aria-live="polite"
      className="mt-1"
    >
      <div className="flex gap-1">
        {[1, 2, 3].map(barIndex => (
          <div
            key={barIndex}
            className={`h-1 flex-1 rounded-full transition-colors ${barIndex <= bars ? color : 'bg-surface'}`}
          />
        ))}
      </div>
      <p className="mt-1 text-xs text-text-secondary">
        Força da senha: <span className={textColor}>{label}</span>
      </p>
    </div>
  )
}
