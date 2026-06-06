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
jest.mock('@mui/icons-material/BlockOutlined', () => ({ default: jest.fn() }))
jest.mock('@mui/icons-material/InfoOutlined', () => ({ default: jest.fn() }))
jest.mock('@mui/icons-material/PersonOutlineOutlined', () => ({ default: jest.fn() }))

jest.mock('@/app/(app)/configuracoes/usuarios/_actions', () => {
  const actual = jest.requireActual<Record<string, unknown>>(
    '@/app/(app)/configuracoes/usuarios/_actions'
  )
  return {
    ...actual,
    listarRolesDoUsuario: jest.fn().mockResolvedValue({ success: true, data: [] }),
  }
})
jest.mock('@/app/(app)/configuracoes/perfis/_actions', () => {
  const actual = jest.requireActual<Record<string, unknown>>(
    '@/app/(app)/configuracoes/perfis/_actions'
  )
  return {
    ...actual,
    listarRoles: jest
      .fn()
      .mockResolvedValue({ success: true, data: { content: [], total_pages: 1 } }),
  }
})

jest.mock('@/app/(app)/configuracoes/usuarios/_components/situacao-badge', () => ({
  SituacaoBadge: jest.fn(),
}))
jest.mock('@/app/(app)/configuracoes/usuarios/_components/status-membro-badge', () => ({
  StatusMembroBadge: jest.fn(),
}))
jest.mock('@/app/(app)/configuracoes/usuarios/_components/usuario-roles-editor', () => ({
  UsuarioRolesEditor: jest.fn(),
}))
jest.mock('../_components/usuario-actions-menu', () => ({
  UsuarioActionsMenu: jest.fn(),
}))

import { cookies } from 'next/headers'
import { notFound, redirect } from 'next/navigation'

import { StatusMembroBadge } from '@/app/(app)/configuracoes/usuarios/_components/status-membro-badge'
import { UsuarioRolesEditor } from '@/app/(app)/configuracoes/usuarios/_components/usuario-roles-editor'

import UsuarioDetailPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_BASE = {
  id: 'me-uuid',
  username: 'me',
  email: 'me@test.com',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: ['USUARIO:LISTAR'],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const USUARIO_BASE = {
  id: 'target-uuid',
  username: 'alvo',
  email: 'alvo@test.com',
  nome: 'Alvo',
  ativo: true,
  superuser: false,
  status_membro: null,
  created_at: '2024-01-01T00:00:00Z',
  updated_at: '2024-01-01T00:00:00Z',
}

function makeParams(username: string) {
  return Promise.resolve({ username })
}

beforeEach(() => {
  jest.restoreAllMocks()
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage(username: string) {
  try {
    await UsuarioDetailPage({ params: makeParams(username) })
  } catch {
    // redirect() and notFound() throw in Next.js — swallow here; assert mock calls below
  }
}

describe('UsuarioDetailPage', () => {
  it('redireciona para limpeza de sessão quando /v1/me retorna 401 (sessão inválida)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 401,
      json: () => Promise.resolve({}),
    } as never)

    await renderPage('alvo')

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('redireciona para /configuracoes quando usuário não tem USUARIO:LISTAR e não é dono', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...ME_BASE, authorities: [] }),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(USUARIO_BASE),
      } as never)

    await renderPage('alvo')

    expect(redirect).toHaveBeenCalledWith('/configuracoes')
  })

  it('redireciona para /configuracoes quando backend retorna 403 (não é dono e sem LISTAR)', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...ME_BASE, authorities: [] }),
      } as never)
      .mockResolvedValueOnce({
        ok: false,
        status: 403,
        json: () =>
          Promise.resolve({
            error_code: 'ACCESS_DENIED',
            message: 'Acesso negado.',
            status_code: 403,
          }),
      } as never)

    await renderPage('alvo')

    expect(redirect).toHaveBeenCalledWith('/configuracoes')
  })

  it('renderiza sem redirect quando caller é self sem USUARIO:LISTAR', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...ME_BASE, id: 'target-uuid', authorities: [] }),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(USUARIO_BASE),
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
        json: () => Promise.resolve(ME_BASE),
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

    await renderPage('alvo')

    expect(notFound).toHaveBeenCalled()
  })

  it('renderiza sem redirect quando o caller tem USUARIO:LISTAR e o alvo existe', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_BASE),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(USUARIO_BASE),
      } as never)

    await renderPage('alvo')

    expect(redirect).not.toHaveBeenCalled()
    expect(notFound).not.toHaveBeenCalled()
  })

  it('não renderiza StatusMembroBadge quando status_membro é null', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve(ME_BASE),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...USUARIO_BASE, status_membro: null }),
      } as never)

    await renderPage('alvo')

    expect(StatusMembroBadge).not.toHaveBeenCalled()
  })

  it('não renderiza UsuarioRolesEditor quando caller não-superuser visualiza superusuário (mesmo com USUARIO:ATRIBUIR_ROLE)', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () =>
          Promise.resolve({
            ...ME_BASE,
            authorities: ['USUARIO:LISTAR', 'USUARIO:ATRIBUIR_ROLE'],
          }),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...USUARIO_BASE, superuser: true }),
      } as never)

    await renderPage('alvo')

    expect(redirect).not.toHaveBeenCalled()
    expect(UsuarioRolesEditor).not.toHaveBeenCalled()
  })

  it('não redireciona quando caller tem USUARIO:ATRIBUIR_ROLE e alvo não é superuser', async () => {
    jest
      .spyOn(global, 'fetch')
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () =>
          Promise.resolve({
            ...ME_BASE,
            authorities: ['USUARIO:LISTAR', 'USUARIO:ATRIBUIR_ROLE'],
          }),
      } as never)
      .mockResolvedValueOnce({
        ok: true,
        status: 200,
        json: () => Promise.resolve({ ...USUARIO_BASE, superuser: false }),
      } as never)

    await renderPage('alvo')

    expect(redirect).not.toHaveBeenCalled()
    expect(notFound).not.toHaveBeenCalled()
  })
})
