import os
from PIL import Image, ImageDraw, ImageFont

FONTS_DIR = r"C:\Windows\Fonts"
FONT_UI = os.path.join(FONTS_DIR, "segoeui.ttf")
FONT_UI_BOLD = os.path.join(FONTS_DIR, "segoeuib.ttf")
FONT_SERIF = os.path.join(FONTS_DIR, "times.ttf")
FONT_SERIF_BOLD = os.path.join(FONTS_DIR, "timesbd.ttf")

def get_f(path, size):
    try:
        return ImageFont.truetype(path, size)
    except:
        return ImageFont.load_default()

# ==========================================================
# 1. FORMAL ENTERPRISE ARCHITECTURE DIAGRAM
# ==========================================================
def draw_architecture():
    w, h = 1200, 780
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Title Banner
    draw.text((w//2, 35), "SecureVault: Multi-Tier System Architecture", font=get_f(FONT_SERIF_BOLD, 20), fill="#1E293B", anchor="mm")
    draw.text((w//2, 62), "Zero-Knowledge Cryptographic Containment & Storage Pipeline", font=get_f(FONT_SERIF, 13), fill="#64748B", anchor="mm")
    draw.line([60, 85, w - 60, 85], fill="#CBD5E1", width=1)

    # Tiers definition: (Title, Y, Height, Components: [(title, desc, x, width)])
    tiers = [
        ("Presentation Layer (Client Interface)", 110, 115, "#F8FAFC", [
            ("Console CLI Interface", "System.console().readPassword() | Table View", 100, 480),
            ("Desktop GUI Application", "Swing / FlatLaf View | Real-time Search & Filter", 620, 480)
        ]),
        ("Service & Business Logic Layer", 265, 125, "#F8FAFC", [
            ("VaultManager (Orchestrator)", "Session state, CRUD coordination, in-memory aggregate", 100, 310),
            ("PasswordGenerator (CSPRNG)", "SecureRandom character pool generation", 445, 310),
            ("StrengthAnalyzer (Entropy)", "Shannon entropy calculation (H = L * log2(R))", 790, 310)
        ]),
        ("Cryptographic Engine Layer (JCA / JCE)", 430, 130, "#F8FAFC", [
            ("PBKDF2 Key Derivation", "HMAC-SHA256 | 600,000 Iterations | 128-bit Salt", 100, 480),
            ("AES-256-GCM Authenticated Cipher", "Confidentiality + 128-bit Integrity Tag (AEAD)", 620, 480)
        ]),
        ("Persistence & Physical Storage Layer", 600, 120, "#F8FAFC", [
            ("FileStorageHandler (Atomic I/O)", "Two-Phase Commit: Temp Swap (.tmp) + Atomic Move", 100, 480),
            ("Encrypted Container (vault.dat)", "Binary format: SVLT header, Salt, IV, Ciphertext + Tag", 620, 480)
        ])
    ]

    for t_title, ty, th, t_bg, comps in tiers:
        # Tier boundary
        draw.rectangle([60, ty, w - 60, ty + th], outline="#475569", width=2, fill=t_bg)
        # Tier tag
        draw.rectangle([60, ty, 60 + len(t_title)*9 + 30, ty + 24], fill="#1E293B")
        draw.text((70, ty + 12), t_title, font=get_f(FONT_UI_BOLD, 11), fill="#FFFFFF", anchor="lm")

        # Inner components
        for c_name, c_desc, cx, cw in comps:
            draw.rectangle([cx, ty + 35, cx + cw, ty + th - 15], outline="#94A3B8", width=1, fill="#FFFFFF")
            draw.text((cx + 15, ty + 54), c_name, font=get_f(FONT_UI_BOLD, 12), fill="#0F172A", anchor="lm")
            draw.text((cx + 15, ty + 78), c_desc, font=get_f(FONT_UI, 10), fill="#475569", anchor="lm")

    # Clean vertical connector arrows between tiers
    def draw_down_arrow(x, y1, y2, label=""):
        draw.line([x, y1, x, y2], fill="#334155", width=2)
        draw.polygon([(x - 5, y2 - 8), (x + 5, y2 - 8), (x, y2)], fill="#334155")
        if label:
            draw.text((x + 8, (y1 + y2)//2), label, font=get_f(FONT_UI, 9.5), fill="#475569", anchor="lm")

    def draw_updown_arrow(x, y1, y2):
        draw.line([x, y1, x, y2], fill="#334155", width=2)
        draw.polygon([(x - 4, y1 + 6), (x + 4, y1 + 6), (x, y1)], fill="#334155")
        draw.polygon([(x - 4, y2 - 6), (x + 4, y2 - 6), (x, y2)], fill="#334155")

    draw_updown_arrow(340, 225, 265)
    draw_updown_arrow(860, 225, 265)
    draw_updown_arrow(250, 390, 430)
    draw_updown_arrow(860, 390, 430)
    draw_updown_arrow(340, 560, 600)
    draw_updown_arrow(860, 560, 600)

    img.save("diagram_architecture.png", dpi=(300, 300))
    print("Saved clean diagram_architecture.png")

# ==========================================================
# 2. FORMAL UML USE CASE DIAGRAM
# ==========================================================
def draw_usecase():
    w, h = 1100, 720
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Title
    draw.text((w//2, 30), "UML Use Case Diagram: SecureVault System Boundary", font=get_f(FONT_SERIF_BOLD, 18), fill="#1E293B", anchor="mm")
    draw.line([60, 55, w - 60, 55], fill="#CBD5E1", width=1)

    # Actor: Authenticated User (Left side)
    ax, ay = 140, 350
    # Head
    draw.ellipse([ax - 18, ay - 60, ax + 18, ay - 24], outline="#0F172A", width=2)
    # Body
    draw.line([ax, ay - 24, ax, ay + 20], fill="#0F172A", width=2)
    # Arms
    draw.line([ax - 32, ay - 8, ax + 32, ay - 8], fill="#0F172A", width=2)
    # Legs
    draw.line([ax, ay + 20, ax - 24, ay + 65], fill="#0F172A", width=2)
    draw.line([ax, ay + 20, ax + 24, ay + 65], fill="#0F172A", width=2)
    # Label
    draw.text((ax, ay + 80), "Authenticated User", font=get_f(FONT_UI_BOLD, 12), fill="#0F172A", anchor="mm")
    draw.text((ax, ay + 96), "(Vault Owner)", font=get_f(FONT_UI, 11), fill="#475569", anchor="mm")

    # System Boundary Box
    bx1, by1, bx2, by2 = 320, 80, 1020, 680
    draw.rectangle([bx1, by1, bx2, by2], outline="#0F172A", width=2, fill="#FAFAFA")
    # Tag
    draw.rectangle([bx1, by1, bx1 + 220, by1 + 28], fill="#0F172A")
    draw.text((bx1 + 10, by1 + 14), "System: SecureVault Boundary", font=get_f(FONT_UI_BOLD, 11), fill="#FFFFFF", anchor="lm")

    # Use cases
    use_cases = [
        ("UC-1: Initialize New Vault Container", 130),
        ("UC-2: Unlock Vault with Master Password", 195),
        ("UC-3: Add New Account Credential", 260),
        ("UC-4: Search & Filter Credentials", 325),
        ("UC-5: View / Unmask Secret Password", 390),
        ("UC-6: Update Existing Credential", 455),
        ("UC-7: Delete Account Record", 520),
        ("UC-8: Generate CSPRNG Password & Entropy", 585),
        ("UC-9: Lock Vault & Atomic Disk Flush", 645)
    ]

    cx = (bx1 + bx2) // 2
    for uc_text, uy in use_cases:
        ew, eh = 360, 42
        # Ellipse
        draw.ellipse([cx - ew//2, uy - eh//2, cx + ew//2, uy + eh//2], outline="#1E293B", width=2, fill="#FFFFFF")
        draw.text((cx, uy), uc_text, font=get_f(FONT_UI, 11), fill="#0F172A", anchor="mm")
        # Line from actor to use case
        draw.line([ax + 35, ay - 8, cx - ew//2, uy], fill="#64748B", width=1)

    img.save("diagram_usecase.png", dpi=(300, 300))
    print("Saved clean diagram_usecase.png")

# ==========================================================
# 3. FORMAL UML CLASS DIAGRAM (Standard 3-Compartment)
# ==========================================================
def draw_class_diagram():
    w, h = 1200, 860
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Title
    draw.text((w//2, 30), "UML Class Diagram: Core Domain & Cryptographic Entities", font=get_f(FONT_SERIF_BOLD, 18), fill="#1E293B", anchor="mm")
    draw.line([60, 55, w - 60, 55], fill="#CBD5E1", width=1)

    def draw_class_box(x, y, cw, name, attrs, methods):
        line_h = 18
        h_title = 32
        h_attrs = len(attrs) * line_h + 16
        h_meths = len(methods) * line_h + 16
        total_h = h_title + h_attrs + h_meths

        # Outer border
        draw.rectangle([x, y, x + cw, y + total_h], outline="#0F172A", width=2, fill="#FFFFFF")
        # Title bar
        draw.rectangle([x, y, x + cw, y + h_title], fill="#F1F5F9")
        draw.line([x, y + h_title, x + cw, y + h_title], fill="#0F172A", width=2)
        draw.text((x + cw//2, y + h_title//2), name, font=get_f(FONT_UI_BOLD, 12), fill="#0F172A", anchor="mm")

        # Attributes
        curr_y = y + h_title + 10
        for attr in attrs:
            draw.text((x + 10, curr_y), attr, font=get_f(FONT_UI, 10), fill="#1E293B")
            curr_y += line_h

        # Divider
        div_y = y + h_title + h_attrs
        draw.line([x, div_y, x + cw, div_y], fill="#0F172A", width=1)

        # Methods
        curr_y = div_y + 10
        for meth in methods:
            draw.text((x + 10, curr_y), meth, font=get_f(FONT_UI, 10), fill="#1E293B")
            curr_y += line_h

        return total_h

    # Class 1: AccountRecord
    draw_class_box(60, 85, 330, "AccountRecord", [
        "- id: String",
        "- serviceName: String",
        "- username: String",
        "- password: char[]",
        "- url: String",
        "- category: String",
        "- createdAt: long",
        "- lastModifiedAt: long"
    ], [
        "+ getId(): String",
        "+ getServiceName(): String",
        "+ getPassword(): char[]",
        "+ clearPassword(): void",
        "+ updateDetails(...): void"
    ])

    # Class 2: Vault
    draw_class_box(440, 85, 340, "Vault", [
        "- records: List<AccountRecord>",
        "- lastModifiedTimestamp: long",
        "- formatVersion: int"
    ], [
        "+ addRecord(record: AccountRecord): void",
        "+ removeRecord(id: String): boolean",
        "+ findRecords(query: String): List<AccountRecord>",
        "+ getAllRecords(): List<AccountRecord>",
        "+ clearAll(): void"
    ])

    # Class 3: VaultManager
    draw_class_box(830, 85, 320, "VaultManager", [
        "- currentVault: Vault",
        "- cryptoEngine: CryptoEngine",
        "- storageHandler: FileStorageHandler",
        "- activeSessionKey: SecretKey"
    ], [
        "+ initializeNewVault(pwd: char[]): void",
        "+ unlockVault(pwd: char[]): boolean",
        "+ saveAndLock(): void",
        "+ getVault(): Vault"
    ])

    # Class 4: CryptoEngine
    draw_class_box(60, 480, 360, "CryptoEngine", [
        "- SALT_LENGTH_BYTES: int = 16",
        "- IV_LENGTH_BYTES: int = 12",
        "- TAG_LENGTH_BITS: int = 128",
        "- PBKDF2_ITERATIONS: int = 600000",
        "- KEY_LENGTH_BITS: int = 256"
    ], [
        "+ deriveKey(pwd: char[], salt: byte[]): SecretKey",
        "+ encrypt(data: byte[], key: SecretKey, iv: byte[]): byte[]",
        "+ decrypt(cipher: byte[], key: SecretKey, iv: byte[]): byte[]",
        "+ generateSalt(): byte[]",
        "+ generateIv(): byte[]",
        "+ wipeMemory(chars: char[]): void"
    ])

    # Class 5: FileStorageHandler
    draw_class_box(460, 480, 340, "FileStorageHandler", [
        "- vaultFile: File",
        "- MAGIC_HEADER: byte[] = 'SVLT'",
        "- FORMAT_VERSION: short = 0x0001"
    ], [
        "+ saveVault(s: byte[], iv: byte[], c: byte[]): void",
        "+ loadVault(): EncryptedPayload",
        "+ vaultExists(): boolean",
        "+ executeAtomicSwap(tmp: File): void"
    ])

    # Class 6: PasswordGenerator
    draw_class_box(840, 480, 310, "PasswordGenerator", [
        "- random: SecureRandom",
        "- UPPER: String",
        "- LOWER: String",
        "- DIGITS: String",
        "- SYMBOLS: String"
    ], [
        "+ generate(len: int, ...): String",
        "+ calculateEntropy(pwd: String): double"
    ])

    # Connectors & Associations (Composition, Aggregation, Usage)
    # Composition from Vault to AccountRecord (Diamond at Vault)
    draw.polygon([(440, 180), (430, 175), (420, 180), (430, 185)], fill="#0F172A")
    draw.line([(420, 180), (390, 180)], fill="#0F172A", width=2)
    draw.text((405, 165), "1..*", font=get_f(FONT_UI, 10), fill="#0F172A")

    # Dependency from VaultManager to Vault
    draw.line([(830, 180), (780, 180)], fill="#0F172A", width=2)
    draw.polygon([(780, 180), (788, 175), (788, 185)], fill="#0F172A")

    # Connectors downward
    draw.line([(240, 385), (240, 480)], fill="#0F172A", width=2)
    draw.line([(630, 360), (630, 480)], fill="#0F172A", width=2)
    draw.line([(990, 360), (990, 480)], fill="#0F172A", width=2)

    img.save("diagram_class.png", dpi=(300, 300))
    print("Saved clean diagram_class.png")

# ==========================================================
# 4. FORMAL UML ACTIVITY DIAGRAM
# ==========================================================
def draw_activity_diagram():
    w, h = 900, 1100
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Title
    draw.text((w//2, 30), "UML Activity Diagram: Decryption, Execution, and Atomic Save Flow", font=get_f(FONT_SERIF_BOLD, 18), fill="#1E293B", anchor="mm")
    draw.line([60, 55, w - 60, 55], fill="#CBD5E1", width=1)

    cx = w // 2

    # Initial Node (Filled circle)
    draw.ellipse([cx - 14, 75, cx + 14, 103], fill="#0F172A")
    draw.text((cx, 62), "Start", font=get_f(FONT_UI_BOLD, 10), fill="#0F172A", anchor="mm")

    steps = [
        (103, 140, "Check if vault container (vault.dat) exists on disk"),
        (140, 215, "Read Magic Header (0x53564C54), Salt (16B), and IV (12B)"),
        (215, 290, "Prompt User for Master Password (captured as char[])"),
        (290, 365, "Derive 256-bit AES Key via PBKDF2 (600,000 iterations)"),
        (365, 440, "Initialize AES-256-GCM Cipher and Attempt Decryption")
    ]

    for y1, y2, text in steps:
        # Arrow down
        draw.line([cx, y1, cx, y2], fill="#0F172A", width=2)
        draw.polygon([(cx - 4, y2 - 6), (cx + 4, y2 - 6), (cx, y2)], fill="#0F172A")
        # Action box
        draw.rounded_rectangle([cx - 240, y2, cx + 240, y2 + 42], radius=8, outline="#0F172A", width=2, fill="#F8FAFC")
        draw.text((cx, y2 + 21), text, font=get_f(FONT_UI, 11), fill="#0F172A", anchor="mm")

    # Decision Diamond at Y = 530
    dy = 530
    draw.line([cx, 482, cx, dy], fill="#0F172A", width=2)
    draw.polygon([(cx - 4, dy - 6), (cx + 4, dy - 6), (cx, dy)], fill="#0F172A")

    dw, dh = 110, 50
    draw.polygon([(cx, dy), (cx + dw, dy + dh//2), (cx, dy + dh), (cx - dw, dy + dh//2)], outline="#0F172A", fill="#FFFFFF")
    draw.text((cx, dy + dh//2 - 7), "Auth Tag", font=get_f(FONT_UI_BOLD, 10.5), fill="#0F172A", anchor="mm")
    draw.text((cx, dy + dh//2 + 7), "Valid?", font=get_f(FONT_UI_BOLD, 10.5), fill="#0F172A", anchor="mm")

    # Branch 1: Invalid (Right side)
    draw.line([cx + dw, dy + dh//2, cx + 270, dy + dh//2], fill="#DC2626", width=2)
    draw.polygon([(cx + 270, dy + dh//2), (cx + 264, dy + dh//2 - 4), (cx + 264, dy + dh//2 + 4)], fill="#DC2626")
    draw.text((cx + dw + 20, dy + dh//2 - 12), "[Tag Mismatch / Corrupted]", font=get_f(FONT_UI_BOLD, 10), fill="#DC2626")

    # Error box
    draw.rounded_rectangle([cx + 170, dy + 70, cx + 370, dy + 120], radius=6, outline="#DC2626", width=2, fill="#FEF2F2")
    draw.text((cx + 270, dy + 87), "Throw InvalidPasswordException", font=get_f(FONT_UI_BOLD, 10), fill="#991B1B", anchor="mm")
    draw.text((cx + 270, dy + 103), "Zeroize Ephemeral Keys & Abort", font=get_f(FONT_UI, 9.5), fill="#991B1B", anchor="mm")
    # Error final node
    draw.line([cx + 270, dy + 120, cx + 270, dy + 160], fill="#DC2626", width=2)
    draw.ellipse([cx + 258, dy + 160, cx + 282, dy + 184], outline="#DC2626", width=2)
    draw.ellipse([cx + 263, dy + 165, cx + 277, dy + 179], fill="#DC2626")

    # Branch 2: Valid (Down)
    draw.line([cx, dy + dh, cx, dy + dh + 40], fill="#16A34A", width=2)
    draw.polygon([(cx - 4, dy + dh + 34), (cx + 4, dy + dh + 34), (cx, dy + dh + 40)], fill="#16A34A")
    draw.text((cx + 8, dy + dh + 18), "[Authentication Succeeded]", font=get_f(FONT_UI_BOLD, 10), fill="#15803D")

    # Subsequent steps
    post_steps = [
        (dy + dh + 40, "Deserialize JSON/Binary into In-Memory Vault Entity"),
        (dy + dh + 115, "Display Interactive Dashboard: CRUD, Search, Password Generator"),
        (dy + dh + 190, "On Modification: Serialize State & Generate Fresh 96-bit IV"),
        (dy + dh + 265, "Encrypt with Active Session Key & Compute 128-bit Auth Tag"),
        (dy + dh + 340, "Write to Temporary File (vault.dat.tmp) & Perform Atomic Swap"),
        (dy + dh + 415, "Zeroize Ephemeral Keys & Close Vault Session")
    ]

    prev_y = dy + dh + 40
    for y_pos, text in post_steps:
        draw.rounded_rectangle([cx - 240, y_pos, cx + 240, y_pos + 42], radius=8, outline="#0F172A", width=2, fill="#F8FAFC")
        draw.text((cx, y_pos + 21), text, font=get_f(FONT_UI, 11), fill="#0F172A", anchor="mm")
        if y_pos > dy + dh + 40:
            draw.line([cx, prev_y + 42, cx, y_pos], fill="#0F172A", width=2)
            draw.polygon([(cx - 4, y_pos - 6), (cx + 4, y_pos - 6), (cx, y_pos)], fill="#0F172A")
        prev_y = y_pos

    # Final Node (Bullseye)
    final_y = prev_y + 42 + 35
    draw.line([cx, prev_y + 42, cx, final_y], fill="#0F172A", width=2)
    draw.polygon([(cx - 4, final_y - 6), (cx + 4, final_y - 6), (cx, final_y)], fill="#0F172A")
    draw.ellipse([cx - 15, final_y, cx + 15, final_y + 30], outline="#0F172A", width=2)
    draw.ellipse([cx - 9, final_y + 6, cx + 9, final_y + 24], fill="#0F172A")
    draw.text((cx, final_y + 42), "End Session", font=get_f(FONT_UI_BOLD, 10), fill="#0F172A", anchor="mm")

    img.save("diagram_activity.png", dpi=(300, 300))
    print("Saved clean diagram_activity.png")

if __name__ == '__main__':
    draw_architecture()
    draw_usecase()
    draw_class_diagram()
    draw_activity_diagram()
