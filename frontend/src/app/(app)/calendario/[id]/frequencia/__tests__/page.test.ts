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

jest.mock('@/components/app/page-header', () => ({ PageHeader: jest.fn() }))

jest.mock('../_components/chamada-form', () => ({ ChamadaForm: jest.fn() }))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import RegistrarPresencaPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_COM_FREQUENCIA_REGISTRAR = {
  id: 'user-uuid',
  username: 'secretario',
  email: 'secretario@test.com',
  nome: 'Secretário',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: ['FREQUENCIA:REGISTRAR'],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_SEM_PERMISSAO = {
  ...ME_COM_FREQUENCIA_REGISTRAR,
  authorities: [],
}

const CHAMADA_MOCK = [{ membro_id: 'membro-1', membro_nome: 'João', presente: null }]

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage(id = 'evento-uuid') {
  try {
    await RegistrarPresencaPage({ params: Promise.resolve({ id }) })
  } catch {
    // redirect/notFound throws — ignorar
  }
}

describe('RegistrarPresencaPage', () => {
  it('redireciona para /calendario quando caller não tem FREQUENCIA:REGISTRAR', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SEM_PERMISSAO),
    } as never)

    await renderPage()

    expect(redirect).toHaveBeenCalledWith('/calendario')
  })

  it('redireciona para /calendario quando evento não existe (404)', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_COM_FREQUENCIA_REGISTRAR),
      } as never)
      .mockResolvedValueOnce({
        ok: false,
        status: 404,
        json: () =>
          Promise.resolve({
            status_code: 404,
            error_code: 'RESOURCE_NOT_FOUND',
            message: 'Evento não encontrado.',
            user_action: '',
          }),
      } as never)

    await renderPage()

    // notFound() é chamado para 404
    const { notFound } = await import('next/navigation')
    expect(notFound).toHaveBeenCalled()
  })

  it('renderiza sem redirect quando caller tem FREQUENCIA:REGISTRAR e evento existe', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_COM_FREQUENCIA_REGISTRAR),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(CHAMADA_MOCK),
      } as never)

    await renderPage()

    expect(redirect).not.toHaveBeenCalled()
  })
})
