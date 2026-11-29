import os
import subprocess

html_content = """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>SecureVault — Project Context & Handoff Plan</title>
<style>
  @page {
    size: A4;
    margin: 15mm 15mm 15mm 15mm;
  }
  body {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    color: #1e293b;
    line-height: 1.45;
    font-size: 9.5pt;
    margin: 0;
    padding: 0;
  }
  .header-card {
    background: linear-gradient(135deg, #4a0000 0%, #800000 50%, #991b1b 100%);
    color: white;
    padding: 20px 24px;
    border-radius: 8px;
    margin-bottom: 16px;
    box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
  }
  .header-title {
    font-size: 20pt;
    font-weight: 800;
    margin: 0 0 4px 0;
    letter-spacing: -0.5px;
  }
  .header-subtitle {
    font-size: 11pt;
    opacity: 0.92;
    margin: 0 0 14px 0;
    font-weight: 400;
  }
  .meta-grid {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px 16px;
    background: rgba(255, 255, 255, 0.12);
    padding: 10px 14px;
    border-radius: 6px;
    font-size: 8.5pt;
  }
  .meta-item strong {
    color: #fecaca;
  }
  h2 {
    color: #800000;
    font-size: 12pt;
    border-bottom: 2px solid #e2e8f0;
    padding-bottom: 4px;
    margin-top: 18px;
    margin-bottom: 8px;
    page-break-after: avoid;
  }
  h3 {
    color: #1e293b;
    font-size: 10pt;
    margin-top: 12px;
    margin-bottom: 6px;
    page-break-after: avoid;
  }
  p {
    margin: 0 0 6px 0;
    text-align: justify;
  }
  table {
    width: 100%;
    border-collapse: collapse;
    margin: 8px 0 12px 0;
    font-size: 8.2pt;
    page-break-inside: avoid;
  }
  th {
    background-color: #800000;
    color: white;
    font-weight: 600;
    text-align: left;
    padding: 6px 8px;
    border: 1px solid #6b0000;
  }
  td {
    padding: 5px 8px;
    border: 1px solid #cbd5e1;
    vertical-align: top;
  }
  tr:nth-child(even) td {
    background-color: #f8fafc;
  }
  .badge {
    display: inline-block;
    padding: 2px 6px;
    font-size: 7pt;
    font-weight: 700;
    border-radius: 4px;
    text-transform: uppercase;
  }
  .badge-maroon { background: #fee2e2; color: #991b1b; }
  .badge-blue { background: #dbeafe; color: #1e40af; }
  .badge-green { background: #dcfce7; color: #166534; }
  .badge-purple { background: #f3e8ff; color: #6b21a8; }
  
  .code-block {
    background-color: #0f172a;
    color: #e2e8f0;
    font-family: "Consolas", "Courier New", monospace;
    font-size: 7.8pt;
    padding: 8px 12px;
    border-radius: 6px;
    margin: 6px 0 10px 0;
    white-space: pre-wrap;
    line-height: 1.35;
    page-break-inside: avoid;
  }
  .card-box {
    background: #f8fafc;
    border: 1px solid #e2e8f0;
    border-left: 4px solid #800000;
    padding: 8px 12px;
    margin: 8px 0;
    border-radius: 0 6px 6px 0;
    font-size: 8.8pt;
    page-break-inside: avoid;
  }
  .roadmap-step {
    background: #ffffff;
    border: 1px solid #e2e8f0;
    border-radius: 6px;
    padding: 9px 12px;
    margin-bottom: 8px;
    box-shadow: 0 1px 3px rgba(0,0,0,0.03);
    page-break-inside: avoid;
  }
  .roadmap-step h4 {
    margin: 0 0 3px 0;
    color: #800000;
    font-size: 9.5pt;
    display: flex;
    justify-content: space-between;
  }
  .roadmap-step p {
    font-size: 8.5pt;
    color: #475569;
    margin-bottom: 3px;
  }
  .roadmap-step ul {
    margin: 2px 0 0 16px;
    padding: 0;
    font-size: 8.2pt;
    color: #334155;
  }
  .footer {
    text-align: center;
    font-size: 7.5pt;
    color: #94a3b8;
    margin-top: 16px;
    border-top: 1px solid #e2e8f0;
    padding-top: 6px;
  }
  .page-break {
    page-break-before: always;
  }
</style>
</head>
<body>

<div class="header-card">
  <div class="header-title">SecureVault — Project Context & Handoff Plan</div>
  <div class="header-subtitle">File-Based Encrypted Password Manager with Zero External Dependencies</div>
  <div class="meta-grid">
    <div class="meta-item"><strong>Course:</strong> UCS553 Enterprise Web Application (Mini Project)</div>
    <div class="meta-item"><strong>Institution:</strong> Thapar Institute of Eng. & Tech., Patiala</div>
    <div class="meta-item"><strong>Team:</strong> Rahul Singh (1024170067), Krrish Dhaneja (1024170080), Rhythmpreet Singh (1024170301)</div>
    <div class="meta-item"><strong>Guide:</strong> Divij Mishra, Assistant Professor</div>
  </div>
</div>

<h2>1. Executive Summary & Core Engineering Philosophy</h2>
<p>
SecureVault is an enterprise-grade password management application engineered specifically with <strong>zero external runtime dependencies</strong>. The core desktop client is implemented in pure Java 17/21 utilizing only standard JDK security (<code>javax.crypto</code>, <code>java.security</code>) and GUI libraries (<code>javax.swing</code>). In parallel, an identical Web Crypto API client and Node.js REST backend (<code>server.js</code>) are provided to demonstrate cross-platform compatibility with the exact same binary cryptographic container.
</p>
<div class="card-box">
  <strong>Key Architecture Pillars:</strong> Authenticated Encryption with Associated Data (AEAD), non-recoverable master keys, zero reliance on external JARs, atomic persistence against power interruption, and proactive memory zeroization of sensitive plaintext credentials.
</div>

<h2>2. Cryptographic Architecture Specification</h2>
<p>
The application conforms strictly to NIST SP 800-132 (PBKDF2) and NIST SP 800-38D (AES-GCM):
</p>

<table>
  <thead>
    <tr>
      <th>Layer / Operation</th>
      <th>Cryptographic Standard</th>
      <th>Configuration Parameters</th>
      <th>Security Guarantee</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Key Derivation (KDF)</strong></td>
      <td>PBKDF2-HMAC-SHA256</td>
      <td>600,000 iterations, 16-byte CSPRNG salt, 256-bit output key</td>
      <td>Immunity against ASIC/GPU dictionary and brute-force attacks</td>
    </tr>
    <tr>
      <td><strong>Symmetric Cipher</strong></td>
      <td>AES-256-GCM (AEAD)</td>
      <td>256-bit key, 96-bit (12-byte) CSPRNG IV per save</td>
      <td>Confidentiality + authenticated payload integrity</td>
    </tr>
    <tr>
      <td><strong>Integrity Verification</strong></td>
      <td>128-bit Authentication Tag</td>
      <td>Appended to ciphertext; verified before decrypt</td>
      <td>Detects 100% of bit-flip tamper attempts (AEADBadTagException)</td>
    </tr>
    <tr>
      <td><strong>Memory Hygiene</strong></td>
      <td>In-Memory Zeroization</td>
      <td><code>CryptoEngine.wipeMemory()</code> fills arrays with nulls</td>
      <td>Mitigates RAM dumping & cold-boot memory attacks</td>
    </tr>
    <tr>
      <td><strong>Durability & Atomicity</strong></td>
      <td>Two-Phase Atomic Commit</td>
      <td>Write to <code>.tmp</code> &rarr; <code>Files.move(..., ATOMIC_MOVE)</code></td>
      <td>Prevents file corruption or zero-byte wipes during crash/power loss</td>
    </tr>
  </tbody>
</table>

<h3>2.1 Binary Container Structure (<code>vault.dat</code> — 42-Byte Header)</h3>
<table>
  <thead>
    <tr>
      <th>Offset</th>
      <th>Field</th>
      <th>Size / Type</th>
      <th>Value / Semantics</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><code>0x00 - 0x03</code></td>
      <td>Magic Bytes</td>
      <td>4 bytes (ASCII)</td>
      <td><code>SVLT</code> (Hex: <code>0x53 0x56 0x4C 0x54</code>) — format identifier</td>
    </tr>
    <tr>
      <td><code>0x04 - 0x05</code></td>
      <td>Format Version</td>
      <td>2 bytes (Big-Endian short)</td>
      <td><code>0x0001</code> (Version 1)</td>
    </tr>
    <tr>
      <td><code>0x06 - 0x09</code></td>
      <td>PBKDF2 Rounds</td>
      <td>4 bytes (Big-Endian int)</td>
      <td><code>600,000</code> iterations</td>
    </tr>
    <tr>
      <td><code>0x0A - 0x19</code></td>
      <td>Salt</td>
      <td>16 bytes (Raw binary)</td>
      <td>CSPRNG-generated per vault file creation</td>
    </tr>
    <tr>
      <td><code>0x1A - 0x25</code></td>
      <td>Initialization Vector</td>
      <td>12 bytes (Raw binary)</td>
      <td>Fresh 96-bit CSPRNG IV generated on every single save</td>
    </tr>
    <tr>
      <td><code>0x26 - 0x29</code></td>
      <td>Payload Length</td>
      <td>4 bytes (Big-Endian int)</td>
      <td>Length of the encrypted ciphertext payload</td>
    </tr>
    <tr>
      <td><code>0x2A - End</code></td>
      <td>Encrypted Payload</td>
      <td>Variable</td>
      <td>AES-GCM Ciphertext + 16-byte Tag (UTF-8 JSON database)</td>
    </tr>
  </tbody>
</table>

<div class="page-break"></div>

<h2>3. Codebase Map & Module Directory</h2>
<div class="code-block">
d:\java_project_keystore\
├── src\com\tiet\securevault\
│   ├── SecureVaultApp.java          # Main bootstrap; sets DPI/Anti-Aliasing, initiates LoginDialog -> Dashboard
│   ├── crypto\
│   │   ├── CryptoEngine.java        # PBKDF2, AES-GCM cipher, SecureRandom, zeroize memory arrays
│   │   ├── EntropyCalculator.java   # Shannon entropy calculation (H = -Σ p log2 p) & strength rating
│   │   └── PasswordGenerator.java   # Policy-based CSPRNG password generation (uppercase, digits, symbols)
│   ├── model\
│   │   ├── AccountRecord.java       # Credential entity: id, service, username, password, url, category, notes, favorite
│   │   └── VaultData.java           # Aggregate root with custom zero-dependency JSON parser & serializer
│   ├── storage\
│   │   └── FileStorageHandler.java  # 42-byte binary header parser, unlockVault(), atomic saveVault()
│   └── ui\
│       ├── ModernTheme.java         # Dark palette (Thapar Maroon #800000, slate surfaces, round borders)
│       ├── LoginDialog.java         # Master password authentication, vault setup, biometric/PIN ready
│       ├── DashboardFrame.java      # Primary table view, search filters, category filters, copy credentials
│       ├── AddEditDialog.java       # Modal editor with real-time entropy bar & embedded generator
│       ├── SecurityAuditDialog.java # Vault health overview: weak passwords, reuse detection, average entropy
│       └── TamperTestDialog.java    # Interactive bit-flipping simulator demonstrating AEADBadTagException
│
├── SecureVault.jar                  # Compiled standalone runnable desktop jar
├── run.bat / run.ps1                # Auto-detecting Java 17/21 runtime launcher scripts
├── server.js                        # Node.js REST & static server exposing /api/vault/* endpoints
├── app.html / public/index.html     # Web Crypto API SPA companion matching Java vault.dat binary format
└── UCS553_Mini_Project_Report...docx # Academic project report (35+ pages, diagrams, test logs)
</div>

<h2>4. How to Run and Verify the System</h2>
<table>
  <thead>
    <tr>
      <th>Environment</th>
      <th>Command / Script</th>
      <th>Key Ports / Execution Target</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Java Desktop App</strong></td>
      <td><code>run.bat</code> or <code>java -jar SecureVault.jar</code></td>
      <td>Launches Swing Desktop GUI on native OS display</td>
    </tr>
    <tr>
      <td><strong>Recompile from Source</strong></td>
      <td><code>javac -d bin -sourcepath src src/com/tiet/securevault/SecureVaultApp.java</code></td>
      <td>Rebuilds all classes in <code>bin/</code></td>
    </tr>
    <tr>
      <td><strong>Web Companion Server</strong></td>
      <td><code>node server.js</code></td>
      <td>Runs HTTP server at <code>http://localhost:3000</code></td>
    </tr>
  </tbody>
</table>

<h2>5. Incoming Agent Action Plan: Next Development Steps</h2>
<p>
The incoming agent should proceed with the following modular upgrades in order of priority:
</p>

<div class="roadmap-step">
  <h4><span>Step 1: TOTP (Two-Factor Authenticator) Engine</span> <span class="badge badge-maroon">P0 &bull; Security</span></h4>
  <p>Implement RFC 6238 Time-Based One-Time Password generation directly within the desktop vault.</p>
  <ul>
    <li>Add <code>totpSecret</code> field to <code>AccountRecord.java</code> and update <code>VaultData.java</code> JSON serializer.</li>
    <li>Create <code>com.tiet.securevault.crypto.TotpEngine.java</code> implementing HMAC-SHA1 step counters (30-second window, 6-digit output).</li>
    <li>Add live countdown indicator and one-click copy button on <code>DashboardFrame.java</code>.</li>
  </ul>
</div>

<div class="roadmap-step">
  <h4><span>Step 2: Auto-Lock Idle Timer & Security Session Lifespan</span> <span class="badge badge-blue">P0 &bull; Hygiene</span></h4>
  <p>Prevent unauthorized physical access by auto-locking the application after inactivity.</p>
  <ul>
    <li>Attach a global AWT <code>Toolkit.getDefaultToolkit().addAWTEventListener(...)</code> to track mouse and keyboard events.</li>
    <li>Configure customizable timeout (e.g. 5, 10, or 15 minutes); upon trigger, zeroize keys in <code>VaultSession</code>, hide <code>DashboardFrame</code>, and reopen <code>LoginDialog</code>.</li>
  </ul>
</div>

<div class="roadmap-step">
  <h4><span>Step 3: Master Password Change & Key Re-encryption Flow</span> <span class="badge badge-green">P1 &bull; Core Feature</span></h4>
  <p>Allow users to rotate their master password securely without data export.</p>
  <ul>
    <li>Create a "Change Master Password" dialog requiring confirmation of old password + new password twice.</li>
    <li>Derive a new 256-bit AES key with a fresh 16-byte salt; re-encrypt <code>VaultData</code> and atomically rewrite <code>vault.dat</code>.</li>
  </ul>
</div>

<div class="roadmap-step">
  <h4><span>Step 4: Standard CSV & JSON Import / Export Engine</span> <span class="badge badge-purple">P1 &bull; Interoperability</span></h4>
  <p>Facilitate seamless data migration to and from standard password managers.</p>
  <ul>
    <li>Implement Bitwarden & 1Password compatible CSV import and export with field mapping dialog.</li>
    <li>Provide password-protected encrypted export options to prevent plaintext credential exposure on disk.</li>
  </ul>
</div>

<div class="roadmap-step">
  <h4><span>Step 5: Multi-Vault Profiles & Cloud Sync Adapter</span> <span class="badge badge-blue">P2 &bull; Expansion</span></h4>
  <p>Support multiple separated vaults (e.g. Personal vs Work) and optional encrypted WebDAV sync.</p>
  <ul>
    <li>Add <code>File &rarr; New Vault / Open Vault / Recent Vaults</code> menu actions.</li>
    <li>Create an abstract <code>SyncProvider</code> interface with WebDAV and local file sync implementations.</li>
  </ul>
</div>

<div class="footer">
  SecureVault Mini-Project Context Document &bull; UCS553 Enterprise Web Application &bull; Thapar Institute of Engineering & Technology
</div>

</body>
</html>
"""

html_path = os.path.abspath("handoff_plan.html")
pdf_path = os.path.abspath("SecureVault_Project_Context_and_Roadmap.pdf")

with open(html_path, "w", encoding="utf-8") as f:
    f.write(html_content)

print(f"Wrote HTML to {html_path}")

edge_path = r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"
if not os.path.exists(edge_path):
    edge_path = r"C:\Program Files\Microsoft\Edge\Application\msedge.exe"

cmd = [
    edge_path,
    "--headless",
    "--disable-gpu",
    "--run-all-compositor-stages-before-draw",
    f"--print-to-pdf={pdf_path}",
    f"file:///{html_path.replace(os.sep, '/')}"
]

print("Executing Edge print-to-pdf...")
res = subprocess.run(cmd, capture_output=True, text=True)
if res.returncode == 0:
    print(f"Successfully generated PDF: {pdf_path}")
    print(f"File size: {os.path.getsize(pdf_path)} bytes")
else:
    print(f"Edge error: {res.stderr}")
