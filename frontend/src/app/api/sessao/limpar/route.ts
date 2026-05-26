import { type NextRequest, NextResponse } from 'next/server'

import { readRedirectParam } from '@/utils/redirect'

export function GET(request: NextRequest) {
  const response = NextResponse.redirect(
    new URL(readRedirectParam(request.nextUrl.searchParams), request.url)
  )
  response.cookies.delete({ name: 'session', path: '/' })
  response.cookies.delete({ name: 'deve-alterar-senha', path: '/' })
  return response
}
