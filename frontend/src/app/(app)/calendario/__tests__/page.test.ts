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

jest.mock('@mui/icons-material/AddOutlined', () => ({ default: jest.fn() }))

jest.mock('@/components/app/breadcrumbs', () => ({ Breadcrumbs: jest.fn() }))

jest.mock('../_components/calendario-client', () => ({
  CalendarioClient: jest.fn(),
}))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import CalendarioPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_COM_CALENDARIO_LER = {
  id: 'membro-uuid',
  username: 'membro',
  email: 'membro@test.com',
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: ['CALENDARIO:LER'],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_SEM_CALENDARIO = {
  ...ME_COM_CALENDARIO_LER,
  id: 'outro-uuid',
  authorities: [],
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

async function renderPage() {
  try {
    await CalendarioPage()
  } catch {
    // redirect() throws em Next.js — ignorar; verificar mock abaixo
  }
}

describe('CalendarioPage', () => {
  it('redireciona para / quando caller não tem CALENDARIO:LER', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SEM_CALENDARIO),
    } as never)

    await renderPage()

    expect(redirect).toHaveBeenCalledWith('/')
  })

  it('renderiza sem redirect quando caller tem CALENDARIO:LER', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_COM_CALENDARIO_LER),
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
