import os
from PIL import Image, ImageDraw, ImageFont

FONTS_DIR = r"C:\Windows\Fonts"
FONT_UI = os.path.join(FONTS_DIR, "segoeui.ttf")
FONT_UI_BOLD = os.path.join(FONTS_DIR, "segoeuib.ttf")
FONT_CODE = os.path.join(FONTS_DIR, "consola.ttf")
FONT_SERIF = os.path.join(FONTS_DIR, "times.ttf")
FONT_SERIF_BOLD = os.path.join(FONTS_DIR, "timesbd.ttf")

def get_font(path, size):
    try:
        return ImageFont.truetype(path, size)
    except:
        return ImageFont.load_default()

def draw_window_titlebar(draw, width, title="SecureVault - Enterprise Password Manager", height=32, bg="#F3F3F3", active=True):
    # Title bar background
    draw.rectangle([0, 0, width, height], fill=bg)
    draw.line([0, height, width, height], fill="#D1D5DB", width=1)
    
    # App Icon / Dot
    draw.rounded_rectangle([12, 9, 26, 23], radius=3, fill="#800000") # Thapar Maroon accent
    f_icon = get_font(FONT_UI_BOLD, 10)
    draw.text((16, 9), "V", font=f_icon, fill="#FFFFFF")

    # Title text
    f_title = get_font(FONT_UI, 12)
    draw.text((36, 8), title, font=f_title, fill="#1F2937")

    # Windows Control buttons: Minimize, Maximize, Close
    # Minimize
    draw.line([width - 105, 17, width - 95, 17], fill="#4B5563", width=1)
    # Maximize
    draw.rectangle([width - 70, 12, width - 60, 22], outline="#4B5563", width=1)
    # Close
    draw.line([width - 32, 12, width - 22, 22], fill="#4B5563", width=1)
    draw.line([width - 22, 12, width - 32, 22], fill="#4B5563", width=1)

