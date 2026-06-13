jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/navigation', () => ({
  redirect: jest.fn().mockImplementation((url: string) => {
    throw Object.assign(new Error('NEXT_REDIRECT'), { digest: `NEXT_REDIRECT;${url}` })
  }),
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

jest.mock('@/components/app/breadcrumbs', () => ({ Breadcrumbs: jest.fn() }))

jest.mock('../_components/historico-frequencia', () => ({
  HistoricoFrequenciaCard: jest.fn(),
}))

import { cookies } from 'next/headers'

import MinhaFrequenciaPage from '../page'

function hasHref(node: unknown, href: string): boolean {
  if (!node || typeof node !== 'object') return false
  if (Array.isArray(node)) return node.some(child => hasHref(child, href))
  const el = node as { props?: Record<string, unknown> }
  if (el.props?.href === href) return true
  if (el.props?.children !== undefined) return hasHref(el.props.children, href)
  return false
}

const mockCookieStore = { get: jest.fn() }

const ME_SUPERUSER = {
  id: 'super-uuid',
  username: 'superadmin',
  email: 'super@test.com',
  nome: null,
  superuser: true,
  ativo: true,
  deveAlterarSenha: false,
  authorities: [],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_MEMBRO = {
  ...ME_SUPERUSER,
  id: 'membro-uuid',
  username: 'joao',
  superuser: false,
  authorities: [],
}

const ME_MEMBRO_COM_RELATORIO = {
  ...ME_MEMBRO,
  authorities: ['FREQUENCIA:LER_TODOS'],
}

const HISTORICO_MOCK = {
  membro_id: 'membro-uuid',
  membro_nome: 'João',
  total_registros: 3,
  total_presencas: 2,
  percentual: 0.667,
  historico: [],
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

describe('MinhaFrequenciaPage', () => {
  it('renderiza mensagem informativa quando caller é superuser (sem chamar /me de frequência)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SUPERUSER),
    } as never)

    const result = await MinhaFrequenciaPage()

    // Apenas 1 fetch (/v1/me) — não chama /v1/frequencia/me
    expect(jest.mocked(global.fetch).mock.calls).toHaveLength(1)
    expect(result).toBeTruthy()
  })

  it('chama /v1/frequencia/me quando caller é membro (não superuser)', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_MEMBRO),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(HISTORICO_MOCK),
      } as never)

    await MinhaFrequenciaPage()

    expect(jest.mocked(global.fetch).mock.calls).toHaveLength(2)
    const frequenciaUrl = jest.mocked(global.fetch).mock.calls[1][0] as string
    expect(frequenciaUrl).toContain('/v1/frequencia/me')
  })

  it('exibe link para relatório de membros quando caller é superuser', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SUPERUSER),
    } as never)

    const result = await MinhaFrequenciaPage()

    // Superuser sempre tem todas as permissões — link deve aparecer
    expect(hasHref(result, '/frequencia/membros')).toBe(true)
  })

  it('exibe link para relatório de membros quando membro tem FREQUENCIA:LER_TODOS', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_MEMBRO_COM_RELATORIO),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(HISTORICO_MOCK),
      } as never)

    const result = await MinhaFrequenciaPage()

    expect(hasHref(result, '/frequencia/membros')).toBe(true)
  })

  it('não exibe link para relatório quando membro não tem FREQUENCIA:LER_TODOS', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_MEMBRO),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(HISTORICO_MOCK),
      } as never)

    const result = await MinhaFrequenciaPage()

    expect(hasHref(result, '/frequencia/membros')).toBe(false)
  })
})
