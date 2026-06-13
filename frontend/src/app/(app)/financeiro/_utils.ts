/**
 * Utilitários do módulo financeiro — funções puras, sem efeitos colaterais.
 * Usadas pelo dashboard e pela tabela de transações, e testadas unitariamente.
 */

import type { Granularidade, TotalPorCategoriaItem } from './_types'

/** Cores claras e distintas para o gráfico de despesas (evitar tons escuros sobre o surface). */
export const CHART_CORES = ['#3FA697', '#E0B050', '#6B8FBF', '#D17BA6', '#8FB85B']
export const COR_OUTRAS = '#9AA5B1'

/** Ângulo áureo (graus) usado para espaçar matizes geradas a partir de um hash sequencial. */
const ANGULO_AUREO = 137.508

/**
 * Deriva uma cor própria e estável a partir do `categoriaId` (hash simples sobre o UUID),
 * para uso na página de gráficos: cada categoria sempre na mesma cor (em despesas e
 * receitas), sem agrupamento em "Outras categorias" — diferente do resumo do dashboard,
 * que agrupa categorias menores para caber no card.
 *
 * Diferente de `CHART_CORES` (paleta fixa de 5 cores, usada quando há poucas categorias),
 * aqui o número de categorias é ilimitado: o matiz é distribuído pelo ângulo áureo a partir
 * do hash do id, o que evita agrupamentos de matizes próximos mesmo para muitas categorias.
 * Saturação e luminosidade são fixas, calibradas para contraste sobre o `surface` escuro.
 */
export function corPorCategoriaId(categoriaId: string): string {
  let hash = 0
  for (let i = 0; i < categoriaId.length; i++) {
    hash = (hash << 5) - hash + categoriaId.charCodeAt(i)
    hash |= 0
  }
  const matiz = (((Math.abs(hash) * ANGULO_AUREO) % 360) + 360) % 360
  return `hsl(${matiz.toFixed(1)}, 55%, 60%)`
}

/**
 * Cores das séries de receitas/despesas/saldo nos gráficos de coluna e linha da página de
 * gráficos. Centralizadas para que gráfico e legenda nunca divirjam.
 */
export const COR_RECEITAS = '#3FA697'
export const COR_DESPESAS = '#BF3F3F'
export const COR_SALDO = '#E0B050'

export type SegmentoDespesa = { id: string; label: string; total: number; cor: string }

/**
 * Converte os totais por categoria em segmentos para o gráfico de despesas.
 * Ignora categorias sem gasto, ordena por total desc. e limita a 5 fatias:
 * acima disso, as categorias menores são agrupadas em "Outras categorias".
 */
export function agruparDespesasParaGrafico(totais: TotalPorCategoriaItem[]): SegmentoDespesa[] {
  const positivos = totais.filter(t => t.total > 0).sort((a, b) => b.total - a.total)

  if (positivos.length <= 5) {
    return positivos.map((t, i) => ({
      id: t.categoria_id,
      label: t.categoria_nome,
      total: t.total,
      cor: CHART_CORES[i],
    }))
  }

  const principais = positivos.slice(0, 4).map((t, i) => ({
    id: t.categoria_id,
    label: t.categoria_nome,
    total: t.total,
    cor: CHART_CORES[i],
  }))
  const totalOutras = positivos.slice(4).reduce((acc, t) => acc + t.total, 0)
  return [
    ...principais,
    { id: 'OUTRAS', label: 'Outras categorias', total: totalOutras, cor: COR_OUTRAS },
  ]
}

/** Formata um valor numérico como moeda BRL (ex.: "R$ 1.234,56") */
export function formatarValor(valor: number): string {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor)
}

/** Formata "YYYY-MM-DD" como data pt-BR (ex.: "10/06/2026") */
export function formatarData(data: string): string {
  return new Date(`${data}T12:00:00`).toLocaleDateString('pt-BR')
}

/** Formata um timestamp ISO como data e hora pt-BR (ex.: "10/06/2026, 14:32") */
export function formatarDataHora(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
}

const REGEX_MES = /^\d{4}-(0[1-9]|1[0-2])$/

