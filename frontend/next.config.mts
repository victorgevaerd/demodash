import type { NextConfig } from 'next'

import { env } from './env.mts'

const isDev = process.env.NODE_ENV === 'development'

const nextConfig: NextConfig = {
  rewrites() {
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
