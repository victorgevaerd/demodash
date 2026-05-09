import { type NextRequest, NextResponse } from 'next/server'

import { safeRedirectPath } from '@/utils/redirect'

export function GET(request: NextRequest) {
  const para = request.nextUrl.searchParams.get('para')
  const response = NextResponse.redirect(new URL(safeRedirectPath(para), request.url))
  response.cookies.delete({ name: 'session', path: '/' })
  response.cookies.delete({ name: 'deve-alterar-senha', path: '/' })
  return response
}
