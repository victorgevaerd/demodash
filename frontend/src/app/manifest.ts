import type { MetadataRoute } from 'next'

export default function manifest(): MetadataRoute.Manifest {
  return {
    name: 'DeMoDash',
    short_name: 'DeMoDash',
    description: 'Plataforma de gerenciamento para Capítulos DeMolay.',
    start_url: '/',
    display: 'standalone',
    background_color: '#263240',
    theme_color: '#263240',
    lang: 'pt-BR',
    icons: [
      {
        src: '/android-chrome-192x192.png',
        sizes: '192x192',
        type: 'image/png',
      },
      {
        src: '/android-chrome-512x512.png',
        sizes: '512x512',
        type: 'image/png',
      },
      {
        src: '/android-chrome-512x512.png',
        sizes: '512x512',
        type: 'image/png',
        purpose: 'maskable',
      },
    ],
  }
}
