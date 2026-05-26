jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/cache', () => ({
  revalidatePath: jest.fn(),
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

jest.mock('next/navigation', () => ({
  redirect: jest.fn(),
}))

import { revalidatePath } from 'next/cache'
import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import { atualizarPerfil } from '../_actions'

const mockCookieStore = { get: jest.fn() }

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

describe('atualizarPerfil', () => {
  it('converte dataNascimento para data_nascimento no corpo da requisição', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () =>
        Promise.resolve({
          id: 'uuid',
          username: 'joao.silva',
          email: 'joao@test.com',
          nome: 'João da Silva',
          ativo: true,
        }),
    } as never)

    await atualizarPerfil('joao.silva', {
      email: 'joao@test.com',
      nome: 'João da Silva',
      dataNascimento: '2000-06-15',
    })

    const [, options] = jest.mocked(global.fetch).mock.calls[0]
    const body = JSON.parse((options!).body as string) as Record<string, unknown>
    expect(body).toHaveProperty('data_nascimento', '2000-06-15')
    expect(body).not.toHaveProperty('dataNascimento')
  })

  it('chama revalidatePath("/perfil") e redireciona para /perfil em caso de sucesso', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve({ id: 'uuid', username: 'joao.silva', email: 'joao@test.com' }),
    } as never)

    await atualizarPerfil('joao.silva', { email: 'joao@test.com' })

    expect(revalidatePath).toHaveBeenCalledWith('/perfil')
    expect(redirect).toHaveBeenCalledWith('/perfil')
  })

  it('não chama revalidatePath em caso de erro', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 422,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () =>
        Promise.resolve({
          status_code: 422,
          error_code: 'BUSINESS_RULE_VIOLATION',
          message: 'Erro.',
          user_action: 'Tente novamente.',
        }),
    } as never)

    const result = await atualizarPerfil('joao.silva', { email: 'invalido' })

    expect(result.success).toBe(false)
    expect(revalidatePath).not.toHaveBeenCalled()
  })

  it('omite campos undefined do corpo (PATCH parcial)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve({ id: 'uuid', username: 'joao.silva', email: 'novo@test.com' }),
    } as never)

    await atualizarPerfil('joao.silva', { email: 'novo@test.com' })

    const [, options] = jest.mocked(global.fetch).mock.calls[0]
    const body = JSON.parse((options!).body as string) as Record<string, unknown>
    expect(body).toHaveProperty('email', 'novo@test.com')
    expect(body).not.toHaveProperty('nome')
    expect(body).not.toHaveProperty('data_nascimento')
  })
})
