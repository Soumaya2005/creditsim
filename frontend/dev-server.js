/*
 * Serveur de développement du frontend (sans dépendance, Node.js 18+).
 *   - sert les pages statiques de ce dossier ;
 *   - relaie /api vers le backend Spring Boot, exactement comme Nginx le fait dans Docker.
 *
 * Usage :  node dev-server.js          (puis ouvrir http://localhost:4200)
 * Variables optionnelles : PORT (4200), BACKEND_URL (http://localhost:8080)
 */
const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = Number(process.env.PORT || 4200);
const BACKEND = new URL(process.env.BACKEND_URL || 'http://localhost:8080');

const TYPES = {
    '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8',
    '.css': 'text/css; charset=utf-8', '.json': 'application/json', '.svg': 'image/svg+xml',
    '.png': 'image/png', '.jpg': 'image/jpeg', '.ico': 'image/x-icon'
};

function proxy(req, res) {
    const upstream = http.request({
        hostname: BACKEND.hostname, port: BACKEND.port || 80, path: req.url, method: req.method,
        headers: { ...req.headers, host: BACKEND.host }
    }, (up) => {
        res.writeHead(up.statusCode, up.headers);
        up.pipe(res);
    });
    upstream.on('error', () => {
        res.writeHead(502, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({ message: 'Backend injoignable sur ' + BACKEND.origin + ' : le backend est-il démarré ?' }));
    });
    req.pipe(upstream);
}

function serveStatic(req, res) {
    let pathname = decodeURIComponent(new URL(req.url, 'http://localhost').pathname);
    if (pathname.endsWith('/')) pathname += 'index.html';
    const file = path.normalize(path.join(__dirname, pathname));
    const name = path.basename(file);
    // On reste dans le dossier frontend et on ne sert pas les fichiers de config/outillage
    if (!file.startsWith(__dirname + path.sep) || name === 'dev-server.js' || name === 'Dockerfile' || name === 'nginx.conf') {
        res.writeHead(404); return res.end('Not found');
    }
    fs.readFile(file, (err, data) => {
        if (err) { res.writeHead(404); return res.end('Not found'); }
        res.writeHead(200, { 'Content-Type': TYPES[path.extname(file)] || 'application/octet-stream' });
        res.end(data);
    });
}

http.createServer((req, res) => (req.url.startsWith('/api/') ? proxy(req, res) : serveStatic(req, res)))
    .listen(PORT, () => console.log(`CreditSim frontend : http://localhost:${PORT}  (API relayée vers ${BACKEND.origin})`));
