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

jest.mock('../_components/mini-calendario', () => ({ MiniCalendario: jest.fn(() => null) }))
jest.mock('../_components/proximos-eventos-card', () => ({
  ProximosEventosCard: jest.fn(() => null),
}))
jest.mock('../_components/minha-frequencia-card', () => ({
  MinhaFrequenciaCard: jest.fn(() => null),
}))

import { cookies } from 'next/headers'

import { MinhaFrequenciaCard } from '../_components/minha-frequencia-card'
import { MiniCalendario } from '../_components/mini-calendario'
import { ProximosEventosCard } from '../_components/proximos-eventos-card'
import HomePage from '../page'

// Traverses the React element tree looking for an element whose type matches the given component.
// Returns its props if found, null otherwise.
function findProps(node: unknown, component: unknown): Record<string, unknown> | null {
  if (!node || typeof node !== 'object') return null
  if (Array.isArray(node)) {
    for (const child of node) {
      const found = findProps(child, component)
      if (found !== null) return found
    }
    return null
  }
  const el = node as { type?: unknown; props?: Record<string, unknown> }
  if (el.type === component) return el.props ?? {}
  if (el.props?.children !== undefined) return findProps(el.props.children, component)
  return null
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
  membroId: null,
  authorities: [],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_MEMBRO = {
  ...ME_SUPERUSER,
  id: 'membro-uuid',
  username: 'joao',
  superuser: false,
  membroId: 'membro-uuid',
}

const ME_MEMBRO_COM_CALENDARIO = {
  ...ME_MEMBRO,
  authorities: ['CALENDARIO:LER'],
}

const PAGE_EVENTOS_MOCK = {
  content: [],
  total_elements: 0,
  total_pages: 0,
  number: 0,
  size: 50,
}

const HISTORICO_MOCK = {
  membro_id: 'membro-uuid',
  membro_nome: 'João',
  total_registros: 4,
  total_presencas: 3,
  percentual: 0.75,
  historico: [],
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

describe('HomePage', () => {
  it('não chama /v1/frequencia/me quando caller é superuser', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_SUPERUSER),
      } as never)
      // superuser tem todas as permissões → também chama calendario
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(PAGE_EVENTOS_MOCK),
      } as never)

    await HomePage()

    const urls = jest.mocked(global.fetch).mock.calls.map(c => c[0] as string)
    expect(urls.some(u => u.includes('/v1/frequencia/me'))).toBe(false)
    expect(urls.some(u => u.includes('/v1/calendario/eventos'))).toBe(true)
  })

  it('chama /v1/frequencia/me quando caller é membro', async () => {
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

    await HomePage()

    const urls = jest.mocked(global.fetch).mock.calls.map(c => c[0] as string)
    expect(urls.some(u => u.includes('/v1/frequencia/me'))).toBe(true)
  })

  it('não chama /v1/calendario/eventos quando membro não tem CALENDARIO:LER', async () => {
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

    await HomePage()

    const urls = jest.mocked(global.fetch).mock.calls.map(c => c[0] as string)
    expect(urls.some(u => u.includes('/v1/calendario/eventos'))).toBe(false)
  })

  it('chama /v1/calendario/eventos quando membro tem CALENDARIO:LER', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_MEMBRO_COM_CALENDARIO),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(PAGE_EVENTOS_MOCK),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(HISTORICO_MOCK),
      } as never)

    await HomePage()

    const urls = jest.mocked(global.fetch).mock.calls.map(c => c[0] as string)
    expect(urls.some(u => u.includes('/v1/calendario/eventos'))).toBe(true)
  })

  it('passa isSuperuser=true para MinhaFrequenciaCard quando caller é superuser', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_SUPERUSER),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(PAGE_EVENTOS_MOCK),
      } as never)

    const result = await HomePage()

    const props = findProps(result, MinhaFrequenciaCard)
    expect(props).not.toBeNull()
    expect(props?.isSuperuser).toBe(true)
    expect(props?.frequencia).toBeNull()
  })

  it('passa isSuperuser=false e frequencia para MinhaFrequenciaCard quando caller é membro', async () => {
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

    const result = await HomePage()

    const props = findProps(result, MinhaFrequenciaCard)
    expect(props).not.toBeNull()
    expect(props?.isSuperuser).toBe(false)
    expect(props?.frequencia).toEqual(HISTORICO_MOCK)
  })

  it('não inclui MiniCalendario nem ProximosEventosCard sem permissão de calendário', async () => {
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

    const result = await HomePage()

    expect(findProps(result, MiniCalendario)).toBeNull()
    expect(findProps(result, ProximosEventosCard)).toBeNull()
  })

  it('inclui MiniCalendario e ProximosEventosCard quando tem CALENDARIO:LER', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_MEMBRO_COM_CALENDARIO),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(PAGE_EVENTOS_MOCK),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(HISTORICO_MOCK),
      } as never)

    const result = await HomePage()

    expect(findProps(result, MiniCalendario)).not.toBeNull()
    expect(findProps(result, ProximosEventosCard)).not.toBeNull()
  })
})
