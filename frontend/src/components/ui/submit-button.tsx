'use client'

import { useFormStatus } from 'react-dom'

import { cn } from '@/lib/utils'

type SubmitButtonProps = {
  children: React.ReactNode
  pendingText?: string
  isPending?: boolean
} & React.ComponentProps<'button'>

export function SubmitButton({
  children,
  className,
  disabled,
  pendingText = 'Aguarde...',
  isPending: isPendingProp,
  ...props
}: Readonly<SubmitButtonProps>) {
  const { pending: formPending } = useFormStatus()
  const pending = isPendingProp ?? formPending

  return (
    <button
      type="submit"
      disabled={pending || disabled}
      className={cn(
        'w-full rounded-full bg-brand-light-gray px-4 py-3 text-lg font-semibold text-brand-dark-blue shadow-sm transition-transform duration-150 ease-in-out hover:scale-105 hover:bg-white focus:outline-none focus:ring-2 focus:ring-primary focus:ring-offset-2 focus:ring-offset-background',
        'disabled:scale-100 disabled:cursor-not-allowed disabled:bg-brand-light-gray/70',
        className
      )}
      {...props}
    >
      {pending ? pendingText : children}
    </button>
  )
}
