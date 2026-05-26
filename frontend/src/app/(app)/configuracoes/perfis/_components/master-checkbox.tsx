'use client'

import { useEffect, useRef } from 'react'

type MasterCheckboxProps = {
  allSelected: boolean
  someSelected: boolean
  onChange: () => void
  disabled?: boolean
}

export function MasterCheckbox({
  allSelected,
  someSelected,
  onChange,
  disabled = false,
}: Readonly<MasterCheckboxProps>) {
  const ref = useRef<HTMLInputElement>(null)

  useEffect(() => {
    if (ref.current) ref.current.indeterminate = someSelected
  }, [someSelected])

  return (
    <input
      ref={ref}
      type="checkbox"
      className="accent-brand-primary"
      checked={allSelected}
      disabled={disabled}
      onChange={onChange}
    />
  )
}
