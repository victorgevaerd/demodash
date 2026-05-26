import { buildRedirectUrl, readRedirectParam, safeRedirectPath } from '../redirect'

describe('safeRedirectPath', () => {
  it('retorna o path quando começa com "/" e não com "//"', () => {
    expect(safeRedirectPath('/dashboard')).toBe('/dashboard')
    expect(safeRedirectPath('/')).toBe('/')
    expect(safeRedirectPath('/alterar-senha?para=%2F')).toBe('/alterar-senha?para=%2F')
  })

  it('retorna fallback para path protocol-relative (open redirect via "//evil.com")', () => {
    expect(safeRedirectPath('//evil.com')).toBe('/')
    expect(safeRedirectPath('//evil.com/phish')).toBe('/')
  })

  it('retorna fallback para URL absoluta', () => {
    expect(safeRedirectPath('http://evil.com')).toBe('/')
    expect(safeRedirectPath('https://evil.com')).toBe('/')
  })

  it('retorna fallback para path relativo (sem "/")', () => {
    expect(safeRedirectPath('dashboard')).toBe('/')
  })

  it('retorna fallback para null, undefined e string vazia', () => {
    expect(safeRedirectPath(null)).toBe('/')
    expect(safeRedirectPath(undefined)).toBe('/')
    expect(safeRedirectPath('')).toBe('/')
  })

  it('respeita o fallback customizado', () => {
    expect(safeRedirectPath(null, '/login')).toBe('/login')
    expect(safeRedirectPath('//evil.com', '/login')).toBe('/login')
  })
})

describe('buildRedirectUrl', () => {
  it('constrói a URL com o param "para" e o destino encodado', () => {
    expect(buildRedirectUrl('/login', '/calendario')).toBe('/login?para=%2Fcalendario')
  })

  it('sanitiza dest protocol-relative para fallback "/"', () => {
    expect(buildRedirectUrl('/login', '//evil.com')).toBe('/login?para=%2F')
  })

  it('sanitiza dest absoluta para fallback "/"', () => {
    expect(buildRedirectUrl('/login', 'http://evil.com')).toBe('/login?para=%2F')
  })

  it('usa "/" como dest quando dest é null ou undefined', () => {
    expect(buildRedirectUrl('/login', null)).toBe('/login?para=%2F')
    expect(buildRedirectUrl('/login')).toBe('/login?para=%2F')
  })

  it('encoda caracteres especiais no destino', () => {
    expect(buildRedirectUrl('/alterar-senha', '/path with space')).toBe(
      '/alterar-senha?para=%2Fpath%20with%20space'
    )
  })
})

describe('readRedirectParam', () => {
  it('extrai e valida o param "para" de um URLSearchParams', () => {
    const sp = new URLSearchParams('para=%2Fcalendario')
    expect(readRedirectParam(sp)).toBe('/calendario')
  })

  it('extrai de um objeto { get } (shape do Next.js searchParams)', () => {
    const sp = { get: (k: string) => (k === 'para' ? '/dashboard' : null) }
    expect(readRedirectParam(sp)).toBe('/dashboard')
  })

  it('rejeita dest protocol-relative e retorna fallback', () => {
    const sp = new URLSearchParams('para=%2F%2Fevil.com')
    expect(readRedirectParam(sp)).toBe('/')
  })

  it('retorna fallback customizado quando param ausente', () => {
    const sp = new URLSearchParams()
    expect(readRedirectParam(sp, '/login')).toBe('/login')
  })
})
