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
  matcher: [`/((?!status|_next/static|_next/image|demodash-logo\\.svg|favicon\\.ico).*)`],
}
