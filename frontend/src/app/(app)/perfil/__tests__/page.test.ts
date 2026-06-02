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

jest.mock('@mui/icons-material/EditOutlined', () => ({ default: jest.fn() }))

jest.mock('@/app/(app)/perfil/editar/_components/perfil-form', () => ({
  PerfilForm: jest.fn(),
}))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import PerfilPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME = {
  id: 'me-uuid',
  username: 'joao.silva',
  email: 'joao@test.com',
  nome: 'João da Silva',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: [],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const USUARIO = {
  id: 'me-uuid',
  username: 'joao.silva',
  email: 'joao@test.com',
  nome: 'João da Silva',
  ativo: true,
  superuser: false,
  status_membro: 'ATIVO',
  created_at: '2024-01-01T00:00:00Z',
  updated_at: '2024-01-01T00:00:00Z',
  data_nascimento: '2000-06-15',
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage() {
  try {
    await PerfilPage()
  } catch {
    // redirect() throws in Next.js — swallow; assert mock calls below
  }
}

describe('PerfilPage', () => {
  it('redireciona para limpeza de sessão quando /v1/me retorna 401 (sessão inválida)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 401,
      json: () => Promise.resolve({}),
    } as never)

    await renderPage()

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('renderiza sem redirect quando sessão é válida e buscarUsuario retorna dados', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(USUARIO),
      } as never)

    await renderPage()

    expect(redirect).not.toHaveBeenCalled()
  })

  it('redireciona para /login quando buscarUsuario falha', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME),
      } as never)
      .mockResolvedValueOnce({
        ok: false,
        status: 500,
        json: () => Promise.resolve({ error_code: 'INTERNAL_ERROR', status_code: 500 }),
      } as never)

    await renderPage()

    expect(redirect).toHaveBeenCalledWith('/login')
  })
})
