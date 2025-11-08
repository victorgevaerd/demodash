'use server'

import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import { type InternalError } from '@/lib/api/errors'

export async function authenticate(
  prevState: InternalError | null,
  formData: FormData
): Promise<InternalError> {
  const login = formData.get('login') as string
  const password = formData.get('password')

  // Simulação de "dummy" login
  console.log('Login (Server Action):', login)
  console.log('Password (Server Action):', password)

  // Na versão final, aqui ficará a chamada para a API SpringBoot
  // e validaria o usuário.
  // Como é "dummy", vamos aceitar qualquer coisa.

  // O "await" simula a latência da rede da API
  await new Promise(resolve => setTimeout(resolve, 1000))

  const cookie = await cookies()
  cookie.set('session', login, {
    httpOnly: true,
    secure: process.env.NODE_ENV === 'production',
    maxAge: 60 * 60 * 24, // 1 dia
    path: '/',
  })

  redirect('/')
}

export async function logout() {
  const cookie = await cookies()
  cookie.delete('session')
  redirect('/login')
}
