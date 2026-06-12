/**
 * Utilitários de calendário — funções puras, sem efeitos colaterais.
 * Usadas pela grade mensal e testadas unitariamente.
 */

// Importado de @/utils/formatters (fonte única compartilhada) e re-exportado
// para manter retrocompatibilidade com imports existentes (testes, componentes).
import { formatarDataLocal } from '@/utils/formatters'

export { formatarDataLocal }

/** Retorna "YYYY-MM-DD" do primeiro dia do mês */
export function primeiroDiaDoMes(ano: number, mes: number): string {
  return formatarDataLocal(new Date(ano, mes, 1))
}

/** Retorna "YYYY-MM-DD" do último dia do mês */
export function ultimoDiaDoMes(ano: number, mes: number): string {
  return formatarDataLocal(new Date(ano, mes + 1, 0))
}

/** Número de dias no mês (ex.: fev/2024 = 29) */
export function diasNoMes(ano: number, mes: number): number {
  return new Date(ano, mes + 1, 0).getDate()
}

/**
 * Offset do primeiro dia da semana (0=dom, 1=seg, …, 6=sáb).
 * Usado para preencher células vazias antes do dia 1 na grade.
 */
export function offsetPrimeiroDia(ano: number, mes: number): number {
  return new Date(ano, mes, 1).getDay()
}

/**
 * Chave de dia local extraída de um timestamp ISO ("data_inicio") do evento.
 * Interpreta o ISO como instante UTC e converte para data local do browser.
 * Ex.: "2026-06-15T10:00:00Z" → "2026-06-15" (em UTC-3 = "2026-06-15 07:00")
 *
 * Limitação conhecida: eventos agendados entre meia-noite UTC e meia-noite local
 * (ex.: 00:00–02:59 UTC em UTC-3) aparecem no dia anterior na grade, mas são
 * retornados pelo backend no mês correto (filtro por DATA_INICIO ≥ meia-noite UTC).
 * Para o calendário do capítulo isso é aceitável: eventos raramente ocorrem nesse intervalo.
 */
export function chaveDiaLocal(isoInstant: string): string {
  return formatarDataLocal(new Date(isoInstant))
}

/**
 * Agrupa eventos por dia local ("YYYY-MM-DD" no fuso do cliente).
 * Retorna um Map<chaveDia, EventoItem[]>.
 */
export function agruparPorDia<T extends { data_inicio: string }>(eventos: T[]): Map<string, T[]> {
  const map = new Map<string, T[]>()
  for (const evento of eventos) {
    const chave = chaveDiaLocal(evento.data_inicio)
    const lista = map.get(chave) ?? []
    lista.push(evento)
    map.set(chave, lista)
  }
  return map
}

/** Retorna o nome do mês em pt-BR (ex.: "junho") */
export function nomeMes(ano: number, mes: number): string {
  return new Date(ano, mes, 1).toLocaleDateString('pt-BR', { month: 'long' })
}

/** Rótulos dos dias da semana (dom–sáb) em pt-BR, iniciais maiúsculas */
export const CABECALHO_SEMANA = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb']

// ─── Helpers para eventos multi-dia ──────────────────────────────────────────

export type EventoMultiDia<T extends { data_inicio: string; data_fim: string | null }> = T & {
  data_fim: string
}

/** Retorna true se o evento abrange mais de um dia de calendário (ignora hora). */
export function ehMultiDia<T extends { data_inicio: string; data_fim: string | null }>(
  evento: T
): evento is EventoMultiDia<T> {
  if (!evento.data_fim) return false
  return chaveDiaLocal(evento.data_fim) !== chaveDiaLocal(evento.data_inicio)
}

/** YYYY-MM-DD do dia de término local de um evento multi-dia. */
export function chaveDiaFim(dataFim: string): string {
  return chaveDiaLocal(dataFim)
}

export type BarraSemana = {
  /** Índice de coluna de início dentro da semana (0 = Dom, 6 = Sáb) */
  colInicio: number
  /** Índice de coluna de término dentro da semana (0-6) */
  colFim: number
  /** O evento começa nesta semana (não vem de semana anterior) */
  comecaNaSemana: boolean
  /** O evento termina nesta semana (não continua na próxima) */
  terminaNaSemana: boolean
  /** Número da lane (linha) dentro da semana para evitar sobreposição */
  lane: number
}

