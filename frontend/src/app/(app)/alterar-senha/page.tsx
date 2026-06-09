import LockResetOutlined from '@mui/icons-material/LockResetOutlined'
import { env } from 'env.mts'
import { cookies } from 'next/headers'
import Image from 'next/image'
import { redirect } from 'next/navigation'

import { StarsBackground } from '@/app/login/_components/stars-background'

import { AlterarSenhaForm } from './_components/alterar-senha-form'

type Props = {
  searchParams: Promise<{ para?: string }>
}

export default async function AlterarSenhaPage({ searchParams }: Readonly<Props>) {
  const { para } = await searchParams

  const cookieStore = await cookies()
  const sessionToken = cookieStore.get('session')?.value

  if (!sessionToken) {
    redirect('/api/sessao/limpar?para=/login')
  }

  // redirect() lança um erro especial (NEXT_REDIRECT) que não pode ser capturado por
  // um catch genérico — a chamada deve ficar fora do try/catch.
  let redirectTarget: string | null = null
  try {
    const meResponse = await fetch(`${env.SERVER_API_URL}/v1/me`, {
      headers: { Cookie: `SESSION=${sessionToken}` },
      cache: 'no-store',
    })

    if (meResponse.status === 401) {
      // Sessão expirada ou invalidada (ex.: outro dispositivo trocou a senha)
      redirectTarget = '/api/sessao/limpar?para=/login'
    } else if (meResponse.ok) {
      const body = (await meResponse.json()) as { deve_alterar_senha: boolean }
      if (!body.deve_alterar_senha) {
        // Senha já foi trocada em outro dispositivo — limpa cookies e vai para home
        redirectTarget = '/api/sessao/limpar?para=/'
      }
    }
  } catch {
    // Erro de rede — permite a página renderizar; o formulário falhará com erro de rede
  }

  if (redirectTarget) {
    redirect(redirectTarget)
  }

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
          <LockResetOutlined className="mt-4 h-8 w-8 text-action-primary" />
          <h1 className="mt-2 text-2xl font-bold text-text-primary">Alterar Senha</h1>
          <p className="mt-1 text-center text-sm text-text-secondary">
            Defina uma nova senha para continuar acessando o sistema.
          </p>
        </div>

        <AlterarSenhaForm para={para} />
      </div>
    </main>
  )
}
