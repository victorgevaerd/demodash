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

jest.mock('@mui/icons-material/ArrowBackOutlined', () => ({ default: jest.fn() }))

jest.mock('@/components/app/breadcrumbs', () => ({ Breadcrumbs: jest.fn() }))

jest.mock('../../_components/evento-form', () => ({
  EventoForm: jest.fn(),
}))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import NovoEventoPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_COM_CRIAR = {
  id: 'criador-uuid',
  username: 'criador',
  email: 'criador@test.com',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: ['CALENDARIO:LER', 'CALENDARIO:CRIAR'],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_SEM_CRIAR = {
  ...ME_COM_CRIAR,
  id: 'leitor-uuid',
  authorities: ['CALENDARIO:LER'],
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage() {
  try {
    await NovoEventoPage()
  } catch {
    // redirect() throws em Next.js — ignorar; verificar mock abaixo
  }
}

describe('NovoEventoPage', () => {
  it('redireciona para /calendario quando caller não tem CALENDARIO:CRIAR', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SEM_CRIAR),
    } as never)

    await renderPage()

    expect(redirect).toHaveBeenCalledWith('/calendario')
  })

  it('renderiza sem redirect quando caller tem CALENDARIO:CRIAR', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_COM_CRIAR),
    } as never)

    await renderPage()

    expect(redirect).not.toHaveBeenCalled()
  })

  it('redireciona para limpeza de sessão quando /v1/me retorna 401', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: false,
      status: 401,
      json: () => Promise.resolve({}),
    } as never)

    await renderPage()

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })
})