/**
 * Calcula o layout das barras multi-dia para uma semana.
 *
 * @param diasDaSemana Array de 7 datas locais "YYYY-MM-DD" representando a semana
 * @param eventosMultiDia Eventos multi-dia a renderizar (quaisquer que sobreponham a semana)
 * @returns Map de evento.id → BarraSemana (apenas eventos que aparecem nesta semana)
 */
export function calcularBarrasSemana<
  T extends { id: string; data_inicio: string; data_fim: string | null },
>(diasDaSemana: string[], eventosMultiDia: EventoMultiDia<T>[]): Map<string, BarraSemana> {
  const inicioDaSemana = diasDaSemana[0]
  const fimDaSemana = diasDaSemana[diasDaSemana.length - 1]

  const resultado = new Map<string, BarraSemana>()
  // lanesMap[i] = última colFim ocupada na lane i (para cálculo de sobreposição)
  const lanesMap = new Map<number, number>()

  for (const evento of eventosMultiDia) {
    const inicioEvento = chaveDiaLocal(evento.data_inicio)
    const fimEvento = chaveDiaFim(evento.data_fim)

    // Verifica se o evento sobrepõe esta semana
    if (inicioEvento > fimDaSemana || fimEvento < inicioDaSemana) continue

    const comecaNaSemana = inicioEvento >= inicioDaSemana
    const terminaNaSemana = fimEvento <= fimDaSemana

    const colInicio = comecaNaSemana ? diasDaSemana.indexOf(inicioEvento) : 0
    const colFimReal = terminaNaSemana ? diasDaSemana.indexOf(fimEvento) : 6
    const colFim = colFimReal === -1 ? 6 : colFimReal

    // Escolhe a primeira lane disponível que não colida
    let lane = 0
    while (lanesMap.has(lane) && (lanesMap.get(lane) ?? -1) >= colInicio) {
      lane++
    }
    lanesMap.set(lane, colFim)

    resultado.set(evento.id, { colInicio, colFim, comecaNaSemana, terminaNaSemana, lane })
  }

  return resultado
}

// ─── Helpers para visão por dia ──────────────────────────────────────────────

/**
 * Soma `n` dias a uma chave "YYYY-MM-DD" e retorna a nova chave.
 * Funciona corretamente em viradas de mês/ano (delega ao construtor do Date).
 */
export function adicionarDias(chave: string, n: number): string {
  const [a, m, d] = chave.split('-').map(Number)
  return formatarDataLocal(new Date(a, m - 1, d + n))
}

/**
 * Extrai ano e mês (0-11) de uma chave "YYYY-MM-DD".
 */
export function mesDaChave(chave: string): { ano: number; mes: number } {
  const [a, m] = chave.split('-').map(Number)
  return { ano: a, mes: m - 1 }
}

/**
 * Rótulo longo de um dia em pt-BR: ex. "sexta-feira, 12 de junho".
 */
export function rotuloDiaCompleto(chave: string): string {
  const [a, m, d] = chave.split('-').map(Number)
  return new Date(a, m - 1, d).toLocaleDateString('pt-BR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  })
}

/**
 * Filtra eventos cujo intervalo calendário [chaveDiaLocal(data_inicio) ..
 * chaveDiaFim(data_fim ?? data_inicio)] contém a chave `dia`.
 * Cobre tanto eventos de dia único quanto multi-dia.
 */
export function eventosNoDia<T extends { data_inicio: string; data_fim: string | null }>(
  eventos: T[],
  dia: string
): T[] {
  return eventos.filter(evento => {
    const inicio = chaveDiaLocal(evento.data_inicio)
    const fim = evento.data_fim ? chaveDiaFim(evento.data_fim) : inicio
    return inicio <= dia && dia <= fim
  })
}

// ─────────────────────────────────────────────────────────────────────────────

/** Avança um mês (retorna novo {ano, mes}) */
export function proximoMes(ano: number, mes: number): { ano: number; mes: number } {
  if (mes === 11) return { ano: ano + 1, mes: 0 }
  return { ano, mes: mes + 1 }
}

/** Recua um mês (retorna novo {ano, mes}) */
export function mesAnterior(ano: number, mes: number): { ano: number; mes: number } {
  if (mes === 0) return { ano: ano - 1, mes: 11 }
  return { ano, mes: mes - 1 }
}
