import matplotlib.pyplot as plt
import matplotlib.patches as patches

# Set high DPI and professional academic font styling
plt.rcParams['font.sans-serif'] = 'DejaVu Sans'
plt.rcParams['font.family'] = 'sans-serif'

def create_architecture_diagram():
    fig, ax = plt.subplots(figsize=(10, 6.5), dpi=300)
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 7)
    ax.axis('off')

    # Color palette
    c_pres = '#E3F2FD'  # Light Blue
    c_serv = '#E8F5E9'  # Light Green
    c_sec  = '#FFF3E0'  # Light Orange
    c_stor = '#EDE7F6'  # Light Purple
    border_color = '#37474F'

    # Layers
    layers = [
        ("Presentation Layer (UI / CLI)", 5.6, c_pres, [
            ("Console Interface (CLI)", 2.5),
            ("Swing / JavaFX View (GUI)", 7.5)
        ]),
        ("Service / Logic Layer", 3.8, c_serv, [
            ("VaultManager (Orchestrator)", 2.3),
            ("PasswordGenerator (CSPRNG)", 5.0),
            ("StrengthAnalyzer (Entropy)", 7.7)
        ]),
        ("Cryptographic Engine Layer", 2.0, c_sec, [
            ("PBKDF2 Key Deriv (600k iters)", 2.5),
            ("AES-256-GCM Authenticated Cipher", 6.0),
            ("SecureRandom", 8.8)
        ]),
        ("Persistence & Storage Layer", 0.4, c_stor, [
            ("FileStorageHandler (Atomic Swap)", 3.2),
            ("Encrypted Vault Container (vault.dat)", 7.2)
        ])
    ]

    for title, y, bg_color, components in layers:
        # Layer container box
        rect = patches.FancyBboxPatch((0.5, y), 9.0, 1.2, boxstyle="round,pad=0.1,rounding_size=0.15",
                                      facecolor=bg_color, edgecolor='#90A4AE', linewidth=1.5)
        ax.add_patch(rect)
        ax.text(0.7, y + 0.95, title, fontsize=11, fontweight='bold', color='#1A237E')

        # Inner components
        for comp_name, cx in components:
            box_w = 2.2 if len(components) == 3 else 3.5
            box_rect = patches.FancyBboxPatch((cx - box_w/2, y + 0.15), box_w, 0.7,
                                              boxstyle="round,pad=0.08,rounding_size=0.1",
                                              facecolor='white', edgecolor='#546E7A', linewidth=1.2)
            ax.add_patch(box_rect)
            ax.text(cx, y + 0.5, comp_name, fontsize=8.5, ha='center', va='center', color='#263238', fontweight='semibold')

    # Flow arrows
    arrow_props = dict(arrowstyle="->", color='#37474F', lw=2)
    ax.annotate("", xy=(3.0, 5.0), xytext=(3.0, 5.6), arrowprops=arrow_props)
    ax.annotate("", xy=(7.0, 5.0), xytext=(7.0, 5.6), arrowprops=arrow_props)
    ax.annotate("", xy=(4.0, 3.2), xytext=(4.0, 3.8), arrowprops=arrow_props)
    ax.annotate("", xy=(6.5, 3.2), xytext=(6.5, 3.8), arrowprops=arrow_props)
    ax.annotate("", xy=(5.0, 1.6), xytext=(5.0, 2.0), arrowprops=arrow_props)

    plt.tight_layout()
    plt.savefig('diagram_architecture.png', bbox_inches='tight')
    plt.close()

def create_use_case_diagram():
    fig, ax = plt.subplots(figsize=(9, 6.5), dpi=300)
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 8)
    ax.axis('off')

    # Boundary Box
    rect = patches.FancyBboxPatch((3.0, 0.4), 6.5, 7.2, boxstyle="round,pad=0.1",
                                  facecolor='#F5F5F5', edgecolor='#455A64', linewidth=1.8, linestyle='--')
    ax.add_patch(rect)
    ax.text(6.25, 7.3, "SecureVault System Boundary", fontsize=11, fontweight='bold', color='#263238', ha='center')

    # Actor: User
    ax.plot([1.2, 1.2], [4.0, 4.8], color='#BF360C', lw=2.5) # torso
    circle = plt.Circle((1.2, 5.2), 0.35, color='#BF360C', fill=False, lw=2.5) # head
    ax.add_patch(circle)
    ax.plot([0.7, 1.7], [4.4, 4.4], color='#BF360C', lw=2.5) # arms
    ax.plot([1.2, 0.8], [4.0, 3.3], color='#BF360C', lw=2.5) # left leg
    ax.plot([1.2, 1.6], [4.0, 3.3], color='#BF360C', lw=2.5) # right leg
    ax.text(1.2, 2.9, "User\n(Vault Owner)", fontsize=9.5, fontweight='bold', ha='center', color='#BF360C')

    # Use cases
    use_cases = [
        ("Initialize New Vault", 6.6),
        ("Unlock with Master Password", 5.8),
        ("Add Account Credential", 5.0),
        ("Search / View Credentials", 4.2),
        ("Update / Delete Credential", 3.4),
        ("Generate Secure Password", 2.6),
        ("Analyze Password Entropy", 1.8),
        ("Lock & Atomic Save", 1.0)
    ]

    for uc_text, y in use_cases:
        ellipse = patches.Ellipse((6.25, y), 4.6, 0.58, facecolor='#E1F5FE', edgecolor='#0288D1', linewidth=1.5)
        ax.add_patch(ellipse)
        ax.text(6.25, y, uc_text, fontsize=8.8, ha='center', va='center', fontweight='semibold', color='#01579B')
        # Connector
        ax.plot([1.6, 3.95], [4.4, y], color='#78909C', lw=1.2, linestyle=':')

    plt.tight_layout()
    plt.savefig('diagram_usecase.png', bbox_inches='tight')
    plt.close()

