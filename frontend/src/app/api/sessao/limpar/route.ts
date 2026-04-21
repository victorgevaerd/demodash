import { type NextRequest, NextResponse } from 'next/server'

export function GET(request: NextRequest) {
  const para = request.nextUrl.searchParams.get('para') ?? '/'
  const safePara = para.startsWith('/') && !para.startsWith('//') ? para : '/'

  const response = NextResponse.redirect(new URL(safePara, request.url))
  response.cookies.delete('session')
  response.cookies.delete('deve-alterar-senha')
  return response
}
