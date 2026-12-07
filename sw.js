const CACHE_NAME = 'agar-global-calc-v83';
const ASSETS = ['./index.html','./manifest.json','./icons/icon-192.png','./icons/icon-512.png','./icons/icon-512-maskable.png'];
self.addEventListener('install', e => { e.waitUntil(caches.open(CACHE_NAME).then(c => c.addAll(ASSETS))); self.skipWaiting(); });
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(k => k !== CACHE_NAME).map(k => caches.delete(k)))));
  self.clients.claim();
});
self.addEventListener('fetch', e => {
  // Only cache this app's own files. Outside requests (the live exchange rate, fonts) go straight to the network.
  if (new URL(e.request.url).origin !== self.location.origin) return;
  e.respondWith(caches.match(e.request).then(cached => cached || fetch(e.request).then(r => {
    if (r && r.status === 200 && e.request.method === 'GET') { const copy = r.clone(); caches.open(CACHE_NAME).then(c => c.put(e.request, copy)); }
    return r;
  }).catch(() => cached)));
});