/** Mês atual no formato "YYYY-MM" (fuso local) */
export function mesAtual(): string {
  const hoje = new Date()
  const ano = String(hoje.getFullYear())
  const mes = String(hoje.getMonth() + 1).padStart(2, '0')
  return `${ano}-${mes}`
}

/** Valida "YYYY-MM"; retorna o mês atual se inválido ou ausente */
export function mesValidoOuAtual(mes: string | undefined): string {
  if (mes && REGEX_MES.test(mes)) return mes
  return mesAtual()
}

/** Converte "YYYY-MM" no intervalo {inicio, fim} ("YYYY-MM-DD") do mês */
export function intervaloDoMes(mes: string): { inicio: string; fim: string } {
  const [ano, mesNumero] = mes.split('-').map(Number)
  const inicio = `${mes}-01`
  const ultimoDia = new Date(ano, mesNumero, 0).getDate()
  const fim = `${mes}-${String(ultimoDia).padStart(2, '0')}`
  return { inicio, fim }
}

/**
 * Formata "YYYY-MM" como rótulo pt-BR.
 * Ano atual: nome do mês capitalizado ("Junho").
 * Outros anos: mês abreviado + ano ("jun. 2025").
 */
export function formatarMesLabel(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  const data = new Date(ano, mesNumero - 1, 1)
  if (ano === new Date().getFullYear()) {
    const nome = data.toLocaleDateString('pt-BR', { month: 'long' })
    return nome.charAt(0).toUpperCase() + nome.slice(1)
  }
  return `${data.toLocaleDateString('pt-BR', { month: 'short' })} ${String(ano)}`
}

/** Avança um mês a partir de "YYYY-MM" */
export function proximoMes(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  if (mesNumero === 12) return `${String(ano + 1)}-01`
  return `${String(ano)}-${String(mesNumero + 1).padStart(2, '0')}`
}

/** Recua um mês a partir de "YYYY-MM" */
export function mesAnterior(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  if (mesNumero === 1) return `${String(ano - 1)}-12`
  return `${String(ano)}-${String(mesNumero - 1).padStart(2, '0')}`
}

/** Formata "YYYY-MM" como rótulo curto pt-BR (ex.: "jun/26") para eixos de gráfico */
export function formatarMesCurto(mes: string): string {
  const [ano, mesNumero] = mes.split('-').map(Number)
  const data = new Date(ano, mesNumero - 1, 1)
  const mesAbreviado = data.toLocaleDateString('pt-BR', { month: 'short' }).replace('.', '')
  return `${mesAbreviado}/${String(ano).slice(-2)}`
}

/** Intervalo {inicio, fim} (ambos "YYYY-MM") com os `quantidade` meses até `mes`, inclusive */
export function ultimosMeses(mes: string, quantidade: number): { inicio: string; fim: string } {
  let inicio = mes
  for (let i = 1; i < quantidade; i++) {
    inicio = mesAnterior(inicio)
  }
  return { inicio, fim: mes }
}

const UM_DIA_MS = 24 * 60 * 60 * 1000

/** Converte uma data para "YYYY-MM-DD" (fuso local) */
function paraISO(data: Date): string {
  const ano = String(data.getFullYear())
  const mes = String(data.getMonth() + 1).padStart(2, '0')
  const dia = String(data.getDate()).padStart(2, '0')
  return `${ano}-${mes}-${dia}`
}

/** Data de hoje no formato "YYYY-MM-DD" (fuso local) */
export function hojeISO(): string {
  return paraISO(new Date())
}

/** Intervalo {inicio, fim} (ambos "YYYY-MM-DD") dos 7 dias terminando em `ancora`, inclusive */
export function intervaloDaSemana(ancora: string): { inicio: string; fim: string } {
  const fim = new Date(`${ancora}T12:00:00`)
  const inicio = new Date(fim.getTime() - 6 * UM_DIA_MS)
  return { inicio: paraISO(inicio), fim: ancora }
}

/** Recua 7 dias a partir de "YYYY-MM-DD" */
export function semanaAnterior(ancora: string): string {
  return paraISO(new Date(new Date(`${ancora}T12:00:00`).getTime() - 7 * UM_DIA_MS))
}

