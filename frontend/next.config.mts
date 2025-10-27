import type { NextConfig } from 'next'

const nextConfig: NextConfig = {
  rewrites() {
    return [
      {
        source: '/api/:path*',
        destination: 'https://api.demodash.com.br/:path*',
      },
    ]
  },
}

export default nextConfig
