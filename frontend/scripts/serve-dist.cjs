#!/usr/bin/env node
/* eslint-disable no-console */
/**
 * Tiny static server for the production build in ./dist (plain Node.js, no dependencies).
 * - Serves index.html for unknown paths so React Router deep links (/events, /venues, ...) work.
 * - Default port 4173, which the backend's CORS configuration allows (it allows 5173 and 4173).
 *   Override with: set PORT=5173   (only allowed origins will be able to call the API).
 */
const http = require('http');
const fs = require('fs');
const path = require('path');

const DIST = path.resolve(__dirname, '..', 'dist');
const PORT = Number(process.env.PORT) || 4173;
const TYPES = {
  '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8', '.map': 'application/json; charset=utf-8', '.svg': 'image/svg+xml',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg', '.gif': 'image/gif', '.ico': 'image/x-icon',
  '.woff': 'font/woff', '.woff2': 'font/woff2', '.ttf': 'font/ttf', '.eot': 'application/vnd.ms-fontobject',
};

if (!fs.existsSync(path.join(DIST, 'index.html'))) {
  console.error('dist/index.html not found. Run "npm run build" first.');
  process.exit(1);
}

function send(res, file, status = 200) {
  const ext = path.extname(file).toLowerCase();
  const cacheable = file.includes(`${path.sep}assets${path.sep}`);
  res.writeHead(status, {
    'Content-Type': TYPES[ext] || 'application/octet-stream',
    'Cache-Control': cacheable ? 'public, max-age=31536000, immutable' : 'no-cache',
  });
  fs.createReadStream(file).on('error', () => res.end()).pipe(res);
}

const server = http.createServer((req, res) => {
  let pathname;
  try { pathname = decodeURIComponent(new URL(req.url, 'http://localhost').pathname); } catch { res.writeHead(400); return res.end('Bad request'); }
  if (req.method !== 'GET' && req.method !== 'HEAD') { res.writeHead(405); return res.end('Method not allowed'); }

  const target = path.normalize(path.join(DIST, pathname));
  if (target !== DIST && !target.startsWith(DIST + path.sep)) { res.writeHead(403); return res.end('Forbidden'); }

  fs.stat(target, (err, stat) => {
    if (!err && stat.isFile()) return send(res, target);
    // A missing file with an extension is a real 404; anything else is a client-side route.
    if (path.extname(pathname)) { res.writeHead(404); return res.end('Not found'); }
    return send(res, path.join(DIST, 'index.html'));
  });
});

server.on('error', (e) => {
  console.error(e.code === 'EADDRINUSE' ? `Port ${PORT} is already in use.` : e.message);
  process.exit(1);
});
server.listen(PORT, 'localhost', () => console.log(`EventFlow (production build) at http://localhost:${PORT}`));
