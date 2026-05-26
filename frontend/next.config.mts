import type { NextConfig } from 'next'

import { env } from './env.mts'

const isDev = process.env.NODE_ENV === 'development'

const nextConfig: NextConfig = {
  rewrites() {
    // Conveniência de dev apenas — permite curl/Postman/browser direto em /api/*.
    // O app não usa esse rewrite: chamadas autenticadas vão por server actions.
    return [
      ...(isDev
        ? [
            {
              source: '/api/:path*',
              destination: `${env.SERVER_API_URL}/:path*`,
            },
          ]
        : []),
    ]
  },
}

export default nextConfig