/** Avança 7 dias a partir de "YYYY-MM-DD" */
export function proximaSemana(ancora: string): string {
  return paraISO(new Date(new Date(`${ancora}T12:00:00`).getTime() + 7 * UM_DIA_MS))
}

/** Ano atual como string "YYYY" */
export function anoAtual(): string {
  return String(new Date().getFullYear())
}

/** Intervalo {inicio, fim} (ambos "YYYY-MM-DD") do ano informado ("YYYY") */
export function intervaloDoAno(ano: string): { inicio: string; fim: string } {
  return { inicio: `${ano}-01-01`, fim: `${ano}-12-31` }
}

/** Ano anterior a partir de "YYYY" */
export function anoAnterior(ano: string): string {
  return String(Number(ano) - 1)
}

/** Próximo ano a partir de "YYYY" */
export function proximoAno(ano: string): string {
  return String(Number(ano) + 1)
}

/** Formata "YYYY-MM-DD" como dia/mês pt-BR (ex.: "15/06") */
export function formatarDiaCurto(data: string): string {
  return new Date(`${data}T12:00:00`).toLocaleDateString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
  })
}

/** Formata o intervalo {inicio, fim} (ambos "YYYY-MM-DD") como "dd/MM – dd/MM" */
export function formatarIntervaloSemana(inicio: string, fim: string): string {
  return `${formatarDiaCurto(inicio)} – ${formatarDiaCurto(fim)}`
}

/**
 * Formata o `periodo` ("YYYY-MM-DD") de um ponto de série temporal como rótulo de eixo,
 * conforme a granularidade: DIA -> "dd/MM"; MES -> mês abreviado/ano (ex.: "jun/26").
 */
export function formatarPontoSerie(periodo: string, granularidade: Granularidade): string {
  if (granularidade === 'MES') return formatarMesCurto(periodo.slice(0, 7))
  return formatarDiaCurto(periodo)
}

/** Formata o intervalo {inicio, fim} (ambos "YYYY-MM") como "mmm/aa – mmm/aa" */
export function formatarIntervaloMeses(inicio: string, fim: string): string {
  return `${formatarMesCurto(inicio)} – ${formatarMesCurto(fim)}`
}

export type Aba = 'rosca' | 'linha' | 'coluna'

/** Valida o parâmetro `tab` da URL; retorna "rosca" se ausente ou inválido */
export function abaValidaOuPadrao(valor: string | undefined): Aba {
  return valor === 'rosca' || valor === 'linha' || valor === 'coluna' ? valor : 'rosca'
}

export type DatasetRosca = 'despesas' | 'receitas'

/** Valida o parâmetro `roscaDataset` da URL; retorna "despesas" se ausente ou inválido */
export function datasetRoscaValidoOuPadrao(valor: string | undefined): DatasetRosca {
  return valor === 'despesas' || valor === 'receitas' ? valor : 'despesas'
}

export type DatasetLinha = 'semana' | 'mes' | 'ano'

/** Valida o parâmetro `linhaDataset` da URL; retorna "semana" se ausente ou inválido */
export function datasetLinhaValidoOuPadrao(valor: string | undefined): DatasetLinha {
  return valor === 'semana' || valor === 'mes' || valor === 'ano' ? valor : 'semana'
}

export type DatasetColuna = 'balanco' | 'fluxo'

/** Valida o parâmetro `colunaDataset` da URL; retorna "balanco" se ausente ou inválido */
export function datasetColunaValidoOuPadrao(valor: string | undefined): DatasetColuna {
  return valor === 'balanco' || valor === 'fluxo' ? valor : 'balanco'
}

const REGEX_DATA = /^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])$/

/** Valida "YYYY-MM-DD"; retorna hoje (`hojeISO`) se ausente ou inválido */
export function dataValidaOuHoje(valor: string | undefined): string {
  if (valor && REGEX_DATA.test(valor)) return valor
  return hojeISO()
}

const REGEX_ANO = /^\d{4}$/

