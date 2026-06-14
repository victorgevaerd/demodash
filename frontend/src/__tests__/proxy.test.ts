const mockNext = jest.fn().mockReturnValue({ type: 'next', headers: { set: jest.fn() } })
const mockRedirect = jest
  .fn()
  .mockImplementation((url: URL) => ({ type: 'redirect', url: url.toString() }))

jest.mock('next/server', () => ({
  NextResponse: { next: mockNext, redirect: mockRedirect },
}))

import { config, proxy } from '../proxy'

function makeRequest(pathname: string, cookies: Record<string, string> = {}) {
  return {
    cookies: { get: (name: string) => (name in cookies ? { value: cookies[name] } : undefined) },
    nextUrl: { pathname },
    url: `http://localhost:3000${pathname}`,
  } as Parameters<typeof proxy>[0]
}

function matchesProxy(pathname: string): boolean {
  const pattern = config.matcher[0]
  // Next.js matches the full path — anchor to simulate its behavior
  return new RegExp(`^${pattern}$`).test(pathname)
}

function lastRedirectUrl(): URL {
  return (mockRedirect.mock.calls as [URL][][])[mockRedirect.mock.calls.length - 1][0]
}

beforeEach(() => jest.clearAllMocks())

describe('matcher — rotas que o proxy NÃO intercepta', () => {
  it.each([
    '/ativar',
    '/resetar-senha',
    '/status',
    '/_next/static/chunk.js',
    '/_next/image',
    '/manifest.webmanifest',
    '/sw.js',
    '/android-chrome-192x192.png',
    '/android-chrome-512x512.png',
    '/apple-touch-icon.png',
  ])('não intercepta %s', path => {
    expect(matchesProxy(path)).toBe(false)
  })
})

describe('matcher — rotas que o proxy SIM intercepta', () => {
  it.each(['/login', '/', '/configuracoes', '/usuarios/joao', '/alterar-senha'])(
    'intercepta %s',
    path => {
      expect(matchesProxy(path)).toBe(true)
    }
  )
})

describe('proxy() — rotas especiais sem sessão', () => {
  it('/login sem sessão passa sem redirecionar para /login', () => {
    proxy(makeRequest('/login'))
    expect(mockNext).toHaveBeenCalled()
    expect(mockRedirect).not.toHaveBeenCalled()
  })

  it('/api/sessao/limpar sem sessão passa sem redirecionar', () => {
    proxy(makeRequest('/api/sessao/limpar'))
    expect(mockNext).toHaveBeenCalled()
    expect(mockRedirect).not.toHaveBeenCalled()
  })
})

describe('proxy() — rota protegida sem sessão redireciona para /login', () => {
  it.each(['/configuracoes', '/usuarios/joao', '/'])('redireciona %s para /login', pathname => {
    proxy(makeRequest(pathname))
    expect(mockRedirect).toHaveBeenCalledTimes(1)
    const redirectUrl = new URL(lastRedirectUrl().toString())
    expect(redirectUrl.pathname).toBe('/login')
    expect(redirectUrl.searchParams.get('para')).toBe(pathname)
  })
})

describe('proxy() — /login com sessão redireciona para /', () => {
  it('redireciona /login → / quando sessão existe', () => {
    proxy(makeRequest('/login', { session: 'abc123' }))
    expect(mockRedirect).toHaveBeenCalledTimes(1)
    const redirectUrl = new URL(lastRedirectUrl().toString())
    expect(redirectUrl.pathname).toBe('/')
  })
})

describe('proxy() — deve-alterar-senha', () => {
  it('redireciona rota protegida para /alterar-senha quando deve-alterar-senha=true', () => {
    proxy(makeRequest('/configuracoes', { session: 'abc', 'deve-alterar-senha': 'true' }))
    expect(mockRedirect).toHaveBeenCalledTimes(1)
    const redirectUrl = new URL(lastRedirectUrl().toString())
    expect(redirectUrl.pathname).toBe('/alterar-senha')
  })

  it('redireciona /alterar-senha para / quando deve-alterar-senha não é true', () => {
    proxy(makeRequest('/alterar-senha', { session: 'abc' }))
    expect(mockRedirect).toHaveBeenCalledTimes(1)
    const redirectUrl = new URL(lastRedirectUrl().toString())
    expect(redirectUrl.pathname).toBe('/')
  })

  it('passa /alterar-senha quando deve-alterar-senha=true', () => {
    proxy(makeRequest('/alterar-senha', { session: 'abc', 'deve-alterar-senha': 'true' }))
    expect(mockRedirect).not.toHaveBeenCalled()
    expect(mockNext).toHaveBeenCalled()
  })
})
