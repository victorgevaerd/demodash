import LockResetOutlined from '@mui/icons-material/LockResetOutlined'
import Image from 'next/image'

import { StarsBackground } from '@/app/login/_components/stars-background'

import { AlterarSenhaForm } from './_components/alterar-senha-form'

export default async function AlterarSenhaPage({
  searchParams,
}: {
  searchParams: Promise<{ from?: string }>
}) {
  const { from } = await searchParams

  return (
    <main className="relative flex min-h-screen flex-col items-center justify-center p-4">
      <StarsBackground />

      <div className="my-4 flex w-full max-w-md flex-col items-center rounded-lg bg-surface/50 p-8 shadow-xl backdrop-blur-sm">
        <div className="mb-8 flex flex-col items-center">
          <Image
            src="/demodash-logo.svg"
            alt="Logo DemoDash"
            width={80}
            height={80}
            className="rounded-full"
            priority
          />
          <LockResetOutlined className="mt-4 h-8 w-8 text-brand-primary" />
          <h1 className="mt-2 text-2xl font-bold text-text-primary">Alterar Senha</h1>
          <p className="mt-1 text-center text-sm text-text-secondary">
            Defina uma nova senha para continuar acessando o sistema.
          </p>
        </div>

        <AlterarSenhaForm from={from} />
      </div>
    </main>
  )
}
