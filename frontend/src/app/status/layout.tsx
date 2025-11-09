import { Logo } from '@/components/app/logo'

export default function StatusLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <div className="flex min-h-screen flex-col bg-background">
      <header className="flex h-16 w-full flex-shrink-0 items-center border-b border-surface bg-background px-4">
        <Logo />
      </header>

      <main className="flex-1 overflow-y-auto p-4 lg:p-6">{children}</main>
    </div>
  )
}
