'use client'

import { inputBaseClass } from '@/lib/ui-classes'
import { cn } from '@/lib/utils'

type FormTextareaProps = {
  label: string
  name: string
  isRequired?: boolean
  errorMessage?: string
} & React.ComponentProps<'textarea'>

export function FormTextarea({
  label,
  name,
  isRequired,
  errorMessage,
  className,
  ...props
}: Readonly<FormTextareaProps>) {
  const id = props.id ?? name

  let message: React.ReactNode = null
  if (errorMessage) {
    message = <p className="text-error">{errorMessage}</p>
  } else if (isRequired) {
    message = <p className="text-text-secondary">Obrigatório</p>
  }

  return (
    <div className="w-full">
      <label
        htmlFor={id}
        className="block text-sm font-medium text-text-secondary"
      >
        {label}
      </label>
      <div className="mt-2">
        <textarea
          id={id}
          name={name}
          className={cn(
            inputBaseClass,
            'block w-full px-3 py-2.5 text-text-primary placeholder:text-text-secondary sm:text-sm',
            errorMessage && 'ring-2 ring-inset ring-error focus:ring-error',
            className
          )}
          aria-invalid={!!errorMessage}
          {...props}
        />
      </div>

      <div className="mt-1 min-h-[1.25rem] text-xs">{message}</div>
    </div>
  )
}
