const http = require('http');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const PORT = process.env.PORT || 3000;
const VAULT_FILE_PATH = path.join(__dirname, 'vault.dat');
const PUBLIC_DIR = path.join(__dirname, 'public');

// MIME types
const MIME_TYPES = {
    '.html': 'text/html',
    '.css': 'text/css',
    '.js': 'application/javascript',
    '.json': 'application/json',
    '.png': 'image/png',
    '.ico': 'image/x-icon',
    '.dat': 'application/octet-stream',
    '.vault': 'application/octet-stream'
};

// Ensure public directory exists
if (!fs.existsSync(PUBLIC_DIR)) {
    fs.mkdirSync(PUBLIC_DIR, { recursive: true });
}

// REST & Static Server
const server = http.createServer((req, res) => {
    // CORS headers for local demonstration
    res.setHeader('Access-Control-Allow-Origin', '*');
    res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
    res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');

    if (req.method === 'OPTIONS') {
        res.writeHead(204);
        res.end();
        return;
    }

    const url = new URL(req.url, `http://${req.headers.host}`);
    const pathname = url.pathname;

    // API ENDPOINTS
    if (pathname.startsWith('/api/')) {
        handleApi(req, res, pathname, url);
        return;
    }

    // STATIC FILE SERVING
    let filePath = pathname === '/' ? path.join(PUBLIC_DIR, 'index.html') : path.join(PUBLIC_DIR, pathname);
    
    // Fallback if requested directly from workspace root (e.g. app.html)
    if (!fs.existsSync(filePath) && fs.existsSync(path.join(__dirname, pathname))) {
        filePath = path.join(__dirname, pathname);
    }

    if (fs.existsSync(filePath) && fs.statSync(filePath).isFile()) {
        const ext = path.extname(filePath).toLowerCase();
        const contentType = MIME_TYPES[ext] || 'application/octet-stream';
        res.writeHead(200, { 'Content-Type': contentType });
        fs.createReadStream(filePath).pipe(res);
    } else {
        // Fallback to index.html for SPA routing
        const indexFile = path.join(PUBLIC_DIR, 'index.html');
        if (fs.existsSync(indexFile)) {
            res.writeHead(200, { 'Content-Type': 'text/html' });
            fs.createReadStream(indexFile).pipe(res);
        } else {
            res.writeHead(404, { 'Content-Type': 'text/plain' });
            res.end('Not Found');
        }
    }
});

function handleApi(req, res, pathname, url) {
    if (pathname === '/api/vault/status' && req.method === 'GET') {
        const exists = fs.existsSync(VAULT_FILE_PATH);
        let size = 0;
        let modified = null;
        let headerInfo = null;

        if (exists) {
            const stats = fs.statSync(VAULT_FILE_PATH);
            size = stats.size;
            modified = stats.mtime;

            if (size >= 38) {
                try {
                    const buf = fs.readFileSync(VAULT_FILE_PATH);
                    const magic = buf.subarray(0, 4).toString('ascii');
                    const version = buf.readUInt16BE(4);
                    const iterations = buf.readUInt32BE(6);
                    const saltHex = buf.subarray(10, 26).toString('hex');
                    const ivHex = buf.subarray(26, 38).toString('hex');
                    const ciphertextLength = buf.length >= 42 ? buf.readUInt32BE(38) : (size - 42);

                    headerInfo = {
                        magic,
                        validFormat: magic === 'SVLT',
                        version,
                        iterations,
                        saltHex,
                        ivHex,
                        ciphertextLength,
                        totalSize: size
                    };
                } catch (e) {
                    headerInfo = { error: e.message };
                }
            }
        }

        res.writeHead(200, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({
            exists,
            path: VAULT_FILE_PATH,
            size,
            modified,
            headerInfo
        }));
        return;
    }

    if (pathname === '/api/vault/binary' && req.method === 'GET') {
        if (!fs.existsSync(VAULT_FILE_PATH)) {
            res.writeHead(404, { 'Content-Type': 'application/json' });
            res.end(JSON.stringify({ error: 'Vault file does not exist' }));
            return;
        }

        const buf = fs.readFileSync(VAULT_FILE_PATH);
        res.writeHead(200, {
            'Content-Type': 'application/octet-stream',
            'Content-Disposition': 'attachment; filename="vault.dat"'
        });
        res.end(buf);
        return;
    }

    if (pathname === '/api/vault/save' && req.method === 'POST') {
        let body = [];
        req.on('data', chunk => body.push(chunk));
        req.on('end', () => {
            const buffer = Buffer.concat(body);
            if (buffer.length < 38) {
                res.writeHead(400, { 'Content-Type': 'application/json' });
                res.end(JSON.stringify({ error: 'Payload too small to be a valid vault container' }));
                return;
            }

            // Two-Phase Atomic Write
            const tmpPath = VAULT_FILE_PATH + '.tmp';
            try {
                fs.writeFileSync(tmpPath, buffer);
                fs.renameSync(tmpPath, VAULT_FILE_PATH);
                const stats = fs.statSync(VAULT_FILE_PATH);

                res.writeHead(200, { 'Content-Type': 'application/json' });
                res.end(JSON.stringify({
                    success: true,
                    size: stats.size,
                    modified: stats.mtime
                }));
            } catch (err) {
                if (fs.existsSync(tmpPath)) fs.unlinkSync(tmpPath);
                res.writeHead(500, { 'Content-Type': 'application/json' });
                res.end(JSON.stringify({ error: err.message }));
            }
        });
        return;
    }

    if (pathname === '/api/vault/tamper' && req.method === 'POST') {
        // Demonstration endpoint: Deliberately flip 1 byte in ciphertext to demonstrate AEAD tag mismatch
        if (!fs.existsSync(VAULT_FILE_PATH)) {
            res.writeHead(404, { 'Content-Type': 'application/json' });
            res.end(JSON.stringify({ error: 'No vault file to tamper' }));
            return;
        }

        try {
            const buf = fs.readFileSync(VAULT_FILE_PATH);
            if (buf.length > 45) {
                // Flip a byte in the encrypted section
                buf[44] ^= 0xFF;
                fs.writeFileSync(VAULT_FILE_PATH, buf);
                res.writeHead(200, { 'Content-Type': 'application/json' });
                res.end(JSON.stringify({
                    success: true,
                    tamperedOffset: 44,
                    message: 'Byte at offset 44 flipped with 0xFF. AES-256-GCM authentication tag should now fail on decryption.'
                }));
            } else {
                res.writeHead(400, { 'Content-Type': 'application/json' });
                res.end(JSON.stringify({ error: 'Vault file too short to tamper safely' }));
            }
        } catch (err) {
            res.writeHead(500, { 'Content-Type': 'application/json' });
            res.end(JSON.stringify({ error: err.message }));
        }
        return;
    }

    res.writeHead(404, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ error: 'API route not found' }));
}

server.listen(PORT, () => {
    console.log(`==================================================================`);
    console.log(`  SecureVault Enterprise Server running at http://localhost:${PORT}`);
    console.log(`  Local Vault File: ${VAULT_FILE_PATH}`);
    console.log(`==================================================================`);
});