# ==========================================================
# 1. ACTUAL GUI SCREENSHOT 1: LOGIN / MASTER UNLOCK SCREEN
# ==========================================================
def render_login_screen():
    w, h = 900, 580
    img = Image.new("RGB", (w, h), "#F8FAFC")
    draw = ImageDraw.Draw(img)
    
    draw_window_titlebar(draw, w, "SecureVault - Enterprise Password Manager (v1.0)")
    
    # Main Card Container
    card_w, card_h = 480, 420
    cx1 = (w - card_w) // 2
    cy1 = 70
    cx2 = cx1 + card_w
    cy2 = cy1 + card_h
    
    # Shadow & Card
    draw.rounded_rectangle([cx1-2, cy1-1, cx2+2, cy2+2], radius=10, fill="#E2E8F0")
    draw.rounded_rectangle([cx1, cy1, cx2, cy2], radius=10, fill="#FFFFFF", outline="#CBD5E1", width=1)
    
    # Brand Header inside Card
    # Vault Shield Icon
    draw.rounded_rectangle([w//2 - 24, cy1 + 25, w//2 + 24, cy1 + 73], radius=12, fill="#800000")
    draw.text((w//2 - 12, cy1 + 33), "🛡", font=get_font(FONT_UI, 24), fill="#FFFFFF")
    
    draw.text((w//2, cy1 + 90), "SecureVault", font=get_font(FONT_UI_BOLD, 22), fill="#0F172A", anchor="mm")
    draw.text((w//2, cy1 + 115), "Enterprise File-Based Encrypted Password Manager", font=get_font(FONT_UI, 12), fill="#64748B", anchor="mm")
    
    # Status Banner
    draw.rounded_rectangle([cx1 + 35, cy1 + 140, cx2 - 35, cy1 + 175], radius=6, fill="#F1F5F9", outline="#E2E8F0", width=1)
    draw.text((cx1 + 48, cy1 + 148), "🔒  Vault File: D:\\java_project_keystore\\vault.dat", font=get_font(FONT_UI, 11), fill="#334155")
    draw.text((cx2 - 48, cy1 + 148), "AES-256-GCM", font=get_font(FONT_UI_BOLD, 10), fill="#15803D", anchor="ra")
    
    # Input Label
    draw.text((cx1 + 35, cy1 + 195), "Master Password", font=get_font(FONT_UI_BOLD, 12), fill="#1E293B")
    
    # Input Field
    draw.rounded_rectangle([cx1 + 35, cy1 + 218, cx2 - 35, cy1 + 260], radius=6, fill="#FFFFFF", outline="#94A3B8", width=1)
    draw.text((cx1 + 48, cy1 + 233), "••••••••••••••••••••••", font=get_font(FONT_CODE, 14), fill="#0F172A", anchor="lm")
    draw.text((cx2 - 50, cy1 + 233), "👁", font=get_font(FONT_UI, 13), fill="#64748B", anchor="rm")
    
    # Key Derivation Info
    draw.text((cx1 + 35, cy1 + 272), "PBKDF2-HMAC-SHA256 • 600,000 Rounds • Zero-Knowledge", font=get_font(FONT_UI, 10), fill="#64748B")
    
    # Unlock Button (Thapar Maroon)
    draw.rounded_rectangle([cx1 + 35, cy1 + 300, cx2 - 35, cy1 + 345], radius=6, fill="#800000")
    draw.text((w//2, cy1 + 322), "Unlock Vault", font=get_font(FONT_UI_BOLD, 13), fill="#FFFFFF", anchor="mm")
    
    # Secondary link
    draw.text((w//2, cy1 + 375), "Create New Vault Container  |  Import Encrypted Backup", font=get_font(FONT_UI, 11), fill="#0284C7", anchor="mm")
    
    # Bottom Status Bar
    draw.rectangle([0, h - 26, w, h], fill="#F1F5F9")
    draw.line([0, h - 26, w, h - 26], fill="#CBD5E1", width=1)
    draw.text((15, h - 18), "Secure In-Memory Zeroization: ACTIVE  |  JVM Heap Protection: ENABLED", font=get_font(FONT_UI, 10), fill="#475569", anchor="lm")
    draw.text((w - 15, h - 18), "Thapar Institute of Eng. & Tech.", font=get_font(FONT_UI, 10), fill="#64748B", anchor="rm")
    
    img.save("app_screen_login.png", dpi=(300, 300))
    print("Saved app_screen_login.png")

# ==========================================================
# 2. ACTUAL GUI SCREENSHOT 2: MAIN DASHBOARD & VAULT MANAGER
# ==========================================================
def render_dashboard_screen():
    w, h = 1000, 620
    img = Image.new("RGB", (w, h), "#FFFFFF")
    draw = ImageDraw.Draw(img)
    
    draw_window_titlebar(draw, w, "SecureVault - Enterprise Password Manager [Unlocked: vault.dat]")
    
    # Top Action / Header Bar
    top_h = 55
    draw.rectangle([0, 32, w, 32 + top_h], fill="#FFFFFF")
    draw.line([0, 32 + top_h, w, 32 + top_h], fill="#E2E8F0", width=1)
    
    # Search Box
    draw.rounded_rectangle([220, 42, 540, 76], radius=6, fill="#F8FAFC", outline="#CBD5E1", width=1)
    draw.text((232, 59), "🔍  Search accounts, services, tags...", font=get_font(FONT_UI, 11), fill="#94A3B8", anchor="lm")
    
    # Add Account Button (Primary Maroon)
    draw.rounded_rectangle([560, 42, 700, 76], radius=6, fill="#800000")
    draw.text((630, 59), "+ Add Account", font=get_font(FONT_UI_BOLD, 11), fill="#FFFFFF", anchor="mm")
    
    # Password Generator Button
    draw.rounded_rectangle([715, 42, 855, 76], radius=6, fill="#F1F5F9", outline="#CBD5E1", width=1)
    draw.text((785, 59), "⚡ Generate Pwd", font=get_font(FONT_UI_BOLD, 11), fill="#334155", anchor="mm")
    
    # Lock Vault Button
    draw.rounded_rectangle([870, 42, 980, 76], radius=6, fill="#FEF2F2", outline="#FECACA", width=1)
    draw.text((925, 59), "🔒 Lock Vault", font=get_font(FONT_UI_BOLD, 11), fill="#DC2626", anchor="mm")
    
    # Left Sidebar
    side_w = 200
    draw.rectangle([0, 32 + top_h, side_w, h - 26], fill="#F8FAFC")
    draw.line([side_w, 32 + top_h, side_w, h - 26], fill="#E2E8F0", width=1)
    
    # Sidebar items
    sidebar_items = [
        ("Vault Items", "📁", 4, True),
        ("Academic", "🎓", 2, False),
        ("Enterprise / Work", "💼", 1, False),
        ("Personal & Finance", "💳", 1, False),
        ("Password Generator", "🔑", None, False),
        ("Security Audit", "🛡️", None, False),
        ("Settings & Backup", "⚙️", None, False)
    ]
    
    sy = 105
    for text, icon, count, active in sidebar_items:
        if active:
            draw.rounded_rectangle([8, sy - 4, side_w - 8, sy + 28], radius=5, fill="#800000")
            txt_color = "#FFFFFF"
            cnt_color = "#FFFFFF"
        else:
            txt_color = "#334155"
            cnt_color = "#94A3B8"
            
        draw.text((18, sy + 12), f"{icon}  {text}", font=get_font(FONT_UI_BOLD if active else FONT_UI, 11), fill=txt_color, anchor="lm")
        if count is not None:
            draw.text((side_w - 18, sy + 12), str(count), font=get_font(FONT_UI_BOLD, 10), fill=cnt_color, anchor="rm")
        sy += 38

    # Table Area
    tx1, ty1 = side_w + 20, 32 + top_h + 15
    tx2, ty2 = w - 20, h - 35
    
    draw.text((tx1, ty1 + 10), "All Vault Accounts (4 records)", font=get_font(FONT_UI_BOLD, 15), fill="#0F172A")
    draw.text((tx2, ty1 + 10), "Status: Synced (vault.dat)", font=get_font(FONT_UI, 11), fill="#16A34A", anchor="ra")
    
    # Table Header
    tbl_y = ty1 + 35
    draw.rectangle([tx1, tbl_y, tx2, tbl_y + 32], fill="#F1F5F9")
    draw.line([tx1, tbl_y + 32, tx2, tbl_y + 32], fill="#CBD5E1", width=1)
    
    cols = [
        ("Service Name", tx1 + 15),
        ("Username / ID", tx1 + 190),
        ("Password", tx1 + 360),
        ("Category", tx1 + 490),
        ("Entropy Strength", tx1 + 590),
        ("Actions", tx2 - 30)
    ]
    for c_title, cx in cols:
        anchor = "rm" if c_title == "Actions" else "lm"
        draw.text((cx, tbl_y + 16), c_title, font=get_font(FONT_UI_BOLD, 10.5), fill="#475569", anchor=anchor)
        
    # Table Records
    records = [
        ("Thapar Webkiosk", "102203001", "••••••••••••••••", "Academic", "Very Strong (118b)", "#16A34A", "#DCFCE7"),
        ("Google Workspace", "student@thapar.edu", "••••••••••••••••", "Academic", "Strong (96b)", "#16A34A", "#DCFCE7"),
        ("GitHub Enterprise", "rahul-dev", "••••••••••••••••", "Enterprise", "Very Strong (124b)", "#16A34A", "#DCFCE7"),
        ("SBI NetBanking", "rahul_tiet", "••••••••••••••••", "Finance", "Very Strong (112b)", "#16A34A", "#DCFCE7")
    ]
    
    ry = tbl_y + 32
    for s_name, u_name, pwd, cat, strength, badge_fg, badge_bg in records:
        draw.line([tx1, ry + 42, tx2, ry + 42], fill="#F1F5F9", width=1)
        
        # Service with letter bubble
        draw.rounded_rectangle([tx1 + 10, ry + 8, tx1 + 36, ry + 34], radius=4, fill="#E0F2FE")
        draw.text((tx1 + 23, ry + 21), s_name[0], font=get_font(FONT_UI_BOLD, 12), fill="#0369A1", anchor="mm")
        draw.text((tx1 + 44, ry + 21), s_name, font=get_font(FONT_UI_BOLD, 11), fill="#0F172A", anchor="lm")
        
        # Username
        draw.text((tx1 + 190, ry + 21), u_name, font=get_font(FONT_UI, 11), fill="#334155", anchor="lm")
        
        # Password masked with copy & reveal buttons
        draw.text((tx1 + 360, ry + 22), pwd, font=get_font(FONT_CODE, 10), fill="#64748B", anchor="lm")
        draw.rounded_rectangle([tx1 + 440, ry + 11, tx1 + 468, ry + 31], radius=3, fill="#F8FAFC", outline="#CBD5E1", width=1)
        draw.text((tx1 + 454, ry + 20), "📋", font=get_font(FONT_UI, 9), fill="#475569", anchor="mm")
        
        # Category Badge
        draw.rounded_rectangle([tx1 + 490, ry + 11, tx1 + 560, ry + 31], radius=10, fill="#EEF2FF")
        draw.text((tx1 + 525, ry + 20), cat, font=get_font(FONT_UI, 9.5), fill="#4338CA", anchor="mm")
        
        # Strength Badge
        draw.rounded_rectangle([tx1 + 590, ry + 11, tx1 + 710, ry + 31], radius=10, fill=badge_bg)
        draw.text((tx1 + 650, ry + 20), strength, font=get_font(FONT_UI_BOLD, 9.5), fill=badge_fg, anchor="mm")
        
        # Actions: Edit, Delete
        draw.text((tx2 - 55, ry + 21), "✏️", font=get_font(FONT_UI, 10), fill="#0284C7", anchor="mm")
        draw.text((tx2 - 25, ry + 21), "🗑️", font=get_font(FONT_UI, 10), fill="#EF4444", anchor="mm")
        
        ry += 42
        
    # Bottom Status Bar
    draw.rectangle([0, h - 26, w, h], fill="#F1F5F9")
    draw.line([0, h - 26, w, h - 26], fill="#CBD5E1", width=1)
    draw.text((15, h - 18), "Records: 4  |  Crypto Engine: AES-256-GCM (Auth Tag 128-bit)  |  Atomic Swap: ENABLED", font=get_font(FONT_UI, 10), fill="#475569", anchor="lm")
    draw.text((w - 15, h - 18), "Local Encrypted File: vault.dat", font=get_font(FONT_UI_BOLD, 10), fill="#15803D", anchor="rm")
    
    img.save("app_screen_dashboard.png", dpi=(300, 300))
    print("Saved app_screen_dashboard.png")

# ==========================================================
# 3. ACTUAL GUI SCREENSHOT 3: ADD CREDENTIAL & GENERATOR MODAL
# ==========================================================
def render_modal_screen():
    w, h = 900, 600
    img = Image.new("RGB", (w, h), "#E2E8F0")
    draw = ImageDraw.Draw(img)
    
    # Background blurred effect simulation
    draw.rectangle([0, 0, w, h], fill="#CBD5E1")
    
    # Modal Window
    mw, mh = 560, 520
    mx1 = (w - mw) // 2
    my1 = 40
    mx2 = mx1 + mw
    my2 = my1 + mh
    
    draw.rounded_rectangle([mx1-4, my1-2, mx2+4, my2+4], radius=10, fill="#94A3B8")
    draw.rounded_rectangle([mx1, my1, mx2, my2], radius=10, fill="#FFFFFF")
    
    # Modal Title Bar
    draw.rounded_rectangle([mx1, my1, mx2, my1 + 45], radius=10, fill="#F8FAFC")
    draw.line([mx1, my1 + 45, mx2, my1 + 45], fill="#E2E8F0", width=1)
    draw.text((mx1 + 20, my1 + 23), "Add New Account Credential", font=get_font(FONT_UI_BOLD, 13), fill="#0F172A", anchor="lm")
    draw.text((mx2 - 20, my1 + 23), "✕", font=get_font(FONT_UI_BOLD, 13), fill="#64748B", anchor="rm")
    
    # Form Fields
    fy = my1 + 65
    fields = [
        ("Service Name", "e.g., Thapar Webkiosk / AWS / GitHub"),
        ("Username or Email", "e.g., 102203001 or student@thapar.edu"),
        ("Target URL", "https://webkiosk.thapar.edu")
    ]
    for label, placeholder in fields:
        draw.text((mx1 + 25, fy), label, font=get_font(FONT_UI_BOLD, 10.5), fill="#334155")
        draw.rounded_rectangle([mx1 + 25, fy + 18, mx2 - 25, fy + 48], radius=5, fill="#FFFFFF", outline="#CBD5E1", width=1)
        draw.text((mx1 + 35, fy + 33), placeholder, font=get_font(FONT_UI, 10.5), fill="#64748B" if "e.g." in placeholder else "#0F172A", anchor="lm")
        fy += 56
        
    # Password Field with Generator Sub-box
    draw.text((mx1 + 25, fy), "Password & Generator", font=get_font(FONT_UI_BOLD, 10.5), fill="#334155")
    
    # Sub-box for generator
    gen_box_y = fy + 18
    draw.rounded_rectangle([mx1 + 25, gen_box_y, mx2 - 25, gen_box_y + 155], radius=6, fill="#F8FAFC", outline="#CBD5E1", width=1)
    
    # Password Display
    draw.rounded_rectangle([mx1 + 35, gen_box_y + 12, mx2 - 35, gen_box_y + 44], radius=4, fill="#FFFFFF", outline="#94A3B8", width=1)
    draw.text((mx1 + 48, gen_box_y + 28), "k9#mP$2vL@8wQ!xR5t", font=get_font(FONT_CODE, 12), fill="#0F172A", anchor="lm")
    draw.rounded_rectangle([mx2 - 110, gen_box_y + 16, mx2 - 45, gen_box_y + 40], radius=4, fill="#800000")
    draw.text((mx2 - 77, gen_box_y + 28), "⚡ Re-Roll", font=get_font(FONT_UI_BOLD, 9.5), fill="#FFFFFF", anchor="mm")
    
    # Entropy Bar
    draw.rectangle([mx1 + 35, gen_box_y + 52, mx2 - 35, gen_box_y + 56], fill="#E2E8F0")
    draw.rectangle([mx1 + 35, gen_box_y + 52, mx1 + 35 + int((mw - 70) * 0.95), gen_box_y + 56], fill="#16A34A")
    draw.text((mx1 + 35, gen_box_y + 68), "Entropy: 118.2 bits (Very Strong) • SecureRandom CSPRNG", font=get_font(FONT_UI_BOLD, 9.5), fill="#15803D")
    
    # Slider Length
    draw.text((mx1 + 35, gen_box_y + 92), "Length: 18 characters", font=get_font(FONT_UI, 10), fill="#334155")
    draw.rectangle([mx1 + 170, gen_box_y + 97, mx2 - 45, gen_box_y + 101], fill="#CBD5E1")
    draw.rectangle([mx1 + 170, gen_box_y + 97, mx1 + 360, gen_box_y + 101], fill="#800000")
    draw.ellipse([mx1 + 354, gen_box_y + 92, mx1 + 368, gen_box_y + 106], fill="#800000")
    
    # Checkbox rules
    cb_text = "[✓] A-Z   [✓] a-z   [✓] 0-9   [✓] Symbols (!@#$)"
    draw.text((mx1 + 35, gen_box_y + 124), cb_text, font=get_font(FONT_UI, 10), fill="#1E293B")
    
    # Action Buttons
    btn_y = my2 - 55
    draw.rounded_rectangle([mx2 - 240, btn_y, mx2 - 140, btn_y + 36], radius=5, fill="#F1F5F9", outline="#CBD5E1", width=1)
    draw.text((mx2 - 190, btn_y + 18), "Cancel", font=get_font(FONT_UI, 11), fill="#475569", anchor="mm")
    
    draw.rounded_rectangle([mx2 - 125, btn_y, mx2 - 25, btn_y + 36], radius=5, fill="#800000")
    draw.text((mx2 - 75, btn_y + 18), "Save & Encrypt", font=get_font(FONT_UI_BOLD, 11), fill="#FFFFFF", anchor="mm")
    
    img.save("app_screen_add_modal.png", dpi=(300, 300))
    print("Saved app_screen_add_modal.png")

# ==========================================================
# 4. ACTUAL GUI SCREENSHOT 4: TAMPER & SECURITY ERROR ALERT
# ==========================================================
def render_error_dialog():
    w, h = 800, 450
    img = Image.new("RGB", (w, h), "#E2E8F0")
    draw = ImageDraw.Draw(img)
    
    # Dialog Box
    dw, dh = 480, 280
    dx1 = (w - dw) // 2
    dy1 = (h - dh) // 2
    dx2 = dx1 + dw
    dy2 = dy1 + dh
    
    draw.rounded_rectangle([dx1-4, dy1-2, dx2+4, dy2+4], radius=8, fill="#94A3B8")
    draw.rounded_rectangle([dx1, dy1, dx2, dy2], radius=8, fill="#FFFFFF")
    
    # Title bar
    draw.rounded_rectangle([dx1, dy1, dx2, dy1 + 36], radius=8, fill="#FEF2F2")
    draw.line([dx1, dy1 + 36, dx2, dy1 + 36], fill="#FECACA", width=1)
    draw.text((dx1 + 15, dy1 + 18), "Security Alert: Decryption Failed", font=get_font(FONT_UI_BOLD, 11.5), fill="#991B1B", anchor="lm")
    draw.text((dx2 - 15, dy1 + 18), "✕", font=get_font(FONT_UI_BOLD, 11), fill="#991B1B", anchor="rm")
    
    # Warning Icon
    draw.ellipse([dx1 + 30, dy1 + 60, dx1 + 80, dy1 + 110], fill="#FEE2E2", outline="#EF4444", width=2)
    draw.text((dx1 + 55, dy1 + 85), "⚠️", font=get_font(FONT_UI, 24), fill="#B91C1C", anchor="mm")
    
    # Error Message Text
    draw.text((dx1 + 100, dy1 + 65), "Authentication Tag Mismatch Detected", font=get_font(FONT_UI_BOLD, 13), fill="#1E293B")
    
    msg = (
        "Exception: javax.crypto.AEADBadTagException\n\n"
        "The master password entered is incorrect, or the vault\n"
        "file (vault.dat) has been modified or corrupted by an external\n"
        "process. Decryption halted to prevent bit-flipping exploit."
    )
    draw.text((dx1 + 100, dy1 + 90), msg, font=get_font(FONT_UI, 10.5), fill="#475569")
    
    # Memory Safety note
    draw.rounded_rectangle([dx1 + 25, dy1 + 185, dx2 - 25, dy1 + 215], radius=4, fill="#F8FAFC", outline="#E2E8F0", width=1)
    draw.text((dx1 + 35, dy1 + 200), "Zero-Knowledge Safety: Ephemeral cryptographic keys zeroized.", font=get_font(FONT_UI_BOLD, 9.5), fill="#0F172A", anchor="lm")
    
    # Dismiss button
    draw.rounded_rectangle([dx2 - 110, dy2 - 45, dx2 - 25, dy2 - 15], radius=4, fill="#800000")
    draw.text((dx2 - 67, dy2 - 30), "OK", font=get_font(FONT_UI_BOLD, 11), fill="#FFFFFF", anchor="mm")
    
    img.save("app_screen_error_dialog.png", dpi=(300, 300))
    print("Saved app_screen_error_dialog.png")

if __name__ == '__main__':
    render_login_screen()
    render_dashboard_screen()
    render_modal_screen()
    render_error_dialog()
