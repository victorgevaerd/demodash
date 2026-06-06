import type { ReactNode } from 'react'

type FormAlertProps = {
  children: ReactNode
  className?: string
}

/**
 * Bloco de erro de formulário reutilizável.
 *
 * Renderiza um div com `role="alert"` (implica `aria-live="assertive"`)
 * e estilização padrão de erro. Use `className` para ajustes de layout
 * no contexto de uso (ex.: `className="mb-4"` em modais).
 */
export function FormAlert({ children, className }: Readonly<FormAlertProps>) {
  return (
    <div
      role="alert"
      aria-live="assertive"
      className={`rounded-lg bg-error/10 p-3 text-sm text-error${className ? ` ${className}` : ''}`}
    >
      {children}
    </div>
  )
}
