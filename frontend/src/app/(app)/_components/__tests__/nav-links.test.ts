import { isRouteActive } from '../nav-links'

describe('isRouteActive', () => {
  describe('href raiz "/"', () => {
    it('ativa somente na rota exata "/"', () => {
      expect(isRouteActive('/', '/')).toBe(true)
    })

    it('não ativa em sub-rotas', () => {
      expect(isRouteActive('/configuracoes', '/')).toBe(false)
      expect(isRouteActive('/configuracoes/perfis', '/')).toBe(false)
      expect(isRouteActive('/calendario', '/')).toBe(false)
    })
  })

  describe('hrefs de módulos', () => {
    it('ativa em match exato', () => {
      expect(isRouteActive('/configuracoes', '/configuracoes')).toBe(true)
      expect(isRouteActive('/calendario', '/calendario')).toBe(true)
    })

    it('ativa em sub-rotas diretas', () => {
      expect(isRouteActive('/configuracoes/perfis', '/configuracoes')).toBe(true)
      expect(isRouteActive('/configuracoes/usuarios', '/configuracoes')).toBe(true)
    })

    it('ativa em sub-rotas aninhadas', () => {
      expect(isRouteActive('/configuracoes/perfis/1/editar', '/configuracoes')).toBe(true)
    })

    it('não ativa para rota diferente', () => {
      expect(isRouteActive('/calendario', '/configuracoes')).toBe(false)
      expect(isRouteActive('/financeiro', '/configuracoes')).toBe(false)
    })

    it('não ativa quando o pathname apenas começa com o href como prefixo sem separador', () => {
      // Garante que '/configuracoes-extra' não acende '/configuracoes'
      expect(isRouteActive('/configuracoes-extra', '/configuracoes')).toBe(false)
    })
  })
})
