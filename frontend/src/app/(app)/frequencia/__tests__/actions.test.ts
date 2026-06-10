jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/cache', () => ({
  revalidatePath: jest.fn(),
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

import { revalidatePath } from 'next/cache'
import { cookies } from 'next/headers'

import { salvarChamada } from '../../calendario/[id]/frequencia/_actions'
import { getMinhaFrequencia, listarFrequenciaMembros } from '../_actions'

const mockCookieStore = { get: jest.fn() }

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

describe('salvarChamada', () => {
  it('envia PUT com snake_case payload e chama revalidatePath em caso de sucesso', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 204,
      json: () => Promise.resolve(undefined),
    } as never)

    const presencas = [
      { membro_id: 'membro-1', presente: true },
      { membro_id: 'membro-2', presente: false },
    ]

    const result = await salvarChamada('evento-uuid', presencas)

    expect(result.success).toBe(true)
    expect(revalidatePath).toHaveBeenCalledWith('/calendario/evento-uuid/frequencia')

    const [url, opts] = jest.mocked(global.fetch).mock.calls[0]
    expect(url as string).toContain('/v1/calendario/eventos/evento-uuid/frequencia')
    expect(opts?.method).toBe('PUT')

    const body = JSON.parse(opts?.body as string) as {
      presencas: { membro_id: string; presente: boolean }[]
    }
    expect(body.presencas).toHaveLength(2)
    expect(body.presencas[0]).toEqual({ membro_id: 'membro-1', presente: true })
  })

  it('não chama revalidatePath em caso de erro', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 403,
      json: () =>
        Promise.resolve({
          status_code: 403,
          error_code: 'ACCESS_DENIED',
          message: 'Sem permissão.',
          user_action: '',
        }),
    } as never)

    const result = await salvarChamada('evento-uuid', [])

    expect(result.success).toBe(false)
    expect(revalidatePath).not.toHaveBeenCalled()
  })
})

describe('getMinhaFrequencia', () => {
  it('chama GET /v1/frequencia/me', async () => {
    const historico = {
      membro_id: 'membro-uuid',
      membro_nome: 'João',
      total_registros: 5,
      total_presencas: 4,
      percentual: 0.8,
      historico: [],
    }

    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(historico),
    } as never)

    const result = await getMinhaFrequencia()

    expect(result.success).toBe(true)
    if (result.success) {
      expect(result.data.membro_id).toBe('membro-uuid')
      expect(result.data.percentual).toBe(0.8)
    }

    const [url] = jest.mocked(global.fetch).mock.calls[0]
    expect(url as string).toContain('/v1/frequencia/me')
  })
})

describe('listarFrequenciaMembros', () => {
  it('inclui parâmetros de paginação e ordenação na URL', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () =>
        Promise.resolve({
          content: [],
          total_elements: 0,
          total_pages: 0,
          number: 0,
          size: 20,
        }),
    } as never)

    await listarFrequenciaMembros(0, 20)

    const [url] = jest.mocked(global.fetch).mock.calls[0]
    expect(url as string).toContain('/v1/frequencia/membros')
    expect(url as string).toContain('page=0')
    expect(url as string).toContain('sort=totalPresencas,desc')
  })
})
