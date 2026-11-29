with open('build_perfect_final_report.py', 'r', encoding='utf-8') as f:
    text = f.read()

# 4.2
t2_old = '''    add_h2(doc, "4.2 Main Dashboard & Credential Manager Layout")
    add_p(doc,
        "Figure 4.2 details the primary operational dashboard presented after successful GCM authentication. "
        "It integrates category navigation, real-time search filtering, and a data table rendering masked credentials with "
        "one-click clipboard copy triggers and quantitative Shannon entropy indicators."
    )'''

t2_new = '''    add_h2(doc, "4.2 Main Dashboard & Credential Manager Layout")
    add_p(doc,
        "Figure 4.2 details the primary operational dashboard presented after successful GCM authentication. "
        "It integrates category navigation, real-time search filtering, and a data table rendering masked credentials with "
        "one-click clipboard copy triggers and quantitative Shannon entropy indicators."
    )
    add_figure(doc, "app_screen_dashboard.png", "Figure 4.2: Main Application Dashboard & Credential Management Interface", width_in=5.8)'''

if t2_old in text:
    text = text.replace(t2_old, t2_new)
    print("Replaced 4.2 successfully!")
else:
    print("Failed to match 4.2!")

# 4.3
t3_old = '''    add_h2(doc, "4.3 Add Credential & Password Generator Modal Layout")
    add_p(doc,
        "Figure 4.3 showcases the dialog container for adding credentials and generating high-entropy passwords with custom length "
        "and character pools using the CSPRNG engine."
    )'''

t3_new = '''    add_h2(doc, "4.3 Add Credential & Password Generator Modal Layout")
    add_p(doc,
        "Figure 4.3 showcases the dialog container for adding credentials and generating high-entropy passwords with custom length "
        "and character pools using the CSPRNG engine."
    )
    add_figure(doc, "app_screen_add_modal.png", "Figure 4.3: Add Credential Modal with Integrated CSPRNG Password Generator & Entropy Meter", width_in=5.4)'''

if t3_old in text:
    text = text.replace(t3_old, t3_new)
    print("Replaced 4.3 successfully!")
else:
    print("Failed to match 4.3!")

# 4.4
t4_old = '''    add_h2(doc, "4.4 Error Handling & Tamper Alert Dialog Layout")
    add_p(doc,
        "Figure 4.4 details the security alert dialog triggered when an incorrect master password is submitted, or when an external "
        "process attempts a bit-flipping attack modifying ciphertext inside vault.dat."
    )'''

t4_new = '''    add_h2(doc, "4.4 Error Handling & Tamper Alert Dialog Layout")
    add_p(doc,
        "Figure 4.4 details the security alert dialog triggered when an incorrect master password is submitted, or when an external "
        "process attempts a bit-flipping attack modifying ciphertext inside vault.dat."
    )
    add_figure(doc, "app_screen_error_dialog.png", "Figure 4.4: Tamper Alert & AEADBadTagException Security Dialog", width_in=5.2)'''

if t4_old in text:
    text = text.replace(t4_old, t4_new)
    print("Replaced 4.4 successfully!")
else:
    print("Failed to match 4.4!")

with open('build_perfect_final_report.py', 'w', encoding='utf-8') as f:
    f.write(text)

print("Saved build_perfect_final_report.py")
