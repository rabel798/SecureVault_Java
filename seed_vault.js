const fs = require('fs');
const crypto = require('crypto');
const path = require('path');

const VAULT_FILE = path.join(__dirname, 'vault.dat');
const MASTER_PASSWORD = 'Thapar#2026!Vault';
const DEFAULT_ITERATIONS = 600000;

const SEED_DATA = {
    version: 1,
    lastModified: Date.now(),
    records: [
        {
            id: '1',
            serviceName: 'Thapar Webkiosk',
            username: '1024170067',
            password: 'Wk$2026!ThaparPortal#9',
            url: 'https://webkiosk.thapar.edu',
            category: 'Academic',
            notes: 'Semester 5 Course Registration Portal',
            favorite: true,
            createdAt: Date.now() - 86400000 * 3,
            lastModifiedAt: Date.now() - 86400000 * 3
        },
        {
            id: '2',
            serviceName: 'Thapar Google Workspace',
            username: 'rahul@thapar.edu',
            password: 'Google#Thapar2026!Key',
            url: 'https://accounts.google.com',
            category: 'Academic',
            notes: 'Student Institutional Email',
            favorite: true,
            createdAt: Date.now() - 86400000 * 2,
            lastModifiedAt: Date.now() - 86400000 * 2
        },
        {
            id: '3',
            serviceName: 'GitHub Enterprise',
            username: 'rahul-dev',
            password: 'ghp_SecureDevPass2026!Token',
            url: 'https://github.com',
            category: 'Enterprise',
            notes: 'TIET Computer Engineering Repositories',
            favorite: false,
            createdAt: Date.now() - 86400000 * 5,
            lastModifiedAt: Date.now() - 86400000 * 1
        },
        {
            id: '4',
            serviceName: 'State Bank of India',
            username: 'rahul_tiet',
            password: 'SBI$NetBank#99Secure2026',
            url: 'https://www.onlinesbi.sbi',
            category: 'Finance',
            notes: 'Educational fee portal banking account',
            favorite: false,
            createdAt: Date.now() - 86400000 * 10,
            lastModifiedAt: Date.now() - 86400000 * 4
        }
    ]
};

function createInitialVault() {
    console.log('Deriving 256-bit AES key via PBKDF2 with HMAC-SHA256 (600,000 iterations)...');
    const salt = crypto.randomBytes(16);
    const key = crypto.pbkdf2Sync(MASTER_PASSWORD, salt, DEFAULT_ITERATIONS, 32, 'sha256');

    console.log('Encrypting JSON payload with AES-256-GCM...');
    const iv = crypto.randomBytes(12); // 96-bit IV
    const cipher = crypto.createCipheriv('aes-256-gcm', key, iv);
    
    const plaintext = Buffer.from(JSON.stringify(SEED_DATA), 'utf-8');
    const ciphertext = Buffer.concat([cipher.update(plaintext), cipher.final()]);
    const authTag = cipher.getAuthTag(); // 16 bytes (128-bit) tag

    // Append auth tag to ciphertext (standard GCM format expected by Web Crypto and Java)
    const cipherWithTag = Buffer.concat([ciphertext, authTag]);

    // Build binary file:
    // 0x00-0x03: Magic 'SVLT' (4B)
    // 0x04-0x05: Version 1 (2B)
    // 0x06-0x09: Iterations 600000 (4B)
    // 0x0A-0x19: Salt (16B)
    // 0x1A-0x25: IV (12B)
    // 0x26-0x29: Cipher Length (4B)
    // 0x2A-End: Ciphertext + Auth Tag
    const header = Buffer.alloc(42);
    header.write('SVLT', 0, 4, 'ascii');
    header.writeUInt16BE(1, 4);
    header.writeUInt32BE(DEFAULT_ITERATIONS, 6);
    salt.copy(header, 10);
    iv.copy(header, 26);
    header.writeUInt32BE(cipherWithTag.length, 38);

    const vaultBuffer = Buffer.concat([header, cipherWithTag]);
    fs.writeFileSync(VAULT_FILE, vaultBuffer);

    console.log(`[SUCCESS] vault.dat created successfully at ${VAULT_FILE}`);
    console.log(`Size: ${vaultBuffer.length} bytes`);
    console.log(`Default Master Password: "${MASTER_PASSWORD}"`);
}

createInitialVault();
