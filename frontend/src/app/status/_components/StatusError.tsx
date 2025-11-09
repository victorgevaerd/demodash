import WarningAmberIcon from '@mui/icons-material/WarningAmber'

type StatusErrorProps = {
  message: string
}

export function StatusError(props: Readonly<StatusErrorProps>) {
  const { message } = props
  return (
    <div className="flex h-full min-h-[50vh] flex-col items-center justify-center bg-transparent text-error">
      <WarningAmberIcon className="mb-4 h-12 w-12" />
      <h2 className="text-xl font-medium">Erro ao carregar o status</h2>
      <p className="max-w-md text-center">{message}</p>
    </div>
  )
}
