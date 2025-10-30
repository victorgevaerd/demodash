import WarningAmberIcon from '@mui/icons-material/WarningAmber'

type StatusErrorProps = {
  message: string
}

export function StatusError(props: Readonly<StatusErrorProps>) {
  const { message } = props
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-red-50 p-4 text-red-700">
      <WarningAmberIcon className="mb-4 h-12 w-12" />
      <h2 className="text-xl font-medium">Erro ao carregar o status</h2>
      <p className="max-w-md text-center">{message}</p>
    </div>
  )
}
