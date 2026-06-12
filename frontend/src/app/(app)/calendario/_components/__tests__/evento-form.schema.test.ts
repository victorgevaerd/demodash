import { eventoSchema } from '../evento-form.schema'

const BASE = {
  titulo: 'Sessão Ordinária',
  descricao: null,
  tipo: 'SESSAO' as const,
  dataInicio: '2026-06-20T19:00',
  dataFim: null,
  diaInteiro: false,
  local: null,
  participantesIds: [] as string[],
}

describe('eventoSchema', () => {
  describe('titulo', () => {
    it('reprova quando titulo está vazio', () => {
      const result = eventoSchema.safeParse({ ...BASE, titulo: '' })
      expect(result.success).toBe(false)
      const paths = result.success ? [] : result.error.issues.map(i => i.path[0])
      expect(paths).toContain('titulo')
    })

    it('reprova quando titulo excede 150 caracteres', () => {
      const result = eventoSchema.safeParse({ ...BASE, titulo: 'a'.repeat(151) })
      expect(result.success).toBe(false)
    })

    it('aprova titulo com tamanho válido', () => {
      const result = eventoSchema.safeParse({ ...BASE, titulo: 'Sessão Ordinária de Junho' })
      expect(result.success).toBe(true)
    })
  })

  describe('tipo', () => {
    it('aprova todos os tipos válidos', () => {
      for (const tipo of ['SESSAO', 'REUNIAO', 'SOCIAL', 'EXTERNO', 'OUTRO']) {
        const result = eventoSchema.safeParse({ ...BASE, tipo })
        expect(result.success).toBe(true)
      }
    })

    it('reprova tipo inválido', () => {
      const result = eventoSchema.safeParse({ ...BASE, tipo: 'INVALIDO' })
      expect(result.success).toBe(false)
    })
  })

  describe('dataInicio', () => {
    it('reprova quando dataInicio está vazia', () => {
      const result = eventoSchema.safeParse({ ...BASE, dataInicio: '' })
      expect(result.success).toBe(false)
    })
  })

  describe('dataFim vs dataInicio', () => {
    it('reprova quando dataFim é anterior à dataInicio', () => {
      const result = eventoSchema.safeParse({
        ...BASE,
        dataInicio: '2026-06-20T19:00',
        dataFim: '2026-06-20T18:00',
        diaInteiro: false,
      })
      expect(result.success).toBe(false)
      const paths = result.success ? [] : result.error.issues.map(i => i.path[0])
      expect(paths).toContain('dataFim')
    })

    it('aprova quando dataFim é igual à dataInicio', () => {
      const result = eventoSchema.safeParse({
        ...BASE,
        dataInicio: '2026-06-20T19:00',
        dataFim: '2026-06-20T19:00',
        diaInteiro: false,
      })
      expect(result.success).toBe(true)
    })

    it('aprova quando dataFim é posterior à dataInicio', () => {
      const result = eventoSchema.safeParse({
        ...BASE,
        dataInicio: '2026-06-20T19:00',
        dataFim: '2026-06-20T22:00',
        diaInteiro: false,
      })
      expect(result.success).toBe(true)
    })

    it('aprova quando dataFim é null (sem horário de término)', () => {
      const result = eventoSchema.safeParse({ ...BASE, dataFim: null })
      expect(result.success).toBe(true)
    })

    it('aprova quando diaInteiro=true mesmo com dataFim anterior', () => {
      const result = eventoSchema.safeParse({
        ...BASE,
        dataInicio: '2026-06-20T19:00',
        dataFim: '2026-06-20T18:00',
        diaInteiro: true,
      })
      expect(result.success).toBe(true)
    })
  })

  describe('descricao', () => {
    it('reprova descricao com mais de 500 caracteres', () => {
      const result = eventoSchema.safeParse({ ...BASE, descricao: 'x'.repeat(501) })
      expect(result.success).toBe(false)
    })

    it('aprova descricao null', () => {
      const result = eventoSchema.safeParse({ ...BASE, descricao: null })
      expect(result.success).toBe(true)
    })
  })

  describe('local', () => {
    it('reprova local com mais de 255 caracteres', () => {
      const result = eventoSchema.safeParse({ ...BASE, local: 'a'.repeat(256) })
      expect(result.success).toBe(false)
    })

    it('aprova local null', () => {
      const result = eventoSchema.safeParse({ ...BASE, local: null })
      expect(result.success).toBe(true)
    })
  })
})
