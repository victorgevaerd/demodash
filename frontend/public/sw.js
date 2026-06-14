// Service worker mínimo, sem Cache Storage.
//
// Existe apenas para habilitar o prompt nativo de instalação do app
// (exigido pelo Chrome no Android). Deliberadamente não implementa cache
// offline: dados autenticados (membros, financeiro, sessão) não podem ser
// persistidos no dispositivo por restrição de segurança da informação.

self.addEventListener('install', () => {
  self.skipWaiting()
})

self.addEventListener('activate', event => {
  event.waitUntil(self.clients.claim())
})

self.addEventListener('fetch', event => {
  event.respondWith(fetch(event.request).catch(() => Response.error()))
})
