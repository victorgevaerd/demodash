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

import { editarTransacao, excluirTransacao, registrarTransacao } from '../_actions'

const mockCookieStore = { get: jest.fn() }

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

describe('registrarTransacao', () => {
  it('converte valor string para number no corpo da requisição', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 201,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve({ id: 'uuid-1', tipo: 'ENTRADA', valor: 150.0 }),
    } as never)

    await registrarTransacao({
      tipo: 'ENTRADA',
      categoria_id: 'cat-mensalidade',
      valor: '150.00',
      descricao: 'Mensalidade de junho',
      data: '2025-06-01',
    })

    const body = JSON.parse(jest.mocked(global.fetch).mock.calls[0][1]?.body as string) as Record<
      string,
      unknown
    >
    expect(body.valor).toBe(150)
    expect(typeof body.valor).toBe('number')
  })

  it('chama revalidatePath("/financeiro") em caso de sucesso', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 201,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve({ id: 'uuid-1', tipo: 'ENTRADA', valor: 150.0 }),
    } as never)

    await registrarTransacao({
      tipo: 'ENTRADA',
      categoria_id: 'cat-mensalidade',
      valor: '150.00',
      descricao: 'Mensalidade',
      data: '2025-06-01',
    })

    expect(revalidatePath).toHaveBeenCalledWith('/financeiro')
    expect(revalidatePath).toHaveBeenCalledWith('/financeiro/transacoes')
  })

  it('não chama revalidatePath em caso de erro', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 403,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () =>
        Promise.resolve({
          status_code: 403,
          error_code: 'TIPO_TRANSACAO_NAO_AUTORIZADO',
          message: 'Sem permissão.',
          user_action: 'Verifique suas permissões.',
        }),
    } as never)

    const result = await registrarTransacao({
      tipo: 'SAIDA',
      categoria_id: 'cat-taxa',
      valor: '50.00',
      descricao: 'Taxa',
      data: '2025-06-01',
    })

    expect(result.success).toBe(false)
    expect(revalidatePath).not.toHaveBeenCalled()
  })
})

describe('editarTransacao', () => {
  it('omite campos undefined do corpo (PATCH parcial)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve({ id: 'uuid-1', descricao: 'Nova descrição' }),
    } as never)

    await editarTransacao('uuid-1', { descricao: 'Nova descrição' })

    const body = JSON.parse(jest.mocked(global.fetch).mock.calls[0][1]?.body as string) as Record<
      string,
      unknown
    >
    expect(body).toHaveProperty('descricao', 'Nova descrição')
    expect(body).not.toHaveProperty('valor')
    expect(body).not.toHaveProperty('categoria_id')
  })
})

describe('excluirTransacao', () => {
  it('chama DELETE e revalidatePath em caso de sucesso', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 204,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve(undefined),
    } as never)

    const result = await excluirTransacao('uuid-1')

    expect(result.success).toBe(true)
    expect(revalidatePath).toHaveBeenCalledWith('/financeiro')
    expect(revalidatePath).toHaveBeenCalledWith('/financeiro/transacoes')
    const [url, opts] = jest.mocked(global.fetch).mock.calls[0]
    expect(url as string).toContain('/v1/financeiro/transacoes/uuid-1')
    expect(opts?.method).toBe('DELETE')
  })
})
