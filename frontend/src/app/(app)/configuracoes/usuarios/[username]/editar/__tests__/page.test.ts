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

jest.mock('../_components/editar-usuario-form', () => ({
  EditarUsuarioForm: jest.fn(),
}))

import { cookies } from 'next/headers'
import { notFound, redirect } from 'next/navigation'

import EditarUsuarioPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_EDITOR = {
  id: 'editor-uuid',
  username: 'editor',
  email: 'editor@test.com',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: ['USUARIO:LISTAR', 'USUARIO:EDITAR'],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_SEM_PERMISSAO = {
  ...ME_EDITOR,
  id: 'other-uuid',
  authorities: ['USUARIO:LISTAR'],
}

const USUARIO_ALVO = {
  id: 'target-uuid',
  username: 'alvo',
  email: 'alvo@test.com',
  nome: 'Alvo da Silva',
  ativo: true,
  superuser: false,
  status_membro: null,
  created_at: '2024-01-01T00:00:00Z',
  updated_at: '2024-01-01T00:00:00Z',
  id_de_molay: 'DM0001',
  data_nascimento: '2000-06-15',
  data_iniciacao: '2018-03-10',
  data_elevacao: null,
}

function makeParams(username: string) {
  return Promise.resolve({ username })
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage(username: string) {
  try {
    await EditarUsuarioPage({ params: makeParams(username) })
  } catch {
    // redirect() and notFound() throw in Next.js — swallow here; assert mock calls below
  }
}

describe('EditarUsuarioPage', () => {
  it('redireciona para limpeza de sessão quando /v1/me retorna 401 (sessão inválida)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 401,
      json: () => Promise.resolve({}),
    } as never)

    await renderPage('alvo')

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('redireciona para detalhe quando caller não tem USUARIO:EDITAR e não é self', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_SEM_PERMISSAO),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(USUARIO_ALVO),
      } as never)

    await renderPage('alvo')

    expect(redirect).toHaveBeenCalledWith('/usuarios/alvo')
  })

  it('renderiza sem redirect quando caller tem USUARIO:EDITAR', async () => {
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
        json: () => Promise.resolve(USUARIO_ALVO),
      } as never)

    await renderPage('alvo')

    expect(redirect).not.toHaveBeenCalled()
    expect(notFound).not.toHaveBeenCalled()
  })

  it('renderiza sem redirect quando caller é self (mesmo ID)', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...ME_SEM_PERMISSAO, id: USUARIO_ALVO.id }),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(USUARIO_ALVO),
      } as never)

    await renderPage('alvo')

    expect(redirect).not.toHaveBeenCalled()
    expect(notFound).not.toHaveBeenCalled()
  })

  it('chama notFound quando o usuário-alvo não existe', async () => {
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
            message: 'not found',
            status_code: 404,
          }),
      } as never)

    await renderPage('naoexiste')

    expect(notFound).toHaveBeenCalled()
  })
})
