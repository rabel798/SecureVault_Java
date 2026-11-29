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
            serviceName: 'annas-archive',
            username: 'annas-archive.org',
            password: 'Anna$Archive2026!Key#9',
            url: 'https://annas-archive.org',
            category: 'Academic',
            notes: 'Open Library Repository',
            favorite: true,
            createdAt: Date.now() - 86400000 * 7,
            lastModifiedAt: Date.now() - 86400000 * 7
        },
        {
            id: '2',
            serviceName: 'GitHub',
            username: 'rahul-dev',
            password: 'ghp_SecureDevPass2026!Token',
            url: 'https://github.com',
            category: 'Enterprise',
            notes: 'GitHub Repositories',
            favorite: true,
            createdAt: Date.now() - 86400000 * 5,
            lastModifiedAt: Date.now() - 86400000 * 5
        },
        {
            id: '3',
            serviceName: 'lockwise',
            username: 'lockwise.sync@domain.com',
            password: 'Lckw!se#Vault2026@Pass',
            url: 'https://lockwise.firefox.com',
            category: 'Personal',
            notes: 'Sync Endpoint',
            favorite: true,
            createdAt: Date.now() - 86400000 * 4,
            lastModifiedAt: Date.now() - 86400000 * 4
        },
        {
            id: '4',
            serviceName: 'wifi',
            username: 'Campus_TIET_Secure_5G',
            password: 'W!fi#ThaparHostel2026',
            url: '',
            category: 'Personal',
            notes: 'Hostel High-Speed Wi-Fi',
            favorite: true,
            createdAt: Date.now() - 86400000 * 3,
            lastModifiedAt: Date.now() - 86400000 * 3
        },
        {
            id: '5',
            serviceName: 'Thapar Webkiosk',
            username: '1024170067',
            password: 'Wk$2026!ThaparPortal#9',
            url: 'https://webkiosk.thapar.edu',
            category: 'Academic',
            notes: 'Semester 5 Course Registration Portal',
            favorite: true,
            createdAt: Date.now() - 86400000 * 2,
            lastModifiedAt: Date.now() - 86400000 * 2
        },
        {
            id: '6',
            serviceName: 'Thapar Google Workspace',
            username: 'rahul@thapar.edu',
            password: 'Google#Thapar2026!Key',
            url: 'https://accounts.google.com',
            category: 'Academic',
            notes: 'Student Institutional Email',
            favorite: false,
            createdAt: Date.now() - 86400000 * 2,
            lastModifiedAt: Date.now() - 86400000 * 2
        },
        {
            id: '7',
            serviceName: 'SBI NetBanking',
            username: 'rahul_sbi',
            password: 'Sbi#2026SecureBanking$',
            url: 'https://onlinesbi.sbi',
            category: 'Finance',
            notes: 'Primary Bank Savings Account',
            favorite: false,
            createdAt: Date.now() - 86400000 * 1,
            lastModifiedAt: Date.now() - 86400000 * 1
        }
    ]
};

function seedVault() {
    const salt = crypto.randomBytes(16);
    const iv = crypto.randomBytes(12);

    const derivedKey = crypto.pbkdf2Sync(
        MASTER_PASSWORD,
        salt,
        DEFAULT_ITERATIONS,
        32,
        'sha256'
    );

    const cipher = crypto.createCipheriv('aes-256-gcm', derivedKey, iv, { authTagLength: 16 });
    const plaintext = JSON.stringify(SEED_DATA);
    const ciphertext = Buffer.concat([cipher.update(plaintext, 'utf8'), cipher.final()]);
    const authTag = cipher.getAuthTag();

    const ciphertextWithTag = Buffer.concat([ciphertext, authTag]);

    const header = Buffer.alloc(42);
    header.write('SVLT', 0, 4, 'ascii');
    header.writeUInt16BE(1, 4);
    header.writeUInt32BE(DEFAULT_ITERATIONS, 6);
    salt.copy(header, 10, 0, 16);
    iv.copy(header, 26, 0, 12);
    header.writeUInt32BE(ciphertextWithTag.length, 38);

    const vaultBuffer = Buffer.concat([header, ciphertextWithTag]);
    fs.writeFileSync(VAULT_FILE, vaultBuffer);

    console.log(`Seeded vault.dat successfully! Total size: ${vaultBuffer.length} bytes`);
}

seedVault();
