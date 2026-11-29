# 🛡️ SecureVault: File-Based Encrypted Password Manager

> **UCS553: Enterprise Web Application — Java Mini Project**  
> **Thapar Institute of Engineering & Technology (TIET), Patiala**  
> **Academic Session:** November 2026  

---

## 👥 Project Team & Academic Guidance

* **Faculty Guide:** **Divij Mishra**, Assistant Professor
* **Department:** Computer Science & Engineering Department, TIET Patiala
* **Authors / Student Contributors:**
  * **Rahul Singh** — Roll No: `1024170067`
  * **Krrish Dhaneja** — Roll No: `1024170080`
  * **Rhythmpreet Singh** — Roll No: `1024170301`

---

## 📖 Executive Summary

**SecureVault** is an enterprise-grade, zero-knowledge, file-based encrypted password manager developed in **pure native Java (JDK 21 / Swing)** with **zero external third-party library dependencies**. 

Unlike conventional client-server password managers that expose credentials to database injection attacks or cloud breaches, SecureVault operates on a **decentralized, serverless cryptographic file model**. All credentials persist inside an authenticated binary container (`vault.dat`) adhering to our custom 42-byte `SVLT` header specification, protected by **AES-256-GCM** authenticated encryption and **PBKDF2-HMAC-SHA256** key stretching (600,000 iterations).

The desktop user interface is designed with an **Apple macOS obsidian dark design system** paired with **60 FPS kinetic micro-animations** inspired by high-performance motorsport telemetry (Lando Norris style), featuring live Shannon entropy analysis, CSPRNG key synthesis, and interactive cryptographic tamper verification.

---

## 🚀 Key Features

* **Zero-Knowledge Architecture:** Plaintext credentials exist exclusively in volatile RAM during an authenticated session; sensitive memory is aggressively wiped using mutable `char[]` zeroization (`Arrays.fill(pwd, '\0')`).
* **PBKDF2-HMAC-SHA256 Key Derivation:** Enforces 600,000 computation rounds with a 16-byte cryptographically secure salt, providing robust resistance against GPU-accelerated dictionary and rainbow table attacks (NIST SP 800-132 compliant).
* **AES-256-GCM Authenticated Encryption (AEAD):** Provides both confidentiality (256-bit AES) and data authenticity via a 128-bit Galois/Counter Mode authentication tag, strictly preventing bit-flipping and ciphertext modification attacks (NIST SP 800-38D).
* **Two-Phase Atomic Commit Protocol:** File updates stage to `vault.dat.tmp` before performing an OS-level atomic rename (`StandardCopyOption.ATOMIC_MOVE`), eliminating database corruption risks during unexpected power termination.
* **Apple-Themed Telemetry Interface:** Frosted glassmorphism, sub-pixel specular borders, pulsing security radar beacons, and custom-painted Swing components.
* **Real-Time Shannon Entropy Engine:** Computes information-theoretic entropy in bits ($H = L \times \log_2(R)$) with live progress bar feedback.
* **CSPRNG Key Synthesizer:** Configurable length (8 to 64 chars) and character pool toggles driven by `java.security.SecureRandom`.
* **Live Viva Demonstration Tool:** Integrated bit-tampering simulator allowing evaluators to deliberately flip a ciphertext bit on disk and observe immediate `javax.crypto.AEADBadTagException` rejection.

---

## 🗂️ Binary Container Specification (`vault.dat`)

The encrypted file uses a rigid 42-byte binary header followed by authenticated payload:

```
+---------------+---------------+-------------------+------------------+-----------------+-----------------------+-------------------------+
| Magic (4B)    | Version (2B)  | Iterations (4B)   | Salt (16B)       | Nonce / IV (12B)| Cipher Length (4B)    | Ciphertext + Tag (Var)  |
| 0x53 56 4C 54 | 0x00 0x01     | 600,000 (Big-End) | CSPRNG 128-bit   | 96-bit GCM IV   | Length in bytes       | AES-256-GCM + 16B Tag   |
+---------------+---------------+-------------------+------------------+-----------------+-----------------------+-------------------------+
0x00            0x04            0x06                0x0A               0x1A              0x26                    0x2A                  EOF
```

---

## ⚡ How to Run

### Option A: One-Click Batch Launcher (Windows)
Double-click `run.bat` in the root folder. It will detect your installed Java runtime and launch the desktop application.

### Option B: Run Executable JAR
```bash
java -jar SecureVault.jar
```

### Option C: Compile from Source
```bash
# Compile all Java modules
javac -d bin $(find src -name "*.java")

# Run application
java -cp bin com.tiet.securevault.SecureVaultApp
```

* **Default Master Password:** `Thapar#2026!Vault`

---

## 📂 Project Structure

```
SecureVault_Java/
├── src/
│   └── com/tiet/securevault/
│       ├── SecureVaultApp.java          # Application Bootstrap & Main Entry
│       ├── model/
│       │   ├── AccountRecord.java       # Credential Entity Model
│       │   └── VaultData.java           # Zero-dependency JSON Serializer & Collection
│       ├── crypto/
│       │   ├── CryptoEngine.java        # PBKDF2 (600k rounds) & AES-256-GCM AEAD
│       │   ├── PasswordGenerator.java   # CSPRNG SecureRandom Builder
│       │   └── EntropyCalculator.java   # Shannon Entropy Evaluator
│       ├── storage/
│       │   ├── FileStorageHandler.java  # 42-byte SVLT Binary I/O & Atomic Move
│       │   └── ModernTheme.java         # Apple Obsidian Design System & 60 FPS Engine
│       └── ui/
│           ├── LoginDialog.java         # Master Authentication & Radar Beacon
│           ├── DashboardFrame.java      # Telemetry Dashboard, JTable & Real-time Search
│           ├── AddEditDialog.java       # Credential Modal with Live Entropy Meter
│           ├── SecurityAuditDialog.java # Health Score & Reuse Vulnerability Auditor
│           └── TamperTestDialog.java    # Live AEAD Bit-Tamper Demo for Evaluators
├── SecureVault.jar                      # Standalone Precompiled Executable JAR
├── vault.dat                            # Active Encrypted Binary Container
├── run.bat                              # 1-Click Windows Batch Launcher
├── run.ps1                              # 1-Click PowerShell Launcher
├── UCS553_Mini_Project_Report_Password_Manager.docx # Complete Official Project Report
└── README.md
```

---

## 📄 Academic Documentation

The complete university mini-project report matching all TIET guidelines is included:
* **Report File:** [`UCS553_Mini_Project_Report_Password_Manager.docx`](UCS553_Mini_Project_Report_Password_Manager.docx)
* **Includes:** Formal System Architecture (Fig 2.1), 3-Compartment UML Class Diagram (Fig 2.2), Cryptographic Activity Flow (Fig 2.3), Database/Binary Schema, and Native Application Screenshots (Chapter 4).

---

## 📜 License & Academic Integrity
Developed for academic submission under course **UCS553: Enterprise Web Application** at Thapar Institute of Engineering & Technology. All rights reserved.