/** Valida "YYYY"; retorna o ano atual (`anoAtual`) se ausente ou inválido */
export function anoValidoOuAtual(valor: string | undefined): string {
  if (valor && REGEX_ANO.test(valor)) return valor
  return anoAtual()
}

/**
 * Estado completo da página de gráficos, resolvido a partir dos `searchParams`. Resolver no
 * servidor (página) garante que `mesAtual`/`hojeISO`/`anoAtual` sejam avaliados uma única vez,
 * evitando divergência de hidratação entre servidor e cliente em viradas de período.
 */
export type GraficosParams = {
  tab: Aba
  roscaDataset: DatasetRosca
  roscaMes: string
  linhaDataset: DatasetLinha
  linhaSemana: string
  linhaMes: string
  linhaAno: string
  colunaDataset: DatasetColuna
  colunaMesInicio: string
  colunaMesFim: string
  colunaMesFluxo: string
}

export type GraficosSearchParams = { [K in keyof GraficosParams]?: string }

/** Resolve os `searchParams` da página de gráficos, aplicando os defaults de cada campo. */
export function resolverGraficosParams(raw: GraficosSearchParams): GraficosParams {
  return {
    tab: abaValidaOuPadrao(raw.tab),
    roscaDataset: datasetRoscaValidoOuPadrao(raw.roscaDataset),
    roscaMes: mesValidoOuAtual(raw.roscaMes),
    linhaDataset: datasetLinhaValidoOuPadrao(raw.linhaDataset),
    linhaSemana: dataValidaOuHoje(raw.linhaSemana),
    linhaMes: mesValidoOuAtual(raw.linhaMes),
    linhaAno: anoValidoOuAtual(raw.linhaAno),
    colunaDataset: datasetColunaValidoOuPadrao(raw.colunaDataset),
    colunaMesInicio: mesValidoOuAtual(raw.colunaMesInicio),
    colunaMesFim: mesValidoOuAtual(raw.colunaMesFim),
    colunaMesFluxo: mesValidoOuAtual(raw.colunaMesFluxo),
  }
}

export type ParametrosLinha = {
  inicio: string
  fim: string
  granularidade: Granularidade
  rotulo: string
}

/** Deriva o intervalo/granularidade/rótulo da aba Linha a partir do dataset e das âncoras. */
export function resolverParametrosLinha(
  dataset: DatasetLinha,
  ancoras: { semana: string; mes: string; ano: string }
): ParametrosLinha {
  switch (dataset) {
    case 'semana': {
      const intervalo = intervaloDaSemana(ancoras.semana)
      return {
        ...intervalo,
        granularidade: 'DIA',
        rotulo: formatarIntervaloSemana(intervalo.inicio, intervalo.fim),
      }
    }
    case 'mes': {
      const intervalo = intervaloDoMes(ancoras.mes)
      return { ...intervalo, granularidade: 'DIA', rotulo: formatarMesLabel(ancoras.mes) }
    }
    case 'ano': {
      const intervalo = intervaloDoAno(ancoras.ano)
      return { ...intervalo, granularidade: 'MES', rotulo: ancoras.ano }
    }
  }
}

export type IntervaloColuna = {
  intervalo: { inicio: string; fim: string }
  invalido: boolean
}

/**
 * Deriva o intervalo de busca da aba Coluna. No dataset "fluxo" são sempre os últimos 6 meses
 * a partir de `mesFluxo`. No "balanco", valida que `mesInicio <= mesFim`; se inválido, marca
 * `invalido: true` e usa `mesFim` como início (intervalo degenerado, mas válido para a busca).
 */
export function resolverIntervaloColuna(
  dataset: DatasetColuna,
  meses: { mesInicio: string; mesFim: string; mesFluxo: string }
): IntervaloColuna {
  if (dataset === 'fluxo') {
    return { intervalo: ultimosMeses(meses.mesFluxo, 6), invalido: false }
  }
  const invalido = meses.mesInicio > meses.mesFim
  return {
    intervalo: { inicio: invalido ? meses.mesFim : meses.mesInicio, fim: meses.mesFim },
    invalido,
  }
}
