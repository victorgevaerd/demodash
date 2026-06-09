import Image from 'next/image'

export default function HomePage() {
  return (
    <div className="flex h-full flex-col items-center justify-center rounded-lg bg-surface p-4 text-center shadow-lg">
      <Image
        width={128}
        height={128}
        alt="Bode Construtor"
        className="h-auto w-32"
        priority
        src={'/bode.svg'}
      />
      <h1 className="mt-8 text-3xl font-bold text-text-primary">Página em Construção</h1>
      <p className="mt-2 text-lg text-text-secondary">Nosso Bode está trabalhando duro nisso...</p>
      <p className="mt-1 text-sm text-text-secondary">(Ou talvez só comendo os fios)</p>

      <div className="mt-10 flex space-x-2">
        <div className="h-3 w-3 animate-bounce rounded-full bg-action-primary [animation-delay:-0.3s]"></div>
        <div className="h-3 w-3 animate-bounce rounded-full bg-action-primary [animation-delay:-0.15s]"></div>
        <div className="h-3 w-3 animate-bounce rounded-full bg-action-primary"></div>
      </div>
    </div>
  )
}
