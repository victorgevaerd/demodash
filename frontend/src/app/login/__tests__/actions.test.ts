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

import { authenticate, logout } from '../_actions'

const mockCookieStore = {
  set: jest.fn(),
  delete: jest.fn(),
  get: jest.fn(),
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
})

const LOGIN_RESPONSE_MOCK = {
  ok: true,
  headers: {
    get: (header: string) =>
      header === 'set-cookie' ? 'SESSION=abc123; Path=/; Max-Age=7200; HttpOnly' : null,
    getSetCookie: () => ['SESSION=abc123; Path=/; Max-Age=7200; HttpOnly'],
  },
}

function mockLoginThenMe(deveAlterarSenha: boolean) {
  const fetchSpy = jest.spyOn(global, 'fetch')
  fetchSpy.mockResolvedValueOnce(LOGIN_RESPONSE_MOCK as never)
  fetchSpy.mockResolvedValueOnce({
    ok: true,
    json: () => Promise.resolve({ deve_alterar_senha: deveAlterarSenha }),
  } as never)
}

describe('authenticate', () => {
  it('deve armazenar cookie de sessão, limpar deve-alterar-senha e redirecionar para "/" em caso de sucesso', async () => {
    mockLoginThenMe(false)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')

    await authenticate(null, formData)

    expect(mockCookieStore.set).toHaveBeenCalledWith(
      'session',
      'abc123',
      expect.objectContaining({ httpOnly: true, path: '/' })
    )
    expect(mockCookieStore.delete).toHaveBeenCalledWith({ name: 'deve-alterar-senha', path: '/' })
    expect(redirect).toHaveBeenCalledWith('/')
  })

  it('deve redirecionar para a página original quando "from" está presente e não requer alteração de senha', async () => {
    mockLoginThenMe(false)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')
    formData.set('from', '/calendario')

    await authenticate(null, formData)

    expect(redirect).toHaveBeenCalledWith('/calendario')
  })

  it('deve definir cookie deve-alterar-senha e redirecionar para /alterar-senha preservando "from"', async () => {
    mockLoginThenMe(true)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')
    formData.set('from', '/calendario')

    await authenticate(null, formData)

    expect(mockCookieStore.set).toHaveBeenCalledWith(
      'deve-alterar-senha',
      'true',
      expect.objectContaining({ httpOnly: true, path: '/' })
    )
    expect(redirect).toHaveBeenCalledWith('/alterar-senha?from=%2Fcalendario')
  })

  it('deve redirecionar para /alterar-senha?from=/ quando deveAlterarSenha=true sem "from"', async () => {
    mockLoginThenMe(true)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')

    await authenticate(null, formData)

    expect(redirect).toHaveBeenCalledWith('/alterar-senha?from=%2F')
  })

  it('deve redirecionar para destino quando /v1/me falha (fallback sem loop)', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce(LOGIN_RESPONSE_MOCK as never)
      .mockRejectedValueOnce(new TypeError('Failed to fetch'))

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')
    formData.set('from', '/calendario')

    await authenticate(null, formData)

    expect(redirect).toHaveBeenCalledWith('/calendario')
  })

  it('deve redirecionar para "/" se "from" for inválido (open redirect)', async () => {
    mockLoginThenMe(false)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')
    formData.set('from', '//evil.com')

    await authenticate(null, formData)

    expect(redirect).toHaveBeenCalledWith('/')
  })

  it('deve retornar erro INVALID_CREDENTIALS para senha incorreta (401)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
      json: () =>
        Promise.resolve({
          status_code: 401,
          error_code: 'INVALID_CREDENTIALS',
          message: 'O email ou a palavra-passe introduzidos estão incorretos.',
          user_action: 'Por favor, verifique os seus dados de acesso e tente novamente.',
        }),
    } as never)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senhaErrada')

    const result = await authenticate(null, formData)

    expect(result.error_code).toBe('INVALID_CREDENTIALS')
    expect(redirect).not.toHaveBeenCalled()
  })

  it('deve retornar VALIDATION_ERROR com field_errors para email malformado (400)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 400,
      json: () =>
        Promise.resolve({
          status_code: 400,
          error_code: 'VALIDATION_ERROR',
          message: 'A validação falhou para 1 campo(s).',
          details: [{ field: 'email', message: 'Formato de email inválido' }],
        }),
    } as never)

    const formData = new FormData()
    formData.set('email', 'email-invalido')
    formData.set('password', 'senha123')

    const result = await authenticate(null, formData)

    expect(result.error_code).toBe('VALIDATION_ERROR')
    expect(result.field_errors).toEqual({ email: 'Formato de email inválido' })
    expect(redirect).not.toHaveBeenCalled()
  })

  it('deve retornar SESSION_MISSING quando backend não envia cookie SESSION', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      headers: {
        get: () => null,
        getSetCookie: () => [],
      },
    } as never)

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')

    const result = await authenticate(null, formData)

    expect(result.error_code).toBe('SESSION_MISSING')
    expect(mockCookieStore.set).not.toHaveBeenCalled()
    expect(redirect).not.toHaveBeenCalled()
  })

  it('deve retornar NETWORK_ERROR quando fetch lança TypeError', async () => {
    jest.spyOn(global, 'fetch').mockRejectedValue(new TypeError('Failed to fetch'))

    const formData = new FormData()
    formData.set('email', 'usuario@test.com')
    formData.set('password', 'senha123')

    const result = await authenticate(null, formData)

    expect(result.error_code).toBe('NETWORK_ERROR')
    expect(redirect).not.toHaveBeenCalled()
  })
})

describe('logout', () => {
  it('deve chamar logout no backend com o cookie SESSION e deletar os cookies locais', async () => {
    mockCookieStore.get.mockReturnValue({ value: 'abc123' })
    const fetchSpy = jest.spyOn(global, 'fetch').mockResolvedValue({ ok: true } as never)

    await logout()

    expect(fetchSpy).toHaveBeenCalledWith(
      'http://localhost:8080/v1/auth/logout',
      expect.objectContaining({
        method: 'POST',
        headers: { Cookie: 'SESSION=abc123' },
      })
    )
    expect(mockCookieStore.delete).toHaveBeenCalledWith({ name: 'deve-alterar-senha', path: '/' })
    expect(mockCookieStore.delete).toHaveBeenCalledWith({ name: 'session', path: '/' })
    expect(redirect).toHaveBeenCalledWith('/login')
  })

  it('deve deletar os cookies locais e redirecionar mesmo sem sessão ativa', async () => {
    mockCookieStore.get.mockReturnValue(undefined)
    const fetchSpy = jest.spyOn(global, 'fetch')

    await logout()

    expect(fetchSpy).not.toHaveBeenCalled()
    expect(mockCookieStore.delete).toHaveBeenCalledWith({ name: 'deve-alterar-senha', path: '/' })
    expect(mockCookieStore.delete).toHaveBeenCalledWith({ name: 'session', path: '/' })
    expect(redirect).toHaveBeenCalledWith('/login')
  })
})
