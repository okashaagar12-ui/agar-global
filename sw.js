const CACHE_NAME = 'agar-global-calc-v120';
const ASSETS = ['./index.html','./manifest.json','./manifest-cost.json','./icons/cost-192.png','./icons/icon-192.png','./icons/icon-512.png','./icons/icon-512-maskable.png'];
self.addEventListener('install', e => { e.waitUntil(caches.open(CACHE_NAME).then(c => c.addAll(ASSETS))); self.skipWaiting(); });
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(k => k !== CACHE_NAME).map(k => caches.delete(k)))).then(() => self.clients.claim()));
});
self.addEventListener('fetch', e => {
  const url = new URL(e.request.url);
  if (url.origin !== self.location.origin || e.request.method !== 'GET') return;   // outside requests go straight to the network
  const page = e.request.mode === 'navigate' || url.pathname.endsWith('/') || url.pathname.endsWith('.html');
  if (page) {
    // the app page: always try the network first so a new version shows straight away; use the saved copy only when offline
    e.respondWith(fetch(e.request, {cache: 'no-store'}).then(r => {
      if (r && r.status === 200) { const copy = r.clone(); caches.open(CACHE_NAME).then(c => c.put(e.request, copy)); }
      return r;
    }).catch(() => caches.match(e.request, {ignoreSearch: true}).then(c => c || caches.match('./index.html'))));
    return;
  }
  e.respondWith(caches.match(e.request).then(cached => cached || fetch(e.request).then(r => {
    if (r && r.status === 200) { const copy = r.clone(); caches.open(CACHE_NAME).then(c => c.put(e.request, copy)); }
    return r;
  })));
});
