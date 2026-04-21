import { cookies } from 'next/headers'
import { type NextRequest, NextResponse } from 'next/server'

export async function GET(request: NextRequest) {
  const para = request.nextUrl.searchParams.get('para') ?? '/'
  const safePara = para.startsWith('/') && !para.startsWith('//') ? para : '/'

  const cookieStore = await cookies()
  cookieStore.delete('session')
  cookieStore.delete('deve-alterar-senha')

  return NextResponse.redirect(new URL(safePara, request.url))
}
