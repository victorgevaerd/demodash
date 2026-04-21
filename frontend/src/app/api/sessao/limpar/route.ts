import { type NextRequest, NextResponse } from 'next/server'

import { safeRedirectPath } from '@/utils/redirect'

export function GET(request: NextRequest) {
  const para = request.nextUrl.searchParams.get('para')
  const response = NextResponse.redirect(new URL(safeRedirectPath(para), request.url))
  response.cookies.delete('session')
  response.cookies.delete('deve-alterar-senha')
  return response
}
