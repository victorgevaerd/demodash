import { type NextRequest, NextResponse } from 'next/server'

import { buildRedirectUrl } from '@/utils/redirect'

function nextWithPathname(request: NextRequest) {
  const response = NextResponse.next()
  response.headers.set('x-pathname', request.nextUrl.pathname)
  return response
}

export function proxy(request: NextRequest) {
  const session = request.cookies.get('session')
  const { pathname } = request.nextUrl

  if (pathname === '/login') {
    if (session) {
      return NextResponse.redirect(new URL('/', request.url))
    }
    return nextWithPathname(request)
  }

  // Route Handler de limpeza de cookies — passa sem interceptação independente
  // do estado dos cookies, pois é ele quem os apaga e redireciona.
  if (pathname === '/api/sessao/limpar') {
    return nextWithPathname(request)
  }

  if (!session) {
    // Guarda a URL que ele tentou acessar para redirecionar de volta depois
    // Ex: /calendario -> /login?para=%2Fcalendario
    return NextResponse.redirect(new URL(buildRedirectUrl('/login', pathname), request.url))
  }

  const deveAlterarSenha = request.cookies.get('deve-alterar-senha')?.value === 'true'

  if (deveAlterarSenha && pathname !== '/alterar-senha') {
    return NextResponse.redirect(new URL(buildRedirectUrl('/alterar-senha', pathname), request.url))
  }

  if (!deveAlterarSenha && pathname === '/alterar-senha') {
    return NextResponse.redirect(new URL('/', request.url))
  }

  return nextWithPathname(request)
}

export const config = {
  // /status é intencionalmente excluído do matcher — o dashboard de status do sistema
  // permanece público (útil para monitoramento externo e SRE). TODO: quando o dashboard
  // for expandido para exibir dados sensíveis, filtrar o JSON de resposta do backend para
  // usuários anônimos (ex: omitir detalhes de infra, expor apenas health: ok/degraded).
  matcher: [
    `/((?!status|ativar|resetar-senha|_next/static|_next/image|demodash-logo\\.svg|favicon\\.ico|manifest\\.webmanifest|sw\\.js|android-chrome-.*\\.png|apple-touch-icon\\.png).*)`,
  ],
}
