jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/navigation', () => ({
  redirect: jest.fn().mockImplementation((url: string) => {
    throw Object.assign(new Error('NEXT_REDIRECT'), { digest: `NEXT_REDIRECT;${url}` })
  }),
  notFound: jest.fn().mockImplementation(() => {
    throw Object.assign(new Error('NEXT_NOT_FOUND'), { digest: 'NEXT_NOT_FOUND' })
  }),
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

jest.mock('@mui/icons-material/ArrowBackOutlined', () => ({ default: jest.fn() }))

jest.mock('@/components/app/breadcrumbs', () => ({ Breadcrumbs: jest.fn() }))

jest.mock('../../../_components/evento-form', () => ({
  EventoForm: jest.fn(),
}))

import { cookies } from 'next/headers'
import { notFound, redirect } from 'next/navigation'

import EditarEventoPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_EDITOR = {
  id: 'editor-uuid',
  username: 'editor',
  email: 'editor@test.com',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: ['CALENDARIO:LER', 'CALENDARIO:EDITAR'],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_SEM_EDITAR = {
  ...ME_EDITOR,
  authorities: ['CALENDARIO:LER'],
}

const EVENTO = {
  id: 'evento-uuid',
  titulo: 'Sessão Ordinária',
  descricao: null,
  tipo: 'SESSAO',
  data_inicio: '2026-06-20T19:00:00Z',
  data_fim: null,
  dia_inteiro: false,
  local: null,
  gestao_id: null,
  criado_por_id: 'criador-uuid',
  created_at: '2026-06-01T00:00:00Z',
  updated_at: '2026-06-01T00:00:00Z',
}

function makeParams(id: string) {
  return Promise.resolve({ id })
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage(id: string) {
  try {
    await EditarEventoPage({ params: makeParams(id) })
  } catch {
    // redirect() e notFound() jogam em Next.js — ignorar; verificar mock
  }
}

describe('EditarEventoPage', () => {
  it('redireciona para /calendario quando caller não tem CALENDARIO:EDITAR', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SEM_EDITAR),
    } as never)

    await renderPage('evento-uuid')

    expect(redirect).toHaveBeenCalledWith('/calendario')
  })

  it('chama notFound quando evento não existe', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_EDITOR),
      } as never)
      .mockResolvedValueOnce({
        ok: false,
        status: 404,
        json: () =>
          Promise.resolve({
            error_code: 'RECURSO_NAO_ENCONTRADO',
            message: 'Evento não encontrado.',
            status_code: 404,
          }),
      } as never)

    await renderPage('nao-existe')

    expect(notFound).toHaveBeenCalled()
  })

  it('renderiza sem redirect quando caller tem CALENDARIO:EDITAR e evento existe', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_EDITOR),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(EVENTO),
      } as never)

    await renderPage('evento-uuid')

    expect(redirect).not.toHaveBeenCalled()
    expect(notFound).not.toHaveBeenCalled()
  })

  it('redireciona para limpeza de sessão quando /v1/me retorna 401', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 401,
      json: () => Promise.resolve({}),
    } as never)

    await renderPage('evento-uuid')

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })
})
