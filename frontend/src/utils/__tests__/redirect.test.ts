import { safeRedirectPath } from '../redirect'

describe('safeRedirectPath', () => {
  it('retorna o path quando começa com "/" e não com "//"', () => {
    expect(safeRedirectPath('/dashboard')).toBe('/dashboard')
    expect(safeRedirectPath('/')).toBe('/')
    expect(safeRedirectPath('/alterar-senha?from=%2F')).toBe('/alterar-senha?from=%2F')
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
