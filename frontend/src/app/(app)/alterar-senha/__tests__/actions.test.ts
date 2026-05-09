jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/navigation', () => ({
  redirect: jest.fn(),
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import { alterarSenha } from '../_actions'

const mockCookieStore = {
  get: jest.fn(),
  set: jest.fn(),
  delete: jest.fn(),
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token-abc' })
})

function makeFormData(senhaAtual: string, senhaNova: string, from?: string) {
  const fd = new FormData()
  fd.set('senhaAtual', senhaAtual)
  fd.set('senhaNova', senhaNova)
  if (from !== undefined) fd.set('from', from)
  return fd
}

describe('alterarSenha', () => {
  it('atualiza cookie de sessão, apaga deve-alterar-senha e redireciona para "/" após 204 sem "from"', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 204,
      headers: {
        get: (h: string) => (h === 'set-cookie' ? 'SESSION=novo-token; Path=/; HttpOnly' : null),
        getSetCookie: () => ['SESSION=novo-token; Path=/; HttpOnly'],
      },
    } as never)

    await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345'))

    expect(mockCookieStore.set).toHaveBeenCalledWith(
      'session',
      'novo-token',
      expect.objectContaining({ httpOnly: true, path: '/' })
    )
    expect(mockCookieStore.delete).toHaveBeenCalledWith({ name: 'deve-alterar-senha', path: '/' })
    expect(redirect).toHaveBeenCalledWith('/')
  })

  it('redireciona para "from" após 204 quando "from" é uma rota válida', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 204,
      headers: {
        get: () => null,
        getSetCookie: () => ['SESSION=novo-token; Path=/; HttpOnly'],
      },
    } as never)

    await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345', '/dashboard'))

    expect(redirect).toHaveBeenCalledWith('/dashboard')
  })

  it('redireciona para "/" quando "from" é uma URL externa (open redirect guard)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 204,
      headers: {
        get: () => null,
        getSetCookie: () => ['SESSION=novo-token; Path=/; HttpOnly'],
      },
    } as never)

    await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345', '//evil.com'))

    expect(redirect).toHaveBeenCalledWith('/')
  })

  it('redireciona para limpeza de sessão quando não há sessão', async () => {
    mockCookieStore.get.mockReturnValue(undefined)

    await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345'))

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('redireciona para limpeza de sessão em resposta 401 (sessão inválida ou expirada)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
      headers: { get: () => null, getSetCookie: () => [] },
    } as never)

    await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345'))

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('retorna erro com field_errors.senhaAtual para BUSINESS_RULE_VIOLATION', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 400,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () =>
        Promise.resolve({
          status_code: 400,
          error_code: 'BUSINESS_RULE_VIOLATION',
          message: 'Senha atual incorreta.',
          user_action: 'Verifique a senha atual.',
        }),
    } as never)

    const result = await alterarSenha(null, makeFormData('errada', 'novaSenha12345'))

    expect(result).toMatchObject({
      error_code: 'BUSINESS_RULE_VIOLATION',
      field_errors: { senhaAtual: 'Senha atual incorreta.' },
    })
  })

  it('retorna TOO_MANY_REQUESTS para 429 com Retry-After', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 429,
      headers: {
        get: (h: string) => (h === 'Retry-After' ? '30' : null),
        getSetCookie: () => [],
      },
    } as never)

    const result = await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345'))

    expect(result).toMatchObject({
      error_code: 'TOO_MANY_REQUESTS',
      // eslint-disable-next-line @typescript-eslint/no-unsafe-assignment
      message: expect.stringContaining('30 segundos'),
    })
  })

  it('retorna NETWORK_ERROR quando fetch lança TypeError', async () => {
    jest.spyOn(global, 'fetch').mockRejectedValue(new TypeError('Failed to fetch'))

    const result = await alterarSenha(null, makeFormData('senhaAtual123', 'novaSenha12345'))

    expect(result).toMatchObject({ error_code: 'NETWORK_ERROR' })
  })
})
