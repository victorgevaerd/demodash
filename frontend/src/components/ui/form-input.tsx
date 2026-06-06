'use client'

import React from 'react'

import { cn } from '@/lib/utils'

type FormInputProps = {
  label: string
  icon?: React.ReactNode
  endIcon?: React.ReactNode
  name: string
  isRequired?: boolean
  errorMessage?: string
} & React.ComponentProps<'input'>

export function FormInput({
  label,
  icon,
  endIcon,
  name,
  isRequired,
  errorMessage,
  className,
  ...props
}: Readonly<FormInputProps>) {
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
      <div className="relative mt-2">
        {icon && <span className="absolute inset-y-0 left-0 flex items-center pl-3">{icon}</span>}
        <input
          id={id}
          name={name}
          className={cn(
            'block w-full rounded-md border-0 bg-background/70 py-2.5 text-text-primary placeholder:text-text-secondary focus:ring-2 focus:ring-inset focus:ring-primary sm:text-sm [color-scheme:dark]',
            icon ? 'pl-10' : 'pl-3',
            endIcon ? 'pr-10' : 'pr-3',
            errorMessage && 'ring-2 ring-inset ring-error focus:ring-error',
            className
          )}
          {...props}
        />
        {endIcon && (
          <span className="absolute inset-y-0 right-0 flex items-center pr-3">{endIcon}</span>
        )}
      </div>

      {/* Mensagem de Erro ou Obrigatório */}
      <div className="mt-1 min-h-[1.25rem] text-xs">{message}</div>
    </div>
  )
}
