import re
import os

with open('build_perfect_final_report.py', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add add_figure definition right after add_hyperlink
add_figure_code = '''
def add_figure(doc, img_path, caption, width_in=5.8):
    if os.path.exists(img_path):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(4)
        run = p.add_run()
        run.add_picture(img_path, width=Inches(width_in))
        add_p(doc, caption, italic=True, font_size=10, space_before=2, space_after=10, align=WD_ALIGN_PARAGRAPH.CENTER)
'''

if 'def add_figure' not in content:
    target = 'def build_perfect_report():'
    content = content.replace(target, add_figure_code + '\n' + target)

# 2. Insert Figure 2.1 in 2.1 System Architecture
old_arch_text = '''add_h2(doc, "2.1 System Architecture")
    add_p(doc,
        "SecureVault is structured according to a strict multi-tier, modular enterprise architecture designed around the principle of "
        "Cryptographic Separation of Concerns. The system isolates user presentation logic from business orchestration, cryptographic operations, "
        "and physical storage routines. Table 2.1 specifies the enterprise tier hierarchy and component responsibilities."
    )'''

new_arch_text = '''add_h2(doc, "2.1 System Architecture")
    add_p(doc,
        "SecureVault is structured according to a strict multi-tier, modular enterprise architecture designed around the principle of "
        "Cryptographic Separation of Concerns. The system isolates user presentation logic from business orchestration, cryptographic operations, "
        "and physical storage routines. Figure 2.1 illustrates the architectural layers and component interactions, while Table 2.1 specifies "
        "the enterprise tier hierarchy and component responsibilities."
    )
    add_figure(doc, "diagram_architecture_clean.png", "Figure 2.1: Multi-Tier Layered Architecture of SecureVault (Separation between Presentation, Service, Cryptographic Engine, and Storage)", width_in=6.0)'''

if old_arch_text in content:
    content = content.replace(old_arch_text, new_arch_text)
else:
    print("Warning: old_arch_text not matched exactly, checking regex...")
    content = re.sub(
        r'add_h2\(doc,\s*"2\.1 System Architecture"\)\s*add_p\(doc,.*?"and physical storage routines\. Table 2\.1 specifies the enterprise tier hierarchy and component responsibilities\."\s*\)',
        new_arch_text,
        content,
        flags=re.DOTALL
    )

# 3. Insert Figure 2.2 in 2.3 Class Design
old_class_text = '''add_h2(doc, "2.3 Class Design (3-Compartment Class Specifications)")
    add_p(doc,
        "Tables 2.3 through 2.5 provide the formal 3-compartment UML Class specifications detailing attributes, "
        "operations, visibility modifiers (- private, + public), and entity relationships."
    )'''

new_class_text = '''add_h2(doc, "2.3 Class Design (3-Compartment Class Specifications)")
    add_p(doc,
        "Figure 2.2 provides the formal UML Class Diagram detailing the Object-Oriented domain entities, cryptographic services, visibility "
        "modifiers, and associations governing SecureVault. Tables 2.3 through 2.5 provide the detailed 3-compartment class specifications."
    )
    add_figure(doc, "diagram_class_clean.png", "Figure 2.2: Formal UML Class Diagram of SecureVault (3-Compartment Class Specifications, Visibility Modifiers, Composition & Dependencies)", width_in=6.0)'''

if old_class_text in content:
    content = content.replace(old_class_text, new_class_text)
else:
    print("Warning: old_class_text not matched exactly, checking regex...")
    content = re.sub(
        r'add_h2\(doc,\s*"2\.3 Class Design.*?"\)\s*add_p\(doc,.*?"operations, visibility modifiers.*?"\s*\)',
        new_class_text,
        content,
        flags=re.DOTALL
    )

# 4. Insert Figure 2.3 in 2.4 Activity Flow
old_act_text = '''add_h2(doc, "2.4 Activity Flow (Runtime Execution & Security Checks)")
    add_p(doc,
        "Table 2.4 specifies the step-by-step activity flow and security decision checkpoints governing the application "
        "lifecycle during unlock, credential modification, and atomic shutdown."
    )'''

new_act_text = '''add_h2(doc, "2.4 Activity Flow (Runtime Execution & Security Checks)")
    add_p(doc,
        "Figure 2.3 illustrates the runtime control flow during application startup, master key derivation, authentication verification, "
        "and record insertion, including the AEADBadTagException security checkpoint. Table 2.4 specifies the sequential activity flow "
        "and security checkpoints in matrix form."
    )
    add_figure(doc, "diagram_activity_clean.png", "Figure 2.3: Cryptographic Activity Diagram (AES-256-GCM AEAD Verification, Zeroization Exception Branch, and Atomic Commit Pipeline)", width_in=5.4)'''

if old_act_text in content:
    content = content.replace(old_act_text, new_act_text)
else:
    print("Warning: old_act_text not matched exactly, checking regex...")
    content = re.sub(
        r'add_h2\(doc,\s*"2\.4 Activity Flow.*?"\)\s*add_p\(doc,.*?"lifecycle during unlock, credential modification, and atomic shutdown\."\s*\)',
        new_act_text,
        content,
        flags=re.DOTALL
    )

# 5. Insert Screenshots in Chapter 4
# 4.1 Login screen
old_w1 = '''add_h2(doc, "4.1 Master Vault Authentication Window Layout")
    add_p(doc,
        "Figure 4.1 illustrates the startup window layout of the SecureVault application, constructed using native Microsoft Word "
        "layout containers. The application locates the local binary container (vault.dat), displays its cryptographic specifications "
        "(AES-256-GCM, 600,000 PBKDF2 rounds), and prompts the user for their master passphrase via a masked secure input component."
    )'''

new_w1 = '''add_h2(doc, "4.1 Master Vault Authentication Window Layout")
    add_p(doc,
        "Figure 4.1 illustrates the startup authentication screen of the SecureVault application. The application locates the local binary "
        "container (vault.dat), displays its cryptographic specifications (AES-256-GCM, 600,000 PBKDF2 rounds), and prompts the user for their "
        "master passphrase via a masked secure input component."
    )
    add_figure(doc, "app_screen_login.png", "Figure 4.1: SecureVault Master Vault Authentication Screen", width_in=5.5)'''

if old_w1 in content:
    content = content.replace(old_w1, new_w1)

# 4.2 Dashboard screen
old_w2 = '''add_h2(doc, "4.2 Main Application Dashboard & Credential Management Interface")
    add_p(doc,
        "Figure 4.2 details the primary operational dashboard presented after successful GCM authentication. "
        "It features live search filtering, category badges, dynamic entropy evaluation, and one-click clipboard copying."
    )'''

new_w2 = '''add_h2(doc, "4.2 Main Application Dashboard & Credential Management Interface")
    add_p(doc,
        "Figure 4.2 showcases the operational dashboard presented upon successful master authentication and GCM tag verification. "
        "It features real-time search filtering, category badges, dynamic entropy evaluation tags, and one-click credential actions."
    )
    add_figure(doc, "app_screen_dashboard.png", "Figure 4.2: Main Application Dashboard & Credential Management Interface", width_in=5.8)'''

if old_w2 in content:
    content = content.replace(old_w2, new_w2)

# 4.3 Add Modal
old_w3 = '''add_h2(doc, "4.3 Add Credential & CSPRNG Password Generator Modal Layout")
    add_p(doc,
        "Figure 4.3 showcases the dialog container for adding credentials and generating high-entropy passwords. "
        "Users can customize password length and character pools (uppercase, lowercase, digits, symbols) with live Shannon entropy calculation."
    )'''

new_w3 = '''add_h2(doc, "4.3 Add Credential & CSPRNG Password Generator Modal Layout")
    add_p(doc,
        "Figure 4.3 details the credential insertion dialog featuring the built-in CSPRNG password generator. Users can toggle character pools "
        "(uppercase, lowercase, numeric, symbols) and observe live Shannon entropy calculations."
    )
    add_figure(doc, "app_screen_add_modal.png", "Figure 4.3: Add Credential Modal with Integrated CSPRNG Password Generator & Entropy Meter", width_in=5.4)'''

if old_w3 in content:
    content = content.replace(old_w3, new_w3)

# 4.4 Tamper Alert
old_w4 = '''add_h2(doc, "4.4 Tamper Alert & AEADBadTagException Security Dialog Layout")
    add_p(doc,
        "Figure 4.4 details the security alert dialog triggered when an incorrect master password is submitted or when the binary ciphertext "
        "is tampered with on disk, resulting in an AEADBadTagException."
    )'''

new_w4 = '''add_h2(doc, "4.4 Tamper Alert & AEADBadTagException Security Dialog Layout")
    add_p(doc,
        "Figure 4.4 illustrates the security alert triggered when an incorrect passphrase is submitted, or when an adversary tampers with a single bit "
        "of the binary ciphertext on disk, demonstrating AEAD cryptographic integrity enforcement."
    )
    add_figure(doc, "app_screen_error_dialog.png", "Figure 4.4: Tamper Alert & AEADBadTagException Security Dialog", width_in=5.2)'''

if old_w4 in content:
    content = content.replace(old_w4, new_w4)

with open('build_perfect_final_report.py', 'w', encoding='utf-8') as f:
    f.write(content)

print("build_perfect_final_report.py updated successfully!")
