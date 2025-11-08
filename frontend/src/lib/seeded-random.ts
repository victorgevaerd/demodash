// Implementação simples de um gerador de números pseudoaleatórios com semente
export class SeededRandom {
  private seed: number

  constructor(seed: number) {
    this.seed = seed
  }

  // Retorna um número pseudoaleatório entre 0 e 1
  next(): number {
    const x = Math.sin(this.seed++) * 10000
    return x - Math.floor(x)
  }

  // Retorna um número pseudoaleatório entre min e max
  nextRange(min: number, max: number): number {
    return min + this.next() * (max - min)
  }
}
