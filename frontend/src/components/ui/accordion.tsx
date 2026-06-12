'use client'

import ExpandMoreOutlined from '@mui/icons-material/ExpandMoreOutlined'
import * as AccordionPrimitive from '@radix-ui/react-accordion'
import type { ComponentPropsWithoutRef } from 'react'

export const Accordion = AccordionPrimitive.Root

export function AccordionItem({
  className = '',
  ...props
}: Readonly<ComponentPropsWithoutRef<typeof AccordionPrimitive.Item>>) {
  return (
    <AccordionPrimitive.Item
      className={`rounded-xl border border-white/10 bg-surface ${className}`}
      {...props}
    />
  )
}

export function AccordionTrigger({
  className = '',
  children,
  ...props
}: Readonly<ComponentPropsWithoutRef<typeof AccordionPrimitive.Trigger>>) {
  return (
    <AccordionPrimitive.Header className="flex min-w-0 flex-1">
      <AccordionPrimitive.Trigger
        className={`group flex flex-1 items-center justify-between gap-3 rounded-xl p-4 text-left text-text-primary outline-none transition-colors hover:bg-background focus-visible:ring-2 focus-visible:ring-primary ${className}`}
        {...props}
      >
        {children}
        <ExpandMoreOutlined className="shrink-0 text-text-secondary transition-transform duration-200 group-data-[state=open]:rotate-180" />
      </AccordionPrimitive.Trigger>
    </AccordionPrimitive.Header>
  )
}

export function AccordionContent({
  className = '',
  children,
  ...props
}: Readonly<ComponentPropsWithoutRef<typeof AccordionPrimitive.Content>>) {
  return (
    <AccordionPrimitive.Content
      className="overflow-hidden data-[state=closed]:animate-accordion-up data-[state=open]:animate-accordion-down"
      {...props}
    >
      <div className={`border-t border-white/10 p-4 text-sm text-text-secondary ${className}`}>
        {children}
      </div>
    </AccordionPrimitive.Content>
  )
}
