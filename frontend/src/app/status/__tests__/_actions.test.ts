jest.mock('env.mts', () => ({
  env: { SERVER_API_URL: 'http://localhost:8080' },
}))

jest.mock('next/headers', () => ({
  cookies: jest.fn(),
}))

import { cookies } from 'next/headers'

import { getSystemStatus } from '../_actions'

const mockCookieStore = {
  get: jest.fn(),
}

const fakeResponseBody = { status: 'OK', dependencies: {} }

let capturedInit: RequestInit | undefined

beforeEach(() => {
  jest.clearAllMocks()
  capturedInit = undefined
  jest.mocked(cookies).mockResolvedValue(mockCookieStore as never)
  global.fetch = jest.fn().mockImplementation((_url: string, init?: RequestInit) => {
    capturedInit = init
    return Promise.resolve({
      ok: true,
      status: 200,
      json: () => Promise.resolve(fakeResponseBody),
    })
  }) as typeof global.fetch
})

describe('getSystemStatus', () => {
  describe('com sessão ativa', () => {
    beforeEach(() => {
      mockCookieStore.get.mockReturnValue({ value: 'token-abc' })
    })

    it('encaminha o cookie SESSION ao backend', async () => {
      await getSystemStatus()

      const headers = capturedInit?.headers as Record<string, string> | undefined
      expect(headers?.Cookie).toBe('SESSION=token-abc')
    })

    it('retorna success: true com os dados da resposta', async () => {
      const result = await getSystemStatus()

      expect(result).toEqual({ success: true, data: fakeResponseBody })
    })
  })

  describe('anônimo (sem sessão)', () => {
    beforeEach(() => {
      mockCookieStore.get.mockReturnValue(undefined)
    })

    it('não envia header Cookie ao backend', async () => {
      await getSystemStatus()

      const headers = capturedInit?.headers as Record<string, string> | undefined
      expect(headers?.Cookie).toBeUndefined()
    })
  })
})
