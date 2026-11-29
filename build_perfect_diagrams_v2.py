import os
from PIL import Image, ImageDraw, ImageFont

FONTS_DIR = r"C:\Windows\Fonts"
FONT_UI = os.path.join(FONTS_DIR, "segoeui.ttf")
FONT_UI_BOLD = os.path.join(FONTS_DIR, "segoeuib.ttf")
FONT_SERIF = os.path.join(FONTS_DIR, "times.ttf")
FONT_SERIF_BOLD = os.path.join(FONTS_DIR, "timesbd.ttf")
FONT_MONO = os.path.join(FONTS_DIR, "consola.ttf")

def get_font(path, size):
    try:
        return ImageFont.truetype(path, size)
    except:
        return ImageFont.load_default()

# ==============================================================================
# 1. MULTI-TIER SYSTEM ARCHITECTURE DIAGRAM
# ==============================================================================
def generate_architecture_diagram():
    w, h = 1400, 960
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Top Header Banner
    draw.text((w // 2, 32), "SecureVault: Multi-Tier Enterprise Architecture", font=get_font(FONT_SERIF_BOLD, 22), fill="#1E3A8A", anchor="mm")
    draw.text((w // 2, 60), "Zero-Knowledge Cryptographic Containment & Separation of Concerns Pipeline", font=get_font(FONT_SERIF, 13), fill="#475569", anchor="mm")
    draw.line([50, 82, w - 50, 82], fill="#CBD5E1", width=2)

    tiers = [
        ("Presentation Layer (Client User Interface)", 105, 130, "#EFF6FF", "#1E40AF", [
            ("Desktop Graphical Interface (GUI)", "Swing / Modern FlatLaf & Web Dashboard | Masked Inputs | Real-time Search", 80, 590),
            ("Command-Line Terminal Interface (CLI)", "System.console().readPassword() | Direct Non-GUI Zero-Dependency Access", 710, 590)
        ]),
        ("Service & Business Logic Layer", 290, 135, "#F0FDF4", "#166534", [
            ("VaultManager (Orchestrator)", "Session state lifecycle, CRUD routing, aggregate memory synchronization", 80, 385),
            ("PasswordGenerator (CSPRNG)", "Cryptographically secure random sampling from configured character pools", 495, 385),
            ("StrengthAnalyzer (Entropy)", "Information-theoretic Shannon entropy analysis: H = L * log2(R)", 910, 385)
        ]),
        ("Cryptographic Engine Layer (JCA / JCE Standards)", 480, 135, "#FFF7ED", "#C2410C", [
            ("PBKDF2 Key Derivation Engine", "PBKDF2WithHmacSHA256 • 600,000 Iterations • 16-byte Cryptographic Salt", 80, 385),
            ("AES-256-GCM Authenticated Cipher", "AES/GCM/NoPadding • 256-bit Key • 96-bit IV • 128-bit Auth Tag (AEAD)", 495, 385),
            ("Memory Sanitizer & CSPRNG", "Explicit Arrays.fill(pwd, '0') Heap Sanitization • SecureRandom IV Engine", 910, 385)
        ]),
        ("Persistence & Physical Storage Layer", 670, 130, "#FAF5FF", "#6B21A8", [
            ("FileStorageHandler (Atomic File Engine)", "Two-Phase Commit Protocol: .tmp File Staging + java.nio.file.Files.move (Atomic)", 80, 590),
            ("Encrypted Container File (vault.dat)", "Binary Specification: 42-byte SVLT Header, Salt (16B), IV (12B), Ciphertext + Tag", 710, 590)
        ])
    ]

    for t_title, ty, th, t_bg, t_border, comps in tiers:
        # Tier boundary container
        draw.rounded_rectangle([50, ty, w - 50, ty + th], radius=10, outline=t_border, width=2, fill=t_bg)
        # Tier Header Badge
        badge_w = len(t_title) * 8 + 40
        draw.rounded_rectangle([50, ty, 50 + badge_w, ty + 28], radius=6, fill=t_border)
        draw.text((65, ty + 14), t_title, font=get_font(FONT_UI_BOLD, 11), fill="#FFFFFF", anchor="lm")

        # Inner Component Cards
        for c_name, c_desc, cx, cw in comps:
            draw.rounded_rectangle([cx, ty + 38, cx + cw, ty + th - 14], radius=6, outline="#CBD5E1", width=1, fill="#FFFFFF")
            draw.text((cx + 16, ty + 60), c_name, font=get_font(FONT_UI_BOLD, 12), fill="#0F172A", anchor="lm")
            draw.text((cx + 16, ty + 86), c_desc, font=get_font(FONT_UI, 9.5), fill="#475569", anchor="lm")

    # Connector Arrows between tiers with descriptive labels
    def draw_bi_arrow(x, y1, y2, label=""):
        draw.line([x, y1, x, y2], fill="#334155", width=2)
        draw.polygon([(x - 5, y1 + 7), (x + 5, y1 + 7), (x, y1)], fill="#334155")
        draw.polygon([(x - 5, y2 - 7), (x + 5, y2 - 7), (x, y2)], fill="#334155")
        if label:
            draw.rounded_rectangle([x + 10, (y1 + y2)//2 - 12, x + len(label)*7 + 25, (y1 + y2)//2 + 12], radius=4, fill="#F8FAFC", outline="#E2E8F0")
            draw.text((x + 18, (y1 + y2)//2), label, font=get_font(FONT_UI_BOLD, 9), fill="#1E293B", anchor="lm")

    draw_bi_arrow(370, 235, 290, "User Passphrase (char[]) & CRUD Invocations")
    draw_bi_arrow(1000, 235, 290, "UI Event Dispatch & Live Entropy Updates")

    draw_bi_arrow(270, 425, 480, "Key Derivation & Decrypt Invocations")
    draw_bi_arrow(690, 425, 480, "AES-256-GCM Encryption & Tag Verification")
    draw_bi_arrow(1100, 425, 480, "CSPRNG Entropy & Nonce Generation")

    draw_bi_arrow(370, 615, 670, "Two-Phase Atomic Commit (.tmp swap)")
    draw_bi_arrow(1000, 615, 670, "Binary Serialization of Encrypted Payload")

    # Footer Metadata
    draw.line([50, 830, w - 50, 830], fill="#E2E8F0", width=1)
    footer_text = "Figure 2.1: Multi-Tier Layered Architecture of SecureVault (Zero-Knowledge separation between Presentation, Service, Cryptographic Engine, and Storage)"
    draw.text((w // 2, 855), footer_text, font=get_font(FONT_SERIF, 11), fill="#1E293B", anchor="mm")

    img.save("diagram_architecture_clean.png", dpi=(300, 300))
    print("Generated diagram_architecture_clean.png")

# ==============================================================================
# 2. FORMAL UML CLASS DIAGRAM (Standard 3-Compartment)
# ==============================================================================
def generate_class_diagram():
    w, h = 1450, 950
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Title Banner
    draw.text((w // 2, 32), "UML Class Diagram: Core Domain & Cryptographic Entities", font=get_font(FONT_SERIF_BOLD, 22), fill="#1E3A8A", anchor="mm")
    draw.text((w // 2, 60), "Object-Oriented Structure, Encapsulation, Visibility Modifiers, and Multiplicities", font=get_font(FONT_SERIF, 13), fill="#475569", anchor="mm")
    draw.line([50, 82, w - 50, 82], fill="#CBD5E1", width=2)

    def draw_class_box(x, y, cw, name, attrs, methods):
        line_h = 20
        h_title = 36
        h_attrs = len(attrs) * line_h + 16
        h_meths = len(methods) * line_h + 24  # generous bottom padding
        total_h = h_title + h_attrs + h_meths

        # Outer box with shadow effect
        draw.rounded_rectangle([x + 3, y + 3, x + cw + 3, y + total_h + 3], radius=6, fill="#E2E8F0")
        draw.rounded_rectangle([x, y, x + cw, y + total_h], radius=6, outline="#1E3A8A", width=2, fill="#FFFFFF")

        # Class Title Compartment
        draw.rounded_rectangle([x, y, x + cw, y + h_title], radius=6, fill="#1E3A8A")
        draw.rectangle([x, y + h_title - 6, x + cw, y + h_title], fill="#1E3A8A") # square bottom of title
        draw.line([x, y + h_title, x + cw, y + h_title], fill="#1E3A8A", width=2)
        draw.text((x + cw // 2, y + h_title // 2), name, font=get_font(FONT_UI_BOLD, 13), fill="#FFFFFF", anchor="mm")

        # Attributes Compartment
        curr_y = y + h_title + 10
        for attr in attrs:
            draw.text((x + 14, curr_y), attr, font=get_font(FONT_MONO, 10), fill="#0F172A")
            curr_y += line_h

        # Divider line
        div_y = y + h_title + h_attrs
        draw.line([x, div_y, x + cw, div_y], fill="#CBD5E1", width=1)

        # Methods Compartment
        curr_y = div_y + 10
        for meth in methods:
            color = "#047857" if meth.startswith("+") else "#B91C1C"
            draw.text((x + 14, curr_y), meth, font=get_font(FONT_MONO, 10), fill=color)
            curr_y += line_h

        return total_h

    # Top Row Classes
    # 1. AccountRecord (Entity)
    h1 = draw_class_box(60, 105, 380, "AccountRecord", [
        "- id: String",
        "- serviceName: String",
        "- username: String",
        "- password: char[]",
        "- category: String",
        "- url: String",
        "- createdAt: long",
        "- lastModifiedAt: long"
    ], [
        "+ getId(): String",
        "+ getServiceName(): String",
        "+ getUsername(): String",
        "+ getPassword(): char[]",
        "+ clearPassword(): void",
        "+ setPassword(newPwd: char[]): void",
        "+ updateDetails(...): void"
    ])

    # 2. Vault (Aggregate Root)
    h2 = draw_class_box(520, 105, 410, "Vault", [
        "- records: List<AccountRecord>",
        "- lastModifiedTimestamp: long",
        "- formatVersion: int"
    ], [
        "+ addRecord(r: AccountRecord): void",
        "+ removeRecord(id: String): boolean",
        "+ findRecords(query: String): List<AccountRecord>",
        "+ getAllRecords(): List<AccountRecord>",
        "+ clearAll(): void",
        "+ getRecordCount(): int"
    ])

    # 3. VaultManager (Service Facade)
    h3 = draw_class_box(990, 105, 400, "VaultManager", [
        "- currentVault: Vault",
        "- cryptoEngine: CryptoEngine",
        "- storageHandler: FileStorageHandler",
        "- activeSessionKey: SecretKey"
    ], [
        "+ initializeNewVault(pwd: char[]): void",
        "+ unlockVault(pwd: char[]): boolean",
        "+ saveAndLock(): void",
        "+ getVault(): Vault",
        "+ isSessionActive(): boolean",
        "+ zeroizeSession(): void"
    ])

    # Bottom Row Classes
    # 4. CryptoEngine
    h4 = draw_class_box(60, 520, 420, "CryptoEngine", [
        "- PBKDF2_ITERATIONS: int = 600000",
        "- KEY_LENGTH_BITS: int = 256",
        "- SALT_LENGTH_BYTES: int = 16",
        "- IV_LENGTH_BYTES: int = 12",
        "- TAG_LENGTH_BITS: int = 128"
    ], [
        "+ deriveKey(pwd: char[], salt: byte[]): SecretKey",
        "+ encrypt(data: byte[], key: SecretKey, iv: byte[]): byte[]",
        "+ decrypt(cipher: byte[], key: SecretKey, iv: byte[]): byte[]",
        "+ generateRandomBytes(length: int): byte[]",
        "+ wipeMemory(pwdArray: char[]): void"
    ])

    # 5. FileStorageHandler
    h5 = draw_class_box(520, 520, 410, "FileStorageHandler", [
        "- vaultFile: File",
        "- MAGIC_BYTES: byte[] = 'SVLT'",
        "- FORMAT_VERSION: short = 0x0001"
    ], [
        "+ saveVault(salt: byte[], iv: byte[], data: byte[]): void",
        "+ loadVault(): EncryptedPayload",
        "+ exists(): boolean",
        "+ atomicCommit(tempFile: File): void"
    ])

    # 6. PasswordGenerator
    h6 = draw_class_box(990, 520, 400, "PasswordGenerator", [
        "- secureRandom: SecureRandom",
        "- CHAR_POOLS: Map<PoolType, String>"
    ], [
        "+ generate(len: int, u: bool, l: bool, d: bool, s: bool): String",
        "+ calculateEntropy(password: String): double",
        "+ evaluateStrength(entropy: double): StrengthScore"
    ])

    # Connectors & UML Associations
    # 1. Composition: Vault <>---> AccountRecord (Filled diamond at Vault)
    draw.polygon([(520, 240), (506, 233), (492, 240), (506, 247)], fill="#1E3A8A")
    draw.line([(492, 240), (440, 240)], fill="#1E3A8A", width=2)
    draw.text((455, 222), "1..*", font=get_font(FONT_UI_BOLD, 11), fill="#1E3A8A")
    draw.text((495, 252), "contains", font=get_font(FONT_UI, 9.5), fill="#475569")

    # 2. Association: VaultManager ---> Vault
    draw.line([(990, 240), (930, 240)], fill="#1E3A8A", width=2)
    draw.polygon([(930, 240), (942, 234), (942, 246)], fill="#1E3A8A")
    draw.text((950, 222), "1", font=get_font(FONT_UI_BOLD, 11), fill="#1E3A8A")
    draw.text((945, 252), "manages", font=get_font(FONT_UI, 9.5), fill="#475569")

    # 3. Dashed Dependency Arrows from VaultManager to Bottom Layer
    def draw_dashed_dependency(x1, y1, x2, y2, label=""):
        # Draw dashed line
        steps = 15
        dx = (x2 - x1) / steps
        dy = (y2 - y1) / steps
        for i in range(0, steps, 2):
            draw.line([(x1 + i*dx, y1 + i*dy), (x1 + (i+1)*dx, y1 + (i+1)*dy)], fill="#475569", width=2)
        # Arrowhead at end
        draw.polygon([(x2, y2), (x2 - 6, y2 - 10), (x2 + 6, y2 - 10)], fill="#475569")
        if label:
            draw.text(((x1 + x2)//2 + 8, (y1 + y2)//2), label, font=get_font(FONT_UI, 9.5), fill="#475569", anchor="lm")

    # VaultManager to CryptoEngine
    draw_dashed_dependency(1020, 470, 270, 520, "<<uses>>")
    # VaultManager to FileStorageHandler
    draw_dashed_dependency(1190, 470, 725, 520, "<<uses>>")
    # VaultManager to PasswordGenerator
    draw_dashed_dependency(1250, 470, 1190, 520, "<<uses>>")

    # Footer Metadata
    draw.line([50, 890, w - 50, 890], fill="#E2E8F0", width=1)
    footer_text = "Figure 2.2: Formal UML Class Diagram of SecureVault (3-Compartment Class Specifications, Visibility Modifiers, Composition & Dependencies)"
    draw.text((w // 2, 915), footer_text, font=get_font(FONT_SERIF, 11), fill="#1E293B", anchor="mm")

    img.save("diagram_class_clean.png", dpi=(300, 300))
    print("Generated diagram_class_clean.png")

# ==============================================================================
# 3. RUNTIME CRYPTOGRAPHIC ACTIVITY FLOWCHART
# ==============================================================================
def generate_activity_diagram():
    w, h = 1200, 1260
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)

    # Title Banner
    draw.text((w // 2, 32), "UML Activity Diagram: Decryption, Integrity Verification & Atomic Save", font=get_font(FONT_SERIF_BOLD, 22), fill="#1E3A8A", anchor="mm")
    draw.text((w // 2, 60), "Step-by-Step Control Flow, Cryptographic Decision Point, and Exception Safeguards", font=get_font(FONT_SERIF, 13), fill="#475569", anchor="mm")
    draw.line([50, 82, w - 50, 82], fill="#CBD5E1", width=2)

    cx = 450  # Main vertical axis positioned to allow generous right branch room

    # Start Node
    draw.ellipse([cx - 16, 105, cx + 16, 137], fill="#16A34A")
    draw.text((cx, 95), "Start Application", font=get_font(FONT_UI_BOLD, 10.5), fill="#166534", anchor="mm")

    steps_pre = [
        (137, 180, "Check if vault.dat container exists on local disk"),
        (180, 255, "Read 42-byte Magic Header: 'SVLT' (4B), Salt (16B), IV (12B), Version (2B)"),
        (255, 330, "Prompt User for Master Password (Captured into mutable char[] array)"),
        (330, 405, "Derive 256-bit AES Master Key via PBKDF2WithHmacSHA256 (600,000 Rounds)"),
        (405, 480, "Initialize AES-256-GCM Cipher and Attempt Payload Decryption")
    ]

    for y1, y2, text in steps_pre:
        draw.line([cx, y1, cx, y2], fill="#334155", width=2)
        draw.polygon([(cx - 5, y2 - 7), (cx + 5, y2 - 7), (cx, y2)], fill="#334155")

        draw.rounded_rectangle([cx - 270, y2, cx + 270, y2 + 45], radius=8, outline="#3B82F6", width=2, fill="#F0F9FF")
        draw.text((cx, y2 + 22), text, font=get_font(FONT_UI, 10.5), fill="#1E3A8A", anchor="mm")

    # Decision Diamond at Y = 575
    dy = 575
    draw.line([cx, 525, cx, dy], fill="#334155", width=2)
    draw.polygon([(cx - 5, dy - 7), (cx + 5, dy - 7), (cx, dy)], fill="#334155")

    dw, dh = 130, 56
    diamond_pts = [(cx, dy), (cx + dw, dy + dh//2), (cx, dy + dh), (cx - dw, dy + dh//2)]
    draw.polygon(diamond_pts, outline="#D97706", fill="#FEF3C7")
    draw.line(diamond_pts + [diamond_pts[0]], fill="#D97706", width=2)
    draw.text((cx, dy + dh//2 - 9), "GCM Auth Tag Valid?", font=get_font(FONT_UI_BOLD, 11), fill="#B45309", anchor="mm")
    draw.text((cx, dy + dh//2 + 9), "(AEAD Integrity Check)", font=get_font(FONT_UI, 9.5), fill="#92400E", anchor="mm")

    # -------------------------------------------------------------
    # BRANCH 1: INVALID / TAMPERED (Branching to the RIGHT)
    # -------------------------------------------------------------
    rx_start = cx + dw
    rx_end = 830
    draw.line([rx_start, dy + dh//2, rx_end, dy + dh//2], fill="#DC2626", width=2)
    draw.polygon([(rx_end, dy + dh//2), (rx_end - 8, dy + dh//2 - 5), (rx_end - 8, dy + dh//2 + 5)], fill="#DC2626")

    # Clear callout label above the arrow with NO overlap
    draw.rounded_rectangle([rx_start + 15, dy + dh//2 - 26, rx_start + 230, dy + dh//2 - 5], radius=4, fill="#FEF2F2", outline="#FCA5A5")
    draw.text((rx_start + 25, dy + dh//2 - 16), "[No: Tag Mismatch / Bit Tampered]", font=get_font(FONT_UI_BOLD, 9.5), fill="#DC2626", anchor="lm")

    # Error Alert Box (Red)
    draw.rounded_rectangle([rx_end, dy + dh//2 - 38, rx_end + 300, dy + dh//2 + 48], radius=8, outline="#DC2626", width=2, fill="#FEF2F2")
    draw.text((rx_end + 150, dy + dh//2 - 18), "Throw AEADBadTagException", font=get_font(FONT_UI_BOLD, 11), fill="#991B1B", anchor="mm")
    draw.text((rx_end + 150, dy + dh//2 + 3), "Immediate Zeroization of Memory char[]", font=get_font(FONT_UI, 9.5), fill="#7F1D1D", anchor="mm")
    draw.text((rx_end + 150, dy + dh//2 + 23), "Abort Execution & Log Security Alert", font=get_font(FONT_UI, 9.5), fill="#7F1D1D", anchor="mm")

    # Down from error box to halt terminal
    draw.line([rx_end + 150, dy + dh//2 + 48, rx_end + 150, dy + dh//2 + 95], fill="#DC2626", width=2)
    draw.polygon([(rx_end + 150, dy + dh//2 + 95), (rx_end + 145, dy + dh//2 + 88), (rx_end + 155, dy + dh//2 + 88)], fill="#DC2626")

    # Halt Bullseye (Red)
    draw.ellipse([rx_end + 135, dy + dh//2 + 95, rx_end + 165, dy + dh//2 + 125], outline="#DC2626", width=2)
    draw.ellipse([rx_end + 140, dy + dh//2 + 100, rx_end + 160, dy + dh//2 + 120], fill="#DC2626")
    draw.text((rx_end + 150, dy + dh//2 + 138), "Halt / Safe Exit", font=get_font(FONT_UI_BOLD, 10), fill="#DC2626", anchor="mm")

    # -------------------------------------------------------------
    # BRANCH 2: VALID / AUTHENTICATED (Downwards)
    # -------------------------------------------------------------
    draw.line([cx, dy + dh, cx, dy + dh + 45], fill="#16A34A", width=2)
    draw.polygon([(cx - 5, dy + dh + 38), (cx + 5, dy + dh + 38), (cx, dy + dh + 45)], fill="#16A34A")

    # Success Label
    draw.rounded_rectangle([cx + 12, dy + dh + 12, cx + 240, dy + dh + 34], radius=4, fill="#F0FDF4", outline="#86EFAC")
    draw.text((cx + 20, dy + dh + 23), "[Yes: Authentication Verified]", font=get_font(FONT_UI_BOLD, 9.5), fill="#15803D", anchor="lm")

    steps_post = [
        (dy + dh + 45, "Deserialize Plaintext Bytes into In-Memory Vault Entity Model"),
        (dy + dh + 120, "Display Interactive Dashboard (CRUD, Real-time Search, Entropy Meter)"),
        (dy + dh + 195, "User Modifies Record / Generates CSPRNG Password"),
        (dy + dh + 270, "Generate Fresh 96-bit Random Nonce (IV) for Re-Encryption"),
        (dy + dh + 345, "Encrypt State with AES-256-GCM and Compute New 128-bit Auth Tag"),
        (dy + dh + 420, "Stage Payload into vault.dat.tmp & Execute Two-Phase Atomic Swap"),
        (dy + dh + 495, "Zeroize Ephemeral Keys, Clear JVM Heap Buffers & Exit Cleanly")
    ]

    prev_y = dy + dh + 45
    for y_pos, text in steps_post:
        draw.rounded_rectangle([cx - 270, y_pos, cx + 270, y_pos + 45], radius=8, outline="#16A34A", width=2, fill="#F0FDF4")
        draw.text((cx, y_pos + 22), text, font=get_font(FONT_UI, 10.5), fill="#14532D", anchor="mm")

        if y_pos > dy + dh + 45:
            draw.line([cx, prev_y + 45, cx, y_pos], fill="#334155", width=2)
            draw.polygon([(cx - 5, y_pos - 7), (cx + 5, y_pos - 7), (cx, y_pos)], fill="#334155")
        prev_y = y_pos

    # Final Success Terminal Node
    final_y = prev_y + 45 + 35
    draw.line([cx, prev_y + 45, cx, final_y], fill="#334155", width=2)
    draw.polygon([(cx - 5, final_y - 7), (cx + 5, final_y - 7), (cx, final_y)], fill="#334155")

    draw.ellipse([cx - 16, final_y, cx + 16, final_y + 32], outline="#1E3A8A", width=2)
    draw.ellipse([cx - 10, final_y + 6, cx + 10, final_y + 26], fill="#1E3A8A")
    draw.text((cx, final_y + 45), "Successful Terminus", font=get_font(FONT_UI_BOLD, 10.5), fill="#1E3A8A", anchor="mm")

    # Footer Metadata
    draw.line([50, 1200, w - 50, 1200], fill="#E2E8F0", width=1)
    footer_text = "Figure 2.3: Cryptographic Activity Diagram (AES-256-GCM AEAD Verification, Zeroization Exception Branch, and Atomic Commit Pipeline)"
    draw.text((w // 2, 1225), footer_text, font=get_font(FONT_SERIF, 11), fill="#1E3A8A", anchor="mm")

    img.save("diagram_activity_clean.png", dpi=(300, 300))
    print("Generated diagram_activity_clean.png")

if __name__ == "__main__":
    generate_architecture_diagram()
    generate_class_diagram()
    generate_activity_diagram()
    print("All 3 clean diagrams generated successfully!")
