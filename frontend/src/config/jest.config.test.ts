describe('jest Configuration', () => {
  it('should run a test successfully', () => {
    expect.hasAssertions()
    // Um teste simples para garantir que as asserções do Jest funcionam
    expect(true).toBe(true)
  })

  it('should handle basic math', () => {
    expect.hasAssertions()
    // Um teste para garantir que a lógica básica está sendo executada
    expect(1 + 1).toBe(2)
  })
})
