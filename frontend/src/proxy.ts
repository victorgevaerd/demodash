import { type NextRequest, NextResponse } from 'next/server'

export function proxy(request: NextRequest) {
  const session = request.cookies.get('session')
  const { pathname } = request.nextUrl

  if (pathname === '/login') {
    if (session) {
      return NextResponse.redirect(new URL('/', request.url))
    }
    return NextResponse.next()
  }

  if (!session) {
    // Guarda a URL que ele tentou acessar para redirecionar de volta depois
    const loginUrl = new URL('/login', request.url)
    // Ex: /calendar -> /login?from=/calendar
    loginUrl.searchParams.set('from', pathname)
    return NextResponse.redirect(loginUrl)
  }

  return NextResponse.next()
}

export const config = {
  // /status é intencionalmente excluído do matcher — o dashboard de status do sistema
  // permanece público (útil para monitoramento externo e SRE). TODO: quando o dashboard
  // for expandido para exibir dados sensíveis, filtrar o JSON de resposta do backend para
  // usuários anônimos (ex: omitir detalhes de infra, expor apenas health: ok/degraded).
  matcher: [`/((?!status|_next/static|_next/image|demodash-logo\\.svg|favicon\\.ico).*)`],
}
