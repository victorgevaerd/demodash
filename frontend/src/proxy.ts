import { type NextRequest, NextResponse } from 'next/server'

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

  if (!session) {
    // Guarda a URL que ele tentou acessar para redirecionar de volta depois
    const loginUrl = new URL('/login', request.url)
    // Ex: /calendar -> /login?from=/calendar
    loginUrl.searchParams.set('from', pathname)
    return NextResponse.redirect(loginUrl)
  }

  // Cookie leve que sinaliza troca de senha obrigatória — evita round-trip ao backend em
  // cada request e garante o redirect mesmo para rotas fora do grupo (app) (ex.: 404).
  // Route Handler de limpeza de cookies — deve passar sem interceptação mesmo quando
  // deve-alterar-senha=true, pois é ele quem apaga os cookies e redireciona.
  if (pathname === '/api/sessao/limpar') {
    return nextWithPathname(request)
  }

  const deveAlterarSenha = request.cookies.get('deve-alterar-senha')?.value === 'true'

  if (deveAlterarSenha && pathname !== '/alterar-senha') {
    const alterarSenhaUrl = new URL('/alterar-senha', request.url)
    alterarSenhaUrl.searchParams.set('from', pathname)
    return NextResponse.redirect(alterarSenhaUrl)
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
  matcher: [`/((?!status|_next/static|_next/image|demodash-logo\\.svg|favicon\\.ico).*)`],
}
