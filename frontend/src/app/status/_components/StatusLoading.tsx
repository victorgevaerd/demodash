import AutorenewIcon from '@mui/icons-material/Autorenew'

export function StatusLoading() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-gray-50 text-gray-600">
      <AutorenewIcon className="mb-4 h-12 w-12 animate-spin" />
      <h2 className="text-xl font-medium">Carregando status do sistema...</h2>
      <p>Buscando dados do servidor.</p>
    </div>
  )
}