def create_class_diagram():
    fig, ax = plt.subplots(figsize=(11, 7.5), dpi=300)
    ax.set_xlim(0, 11)
    ax.set_ylim(0, 8.5)
    ax.axis('off')

    def draw_class(x, y, w, h, name, attrs, methods):
        # Header
        h_rect = patches.Rectangle((x, y + h - 0.5), w, 0.5, facecolor='#283593', edgecolor='#1A237E', lw=1.2)
        ax.add_patch(h_rect)
        ax.text(x + w/2, y + h - 0.28, name, color='white', fontweight='bold', fontsize=9, ha='center')
        
        # Body
        b_rect = patches.Rectangle((x, y), w, h - 0.5, facecolor='#FAFAFA', edgecolor='#1A237E', lw=1.2)
        ax.add_patch(b_rect)

        # Attrs
        curr_y = y + h - 0.75
        for a in attrs:
            ax.text(x + 0.15, curr_y, a, fontsize=7.5, color='#37474F')
            curr_y -= 0.28
        
        # Divider
        ax.plot([x, x + w], [curr_y + 0.1, curr_y + 0.1], color='#B0BEC5', lw=1)
        curr_y -= 0.15

        # Methods
        for m in methods:
            ax.text(x + 0.15, curr_y, m, fontsize=7.5, color='#1B5E20')
            curr_y -= 0.28

    # Classes
    draw_class(0.4, 4.8, 3.1, 3.4, "AccountRecord", 
               ["- id: String", "- serviceName: String", "- username: String", "- password: char[]", "- category: String", "- url: String"],
               ["+ getId(): String", "+ getServiceName(): String", "+ getPassword(): char[]", "+ clearPassword(): void"])

    draw_class(4.0, 4.8, 3.2, 3.4, "Vault",
               ["- records: List<AccountRecord>", "- lastModified: long", "- version: int"],
               ["+ addRecord(r: AccountRecord): void", "+ removeRecord(id: String): boolean", "+ search(query: String): List", "+ clearAll(): void"])

    draw_class(7.7, 4.8, 3.0, 3.4, "VaultManager",
               ["- currentVault: Vault", "- crypto: CryptoEngine", "- storage: FileStorageHandler", "- sessionKey: SecretKey"],
               ["+ initialize(pwd: char[]): void", "+ unlock(pwd: char[]): boolean", "+ saveAndLock(): void", "+ getVault(): Vault"])

    draw_class(0.4, 0.5, 3.4, 3.6, "CryptoEngine",
               ["- ITERATIONS: int = 600000", "- KEY_LEN: int = 256", "- SALT_LEN: int = 16", "- IV_LEN: int = 12"],
               ["+ deriveKey(p: char[], s: byte[]): SecretKey", "+ encrypt(p: byte[], k: SecretKey, iv: byte[])", "+ decrypt(c: byte[], k: SecretKey, iv: byte[])", "+ wipeMemory(p: char[]): void"])

    draw_class(4.3, 0.5, 3.1, 3.4, "FileStorageHandler",
               ["- vaultFile: File", "- MAGIC: byte[] = 'SVLT'"],
               ["+ saveVault(s: byte[], iv: byte[], c: byte[])", "+ loadVault(): EncryptedPayload", "+ exists(): boolean", "+ atomicSwap(): void"])

    draw_class(7.9, 0.5, 2.7, 3.0, "PasswordGenerator",
               ["- random: SecureRandom"],
               ["+ generate(len, u, l, d, s): String", "+ calculateEntropy(p: String): double"])

    # Associations
    ax.annotate("", xy=(3.5, 6.5), xytext=(4.0, 6.5), arrowprops=dict(arrowstyle="<|-", lw=1.5, color='#37474F'))
    ax.annotate("", xy=(7.2, 6.5), xytext=(7.7, 6.5), arrowprops=dict(arrowstyle="->", lw=1.5, color='#37474F'))
    ax.annotate("", xy=(2.0, 4.1), xytext=(2.0, 4.8), arrowprops=dict(arrowstyle="->", lw=1.5, color='#37474F', linestyle='--'))
    ax.annotate("", xy=(5.8, 4.1), xytext=(5.8, 4.8), arrowprops=dict(arrowstyle="->", lw=1.5, color='#37474F', linestyle='--'))
    ax.annotate("", xy=(9.2, 3.5), xytext=(9.2, 4.8), arrowprops=dict(arrowstyle="->", lw=1.5, color='#37474F', linestyle='--'))

    plt.tight_layout()
    plt.savefig('diagram_class.png', bbox_inches='tight')
    plt.close()

