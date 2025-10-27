import type { NextConfig } from 'next'

import { env } from './env.mts'

const nextConfig: NextConfig = {
  rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: `${env.API_PROXY_URL}/:path*`,
      },
    ]
  },
}

export default nextConfig
