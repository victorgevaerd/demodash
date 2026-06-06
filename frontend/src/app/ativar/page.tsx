import Image from 'next/image'
import Link from 'next/link'

import { StarsBackground } from '@/app/login/_components/stars-background'

import { AtivarForm } from './_components/ativar-form'

type Props = { searchParams: Promise<{ token?: string }> }

export default async function AtivarContaPage({ searchParams }: Readonly<Props>) {
  const { token } = await searchParams
  const tokenValido = typeof token === 'string' && token.length > 0

  return (
    <main className="relative flex min-h-screen flex-col items-center justify-center p-4">
      <StarsBackground />

      <div className="my-4 flex w-full max-w-md flex-col items-center rounded-lg bg-surface/50 p-8 shadow-xl backdrop-blur-sm">
        <div className="mb-6 flex flex-col items-center">
          <Image
            src="/demodash-logo.svg"
            alt="Logo DemoDash"
            width={80}
            height={80}
            className="rounded-full"
            priority
          />
          <h1 className="mt-4 text-2xl font-bold text-text-primary">Ativar conta</h1>
          {tokenValido && (
            <p className="mt-1 text-sm text-text-secondary">Defina sua senha para continuar</p>
          )}
        </div>

        {tokenValido ? (
          <AtivarForm token={token} />
        ) : (
          <div
            role="alert"
            className="text-center"
          >
            <p className="text-sm text-error">Link de ativação inválido ou ausente.</p>
            <p className="mt-2 text-sm text-text-secondary">
              Solicite um novo link ao administrador.
            </p>
            <Link
              href="/login"
              className="mt-4 inline-block text-sm text-action-primary hover:underline"
            >
              Voltar ao login
            </Link>
          </div>
        )}
      </div>
    </main>
  )
}
