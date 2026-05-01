jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/navigation', () => ({
  redirect: jest.fn(),
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

jest.mock('next/image', () => ({ default: jest.fn() }))

jest.mock('@mui/icons-material/LockResetOutlined', () => ({ default: jest.fn() }))

jest.mock('@/app/login/_components/stars-background', () => ({
  StarsBackground: jest.fn(),
}))

jest.mock('../_components/alterar-senha-form', () => ({
  AlterarSenhaForm: jest.fn(),
}))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import AlterarSenhaPage from '../page'

const mockCookieStore = {
  get: jest.fn(),
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token-abc' })
})

function makeSearchParams(from?: string) {
  return Promise.resolve({ from })
}

describe('AlterarSenhaPage', () => {
  it('redireciona para limpeza de sessão quando não há cookie de sessão', async () => {
    mockCookieStore.get.mockReturnValue(undefined)

    await AlterarSenhaPage({ searchParams: makeSearchParams() })

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('redireciona para limpeza de sessão quando /v1/me retorna 401 (sessão inválida)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: false,
      status: 401,
    } as never)

    await AlterarSenhaPage({ searchParams: makeSearchParams() })

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/login')
  })

  it('redireciona para limpeza e home quando /v1/me indica deveAlterarSenha=false', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      json: () => Promise.resolve({ deve_alterar_senha: false }),
    } as never)

    await AlterarSenhaPage({ searchParams: makeSearchParams() })

    expect(redirect).toHaveBeenCalledWith('/api/sessao/limpar?para=/')
  })

  it('não redireciona quando /v1/me indica deveAlterarSenha=true (renderiza o formulário)', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      json: () => Promise.resolve({ deve_alterar_senha: true }),
    } as never)

    await AlterarSenhaPage({ searchParams: makeSearchParams() })

    expect(redirect).not.toHaveBeenCalled()
  })

  it('não redireciona quando fetch lança erro de rede (permite o formulário mostrar o erro)', async () => {
    jest.spyOn(global, 'fetch').mockRejectedValue(new TypeError('Failed to fetch'))

    await AlterarSenhaPage({ searchParams: makeSearchParams() })

    expect(redirect).not.toHaveBeenCalled()
  })

  it('passa o cookie de sessão correto no header da requisição para /v1/me', async () => {
    const fetchSpy = jest.spyOn(global, 'fetch').mockResolvedValue({
      ok: true,
      status: 200,
      json: () => Promise.resolve({ deve_alterar_senha: true }),
    } as never)

    await AlterarSenhaPage({ searchParams: makeSearchParams() })

    expect(fetchSpy).toHaveBeenCalledWith(
      'http://localhost:8080/v1/me',
      expect.objectContaining({
        headers: { Cookie: 'SESSION=session-token-abc' },
        cache: 'no-store',
      })
    )
  })
})
