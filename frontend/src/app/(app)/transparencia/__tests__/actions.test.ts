jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

jest.mock('next/navigation', () => ({
  redirect: jest.fn(),
}))

import { cookies } from 'next/headers'

import { consultarResumo } from '../_actions'

const mockCookieStore = { get: jest.fn() }

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

const resumoMock = {
  totalEntradas: 500,
  totalSaidas: 200,
  saldo: 300,
  porCategoria: [{ categoria: 'MENSALIDADE', total: 300 }],
  serieMensal: [{ mes: '2026-01', entradas: 500, saidas: 200 }],
}

describe('consultarResumo', () => {
  it('retorna dados do resumo em caso de sucesso', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve(resumoMock),
    } as never)

    const result = await consultarResumo({})

    expect(result.success).toBe(true)
    expect(result).toMatchObject({
      success: true,
      data: { totalEntradas: 500, totalSaidas: 200, saldo: 300 },
    })
  })

  it('monta query string correta com todos os filtros', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve(resumoMock),
    } as never)

    await consultarResumo({
      dataInicio: '2026-01-01',
      dataFim: '2026-06-30',
      tipo: 'ENTRADA',
      categoria: 'MENSALIDADE',
    })

    const [url] = jest.mocked(global.fetch).mock.calls[0]
    expect(url as string).toContain('dataInicio=2026-01-01')
    expect(url as string).toContain('dataFim=2026-06-30')
    expect(url as string).toContain('tipo=ENTRADA')
    expect(url as string).toContain('categoria=MENSALIDADE')
    expect(url as string).toContain('/v1/transparencia/financeiro/resumo')
  })

  it('não inclui parâmetros ausentes na query string', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () => Promise.resolve(resumoMock),
    } as never)

    await consultarResumo({})

    const [url] = jest.mocked(global.fetch).mock.calls[0]
    expect(url as string).not.toContain('dataInicio')
    expect(url as string).not.toContain('tipo')
    expect(url as string).toContain('/v1/transparencia/financeiro/resumo')
  })

  it('retorna erro em caso de 403', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 403,
      headers: { get: () => null, getSetCookie: () => [] },
      json: () =>
        Promise.resolve({
          status_code: 403,
          error_code: 'ACCESS_DENIED',
          message: 'Sem permissão para acessar transparência.',
          user_action: 'Solicite a permissão TRANSPARENCIA:LER.',
        }),
    } as never)

    const result = await consultarResumo({})

    expect(result.success).toBe(false)
  })
})
