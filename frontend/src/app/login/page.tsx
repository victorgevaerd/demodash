import Image from 'next/image'

import LoginForm from './_components/login-form'
import { StarsBackground } from './_components/stars-background'

export default async function LoginPage({
  searchParams,
}: {
  searchParams: Promise<{ from?: string }>
}) {
  const { from } = await searchParams

  return (
    <main className="relative flex min-h-screen flex-col items-center justify-center p-4">
      <StarsBackground />

      <div className="my-4 flex w-full max-w-md flex-col items-center rounded-lg bg-surface/50 p-8 shadow-xl backdrop-blur-sm">
        <div className="mb-8 flex flex-col items-center">
          <Image
            src="/demodash-logo.svg"
            alt="Logo DemoDash"
            width={100}
            height={100}
            className="rounded-full"
            priority
          />
          <h1 className="mt-4 text-4xl font-bold text-text-primary">DEMODASH</h1>
          <div className="mt-2 flex gap-1">
            <span className="text-md text-brand-secondary">★</span>
            <span className="text-md text-brand-secondary">★</span>
            <span className="text-md text-brand-primary">★</span>
            <span className="text-md text-brand-primary">★</span>
            <span className="text-md text-brand-red">★</span>
            <span className="text-md text-brand-primary">★</span>
            <span className="text-md text-brand-primary">★</span>
            <span className="text-md text-brand-secondary">★</span>
            <span className="text-md text-brand-secondary">★</span>
          </div>
        </div>

        <LoginForm from={from} />
      </div>
    </main>
  )
}
