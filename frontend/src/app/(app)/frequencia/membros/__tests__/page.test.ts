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

jest.mock('../../_components/historico-frequencia', () => ({
  HistoricoFrequenciaCard: jest.fn(),
}))

jest.mock('../_components/frequencia-membros-list', () => ({
  FrequenciaMembrosList: jest.fn(),
}))

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import FrequenciaMembrosPage from '../page'

const mockCookieStore = { get: jest.fn() }

const ME_SEM_PERMISSAO = {
  id: 'membro-uuid',
  username: 'joao',
  email: 'joao@test.com',
  nome: null,
  superuser: false,
  ativo: true,
  deveAlterarSenha: false,
  authorities: [],
  createdAt: '2024-01-01T00:00:00Z',
  updatedAt: '2024-01-01T00:00:00Z',
}

const ME_COM_PERMISSAO = {
  ...ME_SEM_PERMISSAO,
  authorities: ['FREQUENCIA:LER_TODOS'],
}

beforeEach(() => {
  jest.clearAllMocks()
  jest.restoreAllMocks()
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  mockCookieStore.get.mockReturnValue({ value: 'session-token' })
})

describe('FrequenciaMembrosPage', () => {
  it('redireciona para /frequencia quando membro não tem FREQUENCIA:LER_TODOS', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_SEM_PERMISSAO),
    } as never)

    await expect(FrequenciaMembrosPage()).rejects.toMatchObject({
      digest: 'NEXT_REDIRECT;/frequencia',
    })
    expect(redirect).toHaveBeenCalledWith('/frequencia')
  })

  it('renderiza página quando membro tem FREQUENCIA:LER_TODOS', async () => {
    jest.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      status: 200,
      json: () => Promise.resolve(ME_COM_PERMISSAO),
    } as never)

    const result = await FrequenciaMembrosPage()

    expect(redirect).not.toHaveBeenCalled()
    expect(result).toBeTruthy()
  })
})
