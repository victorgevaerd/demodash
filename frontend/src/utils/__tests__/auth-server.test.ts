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

import { requireMe } from '../auth-server'

const mockCookieStore = {
  get: jest.fn(),
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token-abc' })
})

describe('requireMe', () => {
  it('retorna os dados do usuário e não redireciona quando /v1/me retorna 200', async () => {
    const mockData = {
      id: 'user-id',
      username: 'testuser',
      email: 'test@example.com',
      superuser: false,
      deve_alterar_senha: false,
    }
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      json: () => Promise.resolve(mockData),
    } as never)

    const me = await requireMe()

    expect(me).toEqual(mockData)
    expect(redirect).not.toHaveBeenCalled()
  })

  it('redireciona para limpeza de sessão quando /v1/me retorna 401 (sessão inválida)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
      json: () =>
        Promise.resolve({
          error_code: 'UNAUTHORIZED',
          message: 'Não autorizado',
          status_code: 401,
        }),
    } as never)

    // redirect() mockado não lança, então a execução cai no throw rehydrateError abaixo.
    await expect(requireMe()).rejects.toThrow()
    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('não redireciona e lança erro quando /v1/me retorna 500', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 500,
      json: () =>
        Promise.resolve({
          error_code: 'INTERNAL_ERROR',
          message: 'Erro interno do servidor',
          status_code: 500,
        }),
    } as never)

    await expect(requireMe()).rejects.toThrow()
    expect(redirect).not.toHaveBeenCalled()
  })

  it('não redireciona e lança erro em falha de rede (BD ou servidor fora do ar)', async () => {
    jest.spyOn(global, 'fetch').mockRejectedValue(new TypeError('Failed to fetch'))

    await expect(requireMe()).rejects.toThrow()
    expect(redirect).not.toHaveBeenCalled()
  })
})
