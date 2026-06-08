import AccountBalanceOutlined from '@mui/icons-material/AccountBalanceOutlined'
import ArrowDownwardOutlined from '@mui/icons-material/ArrowDownwardOutlined'
import ArrowUpwardOutlined from '@mui/icons-material/ArrowUpwardOutlined'

function formatarMoeda(valor: number) {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor)
}

type KpiCardProps = {
  titulo: string
  valor: number
  icon: React.ReactNode
  corValor?: string
}

function KpiCard({ titulo, valor, icon, corValor }: Readonly<KpiCardProps>) {
  return (
    <div className="overflow-hidden rounded-lg bg-surface shadow-lg print:shadow-none">
      <div className="flex items-center gap-3 border-b border-white/10 p-4">
        <span className="flex h-6 w-6 items-center justify-center text-brand-secondary">
          {icon}
        </span>
        <h2 className="text-sm font-semibold text-text-secondary">{titulo}</h2>
      </div>
      <div className="p-4">
        <p className={`text-2xl font-bold tabular-nums ${corValor ?? 'text-text-primary'}`}>
          {formatarMoeda(valor)}
        </p>
      </div>
    </div>
  )
}

type KpiCardsProps = {
  totalEntradas: number
  totalSaidas: number
  saldo: number
}

export function KpiCards({ totalEntradas, totalSaidas, saldo }: Readonly<KpiCardsProps>) {
  return (
    <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
      <KpiCard
        titulo="Total de Entradas"
        valor={totalEntradas}
        icon={<ArrowUpwardOutlined fontSize="small" />}
        corValor="text-success"
      />
      <KpiCard
        titulo="Total de Saídas"
        valor={totalSaidas}
        icon={<ArrowDownwardOutlined fontSize="small" />}
        corValor="text-error"
      />
      <KpiCard
        titulo="Saldo"
        valor={saldo}
        icon={<AccountBalanceOutlined fontSize="small" />}
        corValor={saldo >= 0 ? 'text-success' : 'text-error'}
      />
    </div>
  )
}
