import AutorenewIcon from '@mui/icons-material/Autorenew'

export function StatusLoading() {
  return (
    <div className="flex h-full min-h-[50vh] flex-col items-center justify-center bg-transparent text-text-secondary">
      <AutorenewIcon className="mb-4 h-12 w-12 animate-spin" />
      <h2 className="text-xl font-medium text-text-primary">Carregando status do sistema...</h2>
      <p>Buscando dados do servidor.</p>
    </div>
  )
}
