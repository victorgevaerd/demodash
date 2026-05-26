import { cookies, headers } from 'next/headers'
import { redirect } from 'next/navigation'

import { getMeFromSession } from '@/utils/auth-server'
import { buildRedirectUrl } from '@/utils/redirect'

import { AppShell } from './_components/app-shell'

export default async function AppLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  const [cookieStore, headersList] = await Promise.all([cookies(), headers()])
  const sessionToken = cookieStore.get('session')?.value
  const pathname = headersList.get('x-pathname') ?? '/'

  // O middleware já garante autenticação e redireciona com base no cookie
  // `deve-alterar-senha`. O layout lê o mesmo cookie como segunda linha de
  // defesa para páginas do grupo (app) que não passaram pelo middleware redirect.
  if (sessionToken) {
    const deveAlterarSenha = cookieStore.get('deve-alterar-senha')?.value === 'true'

    if (deveAlterarSenha && pathname !== '/alterar-senha') {
      redirect(buildRedirectUrl('/alterar-senha', pathname))
    }
    if (!deveAlterarSenha && pathname === '/alterar-senha') {
      redirect('/')
    }
  }

  if (pathname === '/alterar-senha') {
    return <>{children}</>
  }

  const me = await getMeFromSession()
  if (!me) redirect('/login')

  return <AppShell me={me}>{children}</AppShell>
}