def create_activity_diagram():
    fig, ax = plt.subplots(figsize=(8.5, 8.0), dpi=300)
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 11)
    ax.axis('off')

    def draw_step(x, y, w, h, text, color='#E8EAF6', border='#3949AB'):
        rect = patches.FancyBboxPatch((x - w/2, y - h/2), w, h, boxstyle="round,pad=0.1,rounding_size=0.12",
                                      facecolor=color, edgecolor=border, lw=1.3)
        ax.add_patch(rect)
        ax.text(x, y, text, ha='center', va='center', fontsize=8.5, fontweight='medium', color='#1A237E')

    # Initial state
    circle_start = plt.Circle((5.0, 10.3), 0.22, color='#2E7D32')
    ax.add_patch(circle_start)
    ax.text(5.0, 10.65, "Start Application", ha='center', fontsize=8.5, fontweight='bold', color='#2E7D32')

    steps = [
        (10.3, 9.4, "Check if vault.dat exists on disk"),
        (9.4, 8.4, "Read Magic Header, Salt (16B), and IV (12B)"),
        (8.4, 7.4, "Prompt User for Master Password (char[])"),
        (7.4, 6.4, "Derive 256-bit Key via PBKDF2 (600,000 rounds)"),
        (6.4, 5.3, "Decrypt Ciphertext with AES-256-GCM & Check Tag"),
        (5.3, 4.2, "Verify Auth Tag: Valid / Mismatch?"),
        (4.2, 3.1, "Load Credentials into In-Memory Vault Model"),
        (3.1, 2.0, "Perform CRUD / Search / Password Generation"),
        (2.0, 0.9, "Re-encrypt with Fresh IV & Perform Atomic File Save")
    ]

    for i in range(len(steps)):
        curr_y = steps[i][1]
        text = steps[i][2]
        if i == 5:
            # Decision Diamond
            diamond = patches.Polygon([[5.0, curr_y + 0.45], [6.6, curr_y], [5.0, curr_y - 0.45], [3.4, curr_y]],
                                      closed=True, facecolor='#FFF9C4', edgecolor='#FBC02D', lw=1.5)
            ax.add_patch(diamond)
            ax.text(5.0, curr_y, "Tag Valid\n(Auth OK?)", ha='center', va='center', fontsize=8, fontweight='bold', color='#F57F17')
            # Invalid branch
            ax.annotate("No / Tampered", xy=(8.3, curr_y), xytext=(6.6, curr_y),
                        arrowprops=dict(arrowstyle="->", lw=1.5, color='#C62828'))
            draw_step(8.5, curr_y, 2.2, 0.6, "Throw InvalidPassword\n/ Abort & Zeroize", color='#FFCDD2', border='#C62828')
            # Valid branch down
            ax.annotate("Yes", xy=(5.0, curr_y - 0.65), xytext=(5.0, curr_y - 0.45),
                        arrowprops=dict(arrowstyle="->", lw=1.5, color='#2E7D32'))
        else:
            draw_step(5.0, curr_y, 4.8, 0.55, text)
            if i < len(steps) - 1 and i != 5:
                next_y = steps[i+1][1]
                ax.annotate("", xy=(5.0, next_y + 0.3), xytext=(5.0, curr_y - 0.3),
                            arrowprops=dict(arrowstyle="->", lw=1.5, color='#37474F'))

    # Final state
    circle_outer = plt.Circle((5.0, 0.25), 0.22, color='#37474F', fill=False, lw=1.5)
    circle_inner = plt.Circle((5.0, 0.25), 0.15, color='#37474F')
    ax.add_patch(circle_outer)
    ax.add_patch(circle_inner)
    ax.annotate("", xy=(5.0, 0.5), xytext=(5.0, 0.6), arrowprops=dict(arrowstyle="->", lw=1.5, color='#37474F'))

    plt.tight_layout()
    plt.savefig('diagram_activity.png', bbox_inches='tight')
    plt.close()

create_architecture_diagram()
create_use_case_diagram()
create_class_diagram()
create_activity_diagram()
print("All UML and Architecture diagrams generated successfully!")
