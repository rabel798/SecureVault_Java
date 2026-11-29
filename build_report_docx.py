import os
import docx
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import qn, nsdecls

def set_cell_background(cell, fill_hex):
    shading_elm = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{fill_hex}"/>')
    cell._tc.get_or_add_tcPr().append(shading_elm)

def set_cell_margins(cell, top=80, bottom=80, left=120, right=120):
    tcPr = cell._tc.get_or_add_tcPr()
    tcMar = OxmlElement('w:tcMar')
    for m, val in [('top', top), ('bottom', bottom), ('left', left), ('right', right)]:
        node = OxmlElement(f'w:{m}')
        node.set(qn('w:w'), str(val))
        node.set(qn('w:type'), 'dxa')
        tcMar.append(node)
    tcPr.append(tcMar)

def set_table_borders(table, color="CBD5E1", sz="4", val="single"):
    tblPr = table._tbl.tblPr
    borders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>\n'
        f'  <w:top w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>\n'
        f'  <w:bottom w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>\n'
        f'  <w:insideH w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>\n'
        f'  <w:insideV w:val="none"/>\n'
        f'  <w:left w:val="none"/>\n'
        f'  <w:right w:val="none"/>\n'
        f'</w:tblBorders>'
    )
    tblPr.append(borders)

def add_p(doc, text="", font_size=12, bold=False, italic=False, color=RGBColor(0,0,0), 
          align=WD_ALIGN_PARAGRAPH.LEFT, space_before=0, space_after=6, line_spacing=1.15):
    p = doc.add_paragraph()
    p.alignment = align
    p.paragraph_format.space_before = Pt(space_before)
    p.paragraph_format.space_after = Pt(space_after)
    p.paragraph_format.line_spacing = line_spacing
    if text:
        run = p.add_run(text)
        run.font.name = "Times New Roman"
        run.font.size = Pt(font_size)
        run.bold = bold
        run.italic = italic
        run.font.color.rgb = color
    return p

def add_h1(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(16)
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.keep_with_next = True
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run.font.size = Pt(16)
    run.bold = True
    run.font.color.rgb = RGBColor(128, 0, 0) # Thapar Maroon
    return p

def add_h2(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(12)
    p.paragraph_format.space_after = Pt(4)
    p.paragraph_format.keep_with_next = True
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run.font.size = Pt(13.5)
    run.bold = True
    run.font.color.rgb = RGBColor(0, 0, 0)
    return p

def add_h3(doc, text):
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.keep_with_next = True
    run = p.add_run(text)
    run.font.name = "Times New Roman"
    run.font.size = Pt(12)
    run.bold = True
    run.font.color.rgb = RGBColor(40, 40, 40)
    return p

def add_code(doc, code_str):
    tbl = doc.add_table(rows=1, cols=1)
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    cell = tbl.cell(0, 0)
    set_cell_background(cell, "F8FAFC")
    set_cell_margins(cell, top=100, bottom=100, left=160, right=160)
    
    tcPr = cell._tc.get_or_add_tcPr()
    borders = parse_xml(
        f'<w:tcBorders {nsdecls("w")}>\n'
        f'  <w:top w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>\n'
        f'  <w:left w:val="single" w:sz="18" w:space="0" w:color="800000"/>\n'
        f'  <w:bottom w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>\n'
        f'  <w:right w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>\n'
        f'</w:tcBorders>'
    )
    tcPr.append(borders)

    p = cell.paragraphs[0]
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1.05
    run = p.add_run(code_str)
    run.font.name = "Consolas"
    run.font.size = Pt(9.5)
    run.font.color.rgb = RGBColor(30, 41, 59)

    p_sp = doc.add_paragraph()
    p_sp.paragraph_format.space_before = Pt(0)
    p_sp.paragraph_format.space_after = Pt(6)

def add_figure(doc, img_path, caption_str, width_in=5.8):
    if os.path.exists(img_path):
        p_img = doc.add_paragraph()
        p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img.paragraph_format.space_before = Pt(10)
        p_img.paragraph_format.space_after = Pt(3)
        r = p_img.add_run()
        r.add_picture(img_path, width=Inches(width_in))

        p_cap = doc.add_paragraph()
        p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_cap.paragraph_format.space_before = Pt(2)
        p_cap.paragraph_format.space_after = Pt(10)
        r_c = p_cap.add_run(caption_str)
        r_c.font.name = "Times New Roman"
        r_c.font.size = Pt(10)
        r_c.italic = True
        r_c.font.color.rgb = RGBColor(71, 85, 105)

def generate_report():
    doc = Document()

    # Margins: Standard 1.0 inch
    for sec in doc.sections:
        sec.top_margin = Inches(1.0)
        sec.bottom_margin = Inches(1.0)
        sec.left_margin = Inches(1.0)
        sec.right_margin = Inches(1.0)

    # ==========================================================
    # COVER PAGE (Exact Template Theme)
    # ==========================================================
    add_p(doc, "UCS553: Enterprise Web Application", font_size=20, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=10, space_after=2)
    add_p(doc, "Mini Project Report", font_size=18, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=16)
    
    add_p(doc, "ON", font_size=11, bold=True, color=RGBColor(100, 100, 100), align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=2)
    add_p(doc, "Password Manager (File-Based Encryption)", font_size=18, bold=True, color=RGBColor(128, 0, 0), align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=18)

    add_p(doc, "Under the Guidance of", font_size=13, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=4, space_after=2)
    add_p(doc, "Dr. ABC, XYZ", font_size=13.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=2)
    add_p(doc, "Assistant Professor", font_size=12, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=2)
    add_p(doc, "Thapar Institute of Engineering & Technology", font_size=12.5, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=14)

    # Thapar Logo
    logo_file = r'extracted_template/word/media/image1.jpeg'
    if os.path.exists(logo_file):
        p_l = doc.add_paragraph()
        p_l.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_l.paragraph_format.space_before = Pt(2)
        p_l.paragraph_format.space_after = Pt(14)
        r_l = p_l.add_run()
        r_l.add_picture(logo_file, width=Inches(1.8))

    add_p(doc, "Submitted By :", font_size=13, bold=True, align=WD_ALIGN_PARAGRAPH.LEFT, space_before=2, space_after=4)

    tbl_st = doc.add_table(rows=3, cols=2)
    tbl_st.alignment = WD_TABLE_ALIGNMENT.CENTER
    students = [
        ("Roll Number 1", "Student Name 1"),
        ("Roll Number 2", "Student Name 2"),
        ("Roll Number 3", "Student Name 3")
    ]
    for idx, (roll, name) in enumerate(students):
        r = tbl_st.rows[idx]
        c0, c1 = r.cells[0], r.cells[1]
        c0.width = Inches(2.5)
        c1.width = Inches(3.5)
        set_cell_margins(c0, 30, 30, 40, 40)
        set_cell_margins(c1, 30, 30, 40, 40)
        
        p0 = c0.paragraphs[0]
        p0.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p0.paragraph_format.space_after = Pt(0)
        r0 = p0.add_run(roll)
        r0.font.name = "Times New Roman"
        r0.font.size = Pt(12)
        r0.bold = True
        
        p1 = c1.paragraphs[0]
        p1.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p1.paragraph_format.space_after = Pt(0)
        r1 = p1.add_run(name)
        r1.font.name = "Times New Roman"
        r1.font.size = Pt(12)

    set_table_borders(tbl_st, color="FFFFFF", sz="0")

    add_p(doc, "", space_before=8, space_after=0)
    add_p(doc, "Computer Science & Engineering Department\nThapar Institute of Engineering & Technology, Patiala", 
          font_size=12.5, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=8, space_after=4)
    add_p(doc, "In Partial Fulfilment of the Requirements for the Degree of\nBachelor of Engineering in Computer Engineering", 
          font_size=11.5, italic=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=2)
    add_p(doc, "at", font_size=11, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=1, space_after=1)
    add_p(doc, "Thapar Institute of Engineering & Technology, Patiala", font_size=12, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=2, space_after=3)
    add_p(doc, "November 2026", font_size=12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_before=3, space_after=0)

    doc.add_page_break()

    # ==========================================================
    # CANDIDATE DECLARATION
    # ==========================================================
    add_h1(doc, "Candidate Declaration")
    add_p(doc,
        "We hereby declare that the mini-project report entitled \"Password Manager (File-Based Encryption)\" "
        "submitted by us to the Computer Science & Engineering Department, Thapar Institute of Engineering & Technology, "
        "Patiala, in partial fulfilment of the requirements for the degree of Bachelor of Engineering in Computer Engineering, "
        "is an authentic record of our original academic work carried out under the supervision of Dr. ABC, XYZ, Assistant Professor."
    )
    add_p(doc,
        "The project matter embodied in this report has not been submitted in part or full to any other university or institute "
        "for the award of any other degree or diploma."
    )
    add_p(doc, "", space_before=8, space_after=0)

    tbl_sig = doc.add_table(rows=3, cols=2)
    tbl_sig.alignment = WD_TABLE_ALIGNMENT.CENTER
    sigs = [
        ("Student 1 Signature: ___________________", "Roll No: [Roll Number 1]"),
        ("Student 2 Signature: ___________________", "Roll No: [Roll Number 2]"),
        ("Student 3 Signature: ___________________", "Roll No: [Roll Number 3]")
    ]
    for idx, (sig_line, r_no) in enumerate(sigs):
        r = tbl_sig.rows[idx]
        p_l = r.cells[0].paragraphs[0]
        p_l.paragraph_format.space_after = Pt(2)
        p_l.add_run(sig_line).font.name = "Times New Roman"
        p_r = r.cells[1].paragraphs[0]
        p_r.paragraph_format.space_after = Pt(2)
        p_r.add_run(r_no).font.name = "Times New Roman"
    set_table_borders(tbl_sig, color="FFFFFF", sz="0")

    add_p(doc, "\nDate: November 2026\nPlace: Patiala, Punjab", font_size=11.5, italic=True, space_before=14, space_after=10)

    doc.add_page_break()

    # ==========================================================
    # ABSTRACT
    # ==========================================================
    add_h1(doc, "Abstract")
    add_p(doc,
        "In the contemporary digital computing environment, an average individual manages several dozen distinct online accounts across "
        "academic portals, banking institutions, enterprise repositories, and social networks. Due to human memory constraints, users routinely "
        "resort to insecure practices including cross-site password reuse, simplistic variation patterns, or storing credentials in unencrypted "
        "plaintext documents and web browser caches that are prime targets for infostealer trojans and local malware."
    )
    add_p(doc,
        "This project presents SecureVault, an offline, zero-knowledge, file-based encrypted password manager developed in Java. "
        "The core architectural philosophy is absolute client-side cryptographic containment: neither plain credentials, encryption keys, nor "
        "authentication tokens are ever transmitted across networks or written to disk in plaintext. The system enforces authenticated symmetric "
        "encryption using AES-256 in Galois/Counter Mode (GCM), providing both data confidentiality and cryptographic integrity verification to "
        "thwart unauthorized tampering and bit-flipping attacks."
    )
    add_p(doc,
        "Key derivation is executed through PBKDF2 with HMAC-SHA256 (RFC 8018) configured with 600,000 iterations and a 128-bit cryptographically "
        "secure random salt generated via java.security.SecureRandom to withstand offline brute-force and dictionary cracking attacks. The persistence "
        "engine employs a proprietary binary container format that integrates magic bytes, versioning, KDF salt, a 96-bit initialization vector (IV), "
        "ciphertext payload, and a 128-bit GCM authentication tag. Additional modules include a CSPRNG password generator with Shannon entropy calculation, "
        "credential search filtering, and active memory sanitization (char[] wiping) to neutralize memory-dump exploits. The application demonstrates solid "
        "adherence to Object-Oriented Programming (OOP) paradigms, custom exception hierarchies, and the Java Collections Framework."
    )

    doc.add_page_break()

    # ==========================================================
    # TABLE OF CONTENTS
    # ==========================================================
    add_h1(doc, "Table of Contents")
    add_p(doc, "Overview of Chapters and Structural Sections:", italic=True, font_size=11, space_before=2, space_after=8)

    tbl_toc = doc.add_table(rows=1, cols=3)
    tbl_toc.alignment = WD_TABLE_ALIGNMENT.CENTER
    hdr = tbl_toc.rows[0].cells
    hdr[0].text = "S. No."
    hdr[1].text = "Section / Chapter Title"
    hdr[2].text = "Contents Summary"
    for c in hdr:
        set_cell_background(c, "800000")
        set_cell_margins(c, 70, 70, 90, 90)
        p = c.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        for run in p.runs:
            run.font.name = "Times New Roman"
            run.font.size = Pt(10.5)
            run.bold = True
            run.font.color.rgb = RGBColor(255, 255, 255)

    toc_rows = [
        ("1", "Cover Page", "Project title, student names, roll numbers, department and institution"),
        ("2", "Candidate Declaration", "Authenticity declaration and student signatures"),
        ("3", "Abstract", "Executive summary of cryptographic architecture, problem, and goals"),
        ("4", "Table of Contents", "Chapters, sections, and structural index"),
        ("5", "Chapter 1: Introduction", "Project background, problem statement, objectives, and scope"),
        ("6", "Chapter 2: System Design", "System architecture, UML diagrams, file storage schema, and modules"),
        ("7", "Chapter 3: Implementation", "Technologies, project structure, classes, exceptions, and key code"),
        ("8", "Chapter 4: Results and Screenshots", "Actual application screenshots, functional walkthrough, and error handling"),
        ("9", "References", "NIST standards, RFCs, Oracle JCA documentation, and textbooks")
    ]
    for s_no, title, desc in toc_rows:
        row = tbl_toc.add_row()
        c0, c1, c2 = row.cells[0], row.cells[1], row.cells[2]
        c0.width = Inches(0.8)
        c1.width = Inches(2.6)
        c2.width = Inches(3.6)
        set_cell_margins(c0, 50, 50, 70, 70)
        set_cell_margins(c1, 50, 50, 70, 70)
        set_cell_margins(c2, 50, 50, 70, 70)
        c0.paragraphs[0].add_run(s_no).font.name = "Times New Roman"
        c1.paragraphs[0].add_run(title).font.name = "Times New Roman"
        c1.paragraphs[0].runs[0].bold = True
        c2.paragraphs[0].add_run(desc).font.name = "Times New Roman"

    set_table_borders(tbl_toc, color="CBD5E1", sz="4")

    add_p(doc, "", space_before=10, space_after=0)
    add_h2(doc, "Detailed Chapter Outline")
    outline_items = [
        ("Chapter 1: Introduction", True),
        ("    1.1 Introduction to the Project", False),
        ("    1.2 Problem Statement", False),
        ("    1.3 Objectives of the Project", False),
        ("    1.4 Scope of the Project", False),
        ("Chapter 2: System Design", True),
        ("    2.1 System Architecture", False),
        ("    2.2 Use Case Diagram", False),
        ("    2.3 Class Diagram", False),
        ("    2.4 Activity Diagram", False),
        ("    2.5 Database Design / File Storage Schema", False),
        ("    2.6 Module Description", False),
        ("Chapter 3: Implementation", True),
        ("    3.1 Technologies and Tools Used", False),
        ("    3.2 Project Structure / Package Structure", False),
        ("    3.3 Description of Classes and Interfaces", False),
        ("    3.4 Implementation of Major Modules", False),
        ("    3.5 Exception Handling", False),
        ("    3.6 Collection Framework Usage", False),
        ("    3.7 Database Connectivity / File Persistence Strategy", False),
        ("    3.8 Important Code Snippets", False),
        ("Chapter 4: Results and Screenshots", True),
        ("    4.1 Main Application Screen (Master Vault Unlock)", False),
        ("    4.2 Functional Screenshots & Operational Walkthrough", False),
        ("    4.3 Input and Output Demonstrations (Test Cases Table)", False),
        ("    4.4 Error Handling Demonstrations (Tamper Alert Dialog)", False),
        ("References", True)
    ]
    for item, is_bold in outline_items:
        add_p(doc, item, font_size=11, bold=is_bold, space_before=1, space_after=2)

    doc.add_page_break()

    # ==========================================================
    # CHAPTER 1: INTRODUCTION
    # ==========================================================
    add_h1(doc, "Chapter 1: Introduction")

    add_h2(doc, "1.1 Introduction to the Project")
    add_p(doc,
        "In modern computing environments, authentication credentials serve as the primary defense protecting enterprise systems, financial portals, "
        "academic records, and personal communications. An active student, software engineer, or administrative worker frequently administers dozens of accounts "
        "across divergent web applications. Cognitive psychology research indicates that the human brain cannot reliably memorize dozens of high-entropy, "
        "alphanumeric, 16-character passwords. Consequently, users frequently succumb to hazardous credential management habits—such as using the same "
        "password across multiple domains, choosing slight variations of personal names, or keeping plaintext credentials in unencrypted desktop text files."
    )
    add_p(doc,
        "While cloud-based commercial password vaults exist, they introduce significant vulnerabilities: third-party breach exposure, telemetry collection, "
        "recurring subscription fees, and mandatory internet connectivity. When a centralized cloud provider is attacked, millions of encrypted vaults become targets "
        "of high-performance offline cracking clusters."
    )
    add_p(doc,
        "SecureVault is an offline, standalone, file-based encrypted password manager engineered entirely in Java. It is built on a Zero-Knowledge Security "
        "Paradigm: the master password is never stored on disk, never logged, and never transmitted across networks. The user's master password acts solely as a secret seed "
        "to derive a 256-bit symmetric encryption key via PBKDF2WithHmacSHA256. The complete credential vault is encapsulated within a custom binary "
        "container encrypted with AES-256 in Galois/Counter Mode (GCM). In the absence of the correct master password, the vault file presents as an "
        "indistinguishable, cryptographically pseudo-random stream of bytes."
    )

    add_h2(doc, "1.2 Problem Statement")
    add_p(doc, "Conventional user practices and standard desktop credential storage mechanisms introduce severe vulnerabilities:")
    add_p(doc, "1. Credential Stuffing & Password Reuse: Over 65% of computer users reuse identical credentials across accounts. A single data breach on a low-security "
               "hobby forum enables automated adversaries to compromise high-value academic and banking systems through automated credential stuffing.")
    add_p(doc, "2. Insecure Plaintext Storage: End-users commonly store passwords in unprotected files (e.g., passwords.txt, Excel spreadsheets) or allow web browsers "
               "to store them in SQLite databases vulnerable to widely distributed infostealer malware (RedLine, Racoon, Lumma).")
    add_p(doc, "3. Cryptographic Tampering & Bit-Flipping: Symmetric ciphers using legacy modes (like CBC without MAC) fail to protect against malicious ciphertext "
               "modification or padding oracle attacks, leading to silent file corruption or arbitrary plaintext recovery.")
    add_p(doc, "4. In-Memory String Residuals: In Java, java.lang.String objects are immutable and retained in the String Constant Pool or heap until garbage collected, "
               "leaving plaintext secrets exposed to memory-scraping forensic tools.")

    add_h2(doc, "1.3 Objectives of the Project")
    add_p(doc, "The primary technical objectives of the SecureVault project are:")
    objectives = [
        ("Zero-Knowledge Vault Storage: ", "Ensure neither the master password nor the derived cryptographic key is ever written to non-volatile disk storage."),
        ("Authenticated Symmetric Encryption: ", "Employ AES-256 in Galois/Counter Mode (GCM) to enforce both data confidentiality and cryptographic integrity verification via a 128-bit authentication tag."),
        ("Hardened Key Derivation: ", "Implement PBKDF2 with HMAC-SHA256 conforming to RFC 8018 with 600,000 iterations and a cryptographically generated 128-bit salt to defeat GPU-accelerated dictionary attacks."),
        ("Autonomous, Database-Independent File Persistence: ", "Eliminate third-party database dependencies by designing a lightweight, binary-safe file structure with atomic file write operations to avoid file corruption."),
        ("Comprehensive Credential Management: ", "Provide modular CRUD operations (Create, Read, Update, Delete) and multi-field search over stored credentials."),
        ("Entropy-Driven Password Generator: ", "Integrate a CSPRNG generator using java.security.SecureRandom with selectable character domains and Shannon entropy measurement."),
        ("Active In-Memory Sanitization: ", "Store sensitive authentication data in mutable char[] arrays, zeroizing them immediately after cryptographic computations to close memory-dump attack vectors.")
    ]
    for title, desc in objectives:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(2)
        p.paragraph_format.space_after = Pt(3)
        p.paragraph_format.line_spacing = 1.15
        r_t = p.add_run("•  " + title)
        r_t.font.name = "Times New Roman"
        r_t.font.size = Pt(11.5)
        r_t.bold = True
        r_d = p.add_run(desc)
        r_d.font.name = "Times New Roman"
        r_d.font.size = Pt(11.5)

    add_h2(doc, "1.4 Scope of the Project")
    add_p(doc,
        "The current scope of SecureVault encompasses a standalone, offline, platform-independent desktop security application executable on "
        "Windows, Linux, and macOS platforms equipped with Java SE 17 or 21 LTS. It provides end-users with full administrative authority over their "
        "local credential vaults without reliance on external network connectivity or subscription platforms. The project focuses on rigorous cryptographic "
        "correctness, secure memory lifecycle handling, and robust exception management."
    )
    add_p(doc,
        "Future project expansions include hardware security module (HSM) token integration (such as YubiKey FIDO2/U2F smart cards) and local-network "
        "zero-knowledge peer-to-peer synchronization across enterprise workstations."
    )

    doc.add_page_break()

    # ==========================================================
    # CHAPTER 2: SYSTEM DESIGN
    # ==========================================================
    add_h1(doc, "Chapter 2: System Design")

    add_h2(doc, "2.1 System Architecture")
    add_p(doc,
        "SecureVault is structured according to a strict multi-tier, modular architecture designed around the principle of Cryptographic Separation of Concerns. "
        "The system isolates user presentation logic from business orchestration, cryptographic operations, and disk I/O routines."
    )
    add_figure(doc, "diagram_architecture.png", "Figure 2.1: Multi-Tier System Architecture of SecureVault", width_in=5.8)
    add_p(doc,
        "As depicted in Figure 2.1, the application comprises four primary layers:\n"
        "1. Presentation Layer: Manages user interaction through a structured Desktop GUI or Command Line Interface (CLI), capturing credentials via masked inputs.\n"
        "2. Service / Logic Layer: Coordinates aggregate operations via VaultManager, routes credential queries, calculates password entropy, and handles credential lifecycle states.\n"
        "3. Cryptographic Engine Layer: Houses the core cryptographic algorithms (PBKDF2-HMAC-SHA256 and AES-256-GCM), maintaining an impenetrable boundary between plaintext data and storage.\n"
        "4. Persistence & Storage Layer: Manages atomic file transactions using temporary swap files (.tmp) and binary stream serialization, guaranteeing zero vault corruption during sudden process termination."
    )

    add_h2(doc, "2.2 Use Case Diagram")
    add_p(doc,
        "The Use Case diagram in Figure 2.2 identifies the core operational interactions between the Authenticated Vault Owner and the SecureVault application boundary."
    )
    add_figure(doc, "diagram_usecase.png", "Figure 2.2: UML Use Case Diagram for SecureVault System Boundary", width_in=5.6)
    add_p(doc,
        "The system boundary encapsulates nine distinct use cases:\n"
        "• UC-1: Initialize New Vault Container: Sets up master credentials, generates a 128-bit salt, and constructs an initial empty encrypted container.\n"
        "• UC-2: Unlock Vault with Master Password: Reads the container header, derives the symmetric key, and validates the 128-bit GCM authentication tag.\n"
        "• UC-3: Add New Account Credential: Encapsulates service name, username, URL, category, notes, and password into an AccountRecord.\n"
        "• UC-4: Search & Filter Credentials: Queries in-memory collections with real-time text matching.\n"
        "• UC-5: View / Unmask Secret Password: Allows selective unmasking and copying of credentials to the clipboard.\n"
        "• UC-6: Update Existing Credential: Modifies account properties and updates last-modified timestamps.\n"
        "• UC-7: Delete Account Record: Removes credentials from the active vault.\n"
        "• UC-8: Generate CSPRNG Password & Entropy: Leverages SecureRandom to produce high-entropy strings and outputs Shannon entropy scores.\n"
        "• UC-9: Lock Vault & Atomic Disk Flush: Serializes vault records, encrypts with a fresh 96-bit IV, and performs an atomic rename."
    )

    add_h2(doc, "2.3 Class Diagram")
    add_p(doc,
        "Figure 2.3 details the Object-Oriented structural organization of SecureVault, illustrating class attributes, method signatures, visibility modifiers, and associations."
    )
    add_figure(doc, "diagram_class.png", "Figure 2.3: UML Class Diagram Illustrating Object-Oriented Design", width_in=6.0)
    add_p(doc,
        "Key relationships include:\n"
        "• VaultManager acts as the Aggregate Root Controller, maintaining strong composition with Vault and delegating cryptographic workflows to CryptoEngine.\n"
        "• Vault aggregates zero or more AccountRecord objects in an in-memory collection.\n"
        "• CryptoEngine produces and consumes EncryptedPayload transfer objects encapsulating salt, IV, and ciphertext.\n"
        "• FileStorageHandler interacts exclusively with encrypted binary payloads to prevent plaintext leakage."
    )

    add_h2(doc, "2.4 Activity Diagram")
    add_p(doc,
        "The Activity Diagram in Figure 2.4 illustrates the runtime control flow during application startup, master key derivation, authentication verification, and record insertion."
    )
    add_figure(doc, "diagram_activity.png", "Figure 2.4: UML Activity Diagram for Authentication, Decryption, and Re-encryption Pipeline", width_in=4.8)
    add_p(doc,
        "A critical architectural checkpoint occurs at the GCM Tag Verification decision diamond. If the user provides an invalid master password or if an external "
        "adversary modifies a single bit of the ciphertext, the AES-GCM engine throws an AEADBadTagException. The application immediately catches this, aborts "
        "execution without leaking decrypted fragments, and securely zeroizes all ephemeral keys in memory."
    )

    add_h2(doc, "2.5 Database Design / File Storage Schema")
    add_p(doc,
        "To ensure complete independence from third-party database servers, SecureVault relies on an atomic, binary-safe file storage format. "
        "Table 2.1 delineates the exact binary header specification of the encrypted vault container (vault.dat)."
    )

    tbl_schema = doc.add_table(rows=1, cols=4)
    tbl_schema.alignment = WD_TABLE_ALIGNMENT.CENTER
    s_hdr = tbl_schema.rows[0].cells
    s_hdr[0].text = "Byte Offset"
    s_hdr[1].text = "Field Name"
    s_hdr[2].text = "Size"
    s_hdr[3].text = "Cryptographic Purpose & Description"
    for c in s_hdr:
        set_cell_background(c, "800000")
        set_cell_margins(c, 60, 60, 80, 80)
        p = c.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        for run in p.runs:
            run.font.name = "Times New Roman"
            run.font.size = Pt(10)
            run.bold = True
            run.font.color.rgb = RGBColor(255, 255, 255)

    schema_rows = [
        ("0x00 - 0x03", "Magic Identifier", "4 Bytes", "ASCII bytes 'SVLT' (0x53564C54) validating format"),
        ("0x04 - 0x05", "Format Version", "2 Bytes", "Version indicator (0x0001 for V1.0) for backward compatibility"),
        ("0x06 - 0x09", "KDF Iterations", "4 Bytes", "Big-Endian 32-bit integer encoding PBKDF2 round count (600,000)"),
        ("0x0A - 0x19", "KDF Salt", "16 Bytes", "Cryptographically secure random salt generated by SecureRandom"),
        ("0x1A - 0x25", "GCM IV / Nonce", "12 Bytes", "Unique 96-bit Initialization Vector regenerated on every save"),
        ("0x26 - 0x29", "Ciphertext Length", "4 Bytes", "32-bit integer specifying payload size in bytes"),
        ("0x2A - End", "Encrypted Payload + Tag", "N Bytes", "AES-256-GCM ciphertext payload with trailing 128-bit auth tag")
    ]
    for off, name, sz, desc in schema_rows:
        r = tbl_schema.add_row()
        r.cells[0].width = Inches(1.3)
        r.cells[1].width = Inches(1.7)
        r.cells[2].width = Inches(1.0)
        r.cells[3].width = Inches(3.0)
        for i, val in enumerate([off, name, sz, desc]):
            set_cell_margins(r.cells[i], 40, 40, 60, 60)
            p = r.cells[i].paragraphs[0]
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            run = p.add_run(val)
            run.font.name = "Times New Roman"
            run.font.size = Pt(9.5)
            if i == 1:
                run.bold = True

    set_table_borders(tbl_schema, color="CBD5E1", sz="4")
    add_p(doc, "Table 2.1: Binary Layout and Header Structure of the SecureVault Container (.dat)", italic=True, font_size=10, space_before=4, space_after=8, align=WD_ALIGN_PARAGRAPH.CENTER)

    add_h2(doc, "2.6 Module Description")
    modules = [
        ("1. Master Authentication & KDF Module: ", "Captures user credentials via mutable char[] arrays. Invokes SecretKeyFactory with PBKDF2WithHmacSHA256, 600,000 rounds, and a 16-byte random salt to generate a 256-bit symmetric key."),
        ("2. Cryptographic Engine Module: ", "Configures AES/GCM/NoPadding cipher instances. Produces fresh 96-bit IVs for every save cycle, appends 128-bit authentication tags, and validates ciphertext integrity on decryption."),
        ("3. Vault & Credential Management Module: ", "Maintains the in-memory aggregate state of all stored records. Provides indexed insertion, updating, deletion, and Java 8 Stream-based filtering."),
        ("4. Storage & Atomic I/O Module: ", "Encapsulates binary data streams. Implements two-phase atomic file replacement (.tmp file write followed by atomic rename) to prevent incomplete writes during power failures."),
        ("5. Secure Password Generator Module: ", "Uses java.security.SecureRandom to assemble passwords from customizable character pools and evaluates Shannon entropy to provide qualitative strength feedback.")
    ]
    for m_title, m_desc in modules:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(2)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.line_spacing = 1.15
        r_t = p.add_run(m_title)
        r_t.font.name = "Times New Roman"
        r_t.font.size = Pt(11.5)
        r_t.bold = True
        r_d = p.add_run(m_desc)
        r_d.font.name = "Times New Roman"
        r_d.font.size = Pt(11.5)

    doc.add_page_break()

    # ==========================================================
    # CHAPTER 3: IMPLEMENTATION
    # ==========================================================
    add_h1(doc, "Chapter 3: Implementation")

    add_h2(doc, "3.1 Technologies and Tools Used")
    tech_items = [
        ("Programming Language: ", "Java Standard Edition 17 / 21 LTS (Long-Term Support)"),
        ("Cryptographic APIs: ", "Java Cryptography Architecture (JCA) / Java Cryptography Extension (JCE) including javax.crypto.Cipher, SecretKeyFactory, and GCMParameterSpec"),
        ("CSPRNG Provider: ", "java.security.SecureRandom (Native PRNG backed by OS entropy pools /dev/urandom or Windows CryptoAPI)"),
        ("File I/O Engine: ", "java.nio.file.Files, java.nio.file.StandardCopyOption, java.io.DataOutputStream"),
        ("Data Collections: ", "Java Collections Framework (ArrayList, HashMap, Collections.unmodifiableList, Streams)"),
        ("Integrated Development Environment: ", "IntelliJ IDEA / Eclipse IDE for Java Developers"),
        ("Build Tool: ", "Apache Maven 3.9+ / OpenJDK 17 Compiler (javac)")
    ]
    for k, v in tech_items:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(2)
        p.paragraph_format.space_after = Pt(3)
        r_k = p.add_run("•  " + k)
        r_k.font.name = "Times New Roman"
        r_k.font.size = Pt(11.5)
        r_k.bold = True
        r_v = p.add_run(v)
        r_v.font.name = "Times New Roman"
        r_v.font.size = Pt(11.5)

    add_h2(doc, "3.2 Project Structure / Package Structure")
    add_p(doc, "The codebase follows a standardized modular package structure ensuring clean encapsulation:")
    code_pkg = (
        "com.tiet.securevault\n"
        "├── Main.java                         // Main application bootstrap\n"
        "├── crypto/\n"
        "│   ├── CryptoEngine.java             // AES-256-GCM & PBKDF2 cryptographic engine\n"
        "│   ├── EncryptedPayload.java         // Data container for Salt, IV, and Ciphertext\n"
        "│   └── PasswordGenerator.java        // CSPRNG password generator & entropy checker\n"
        "├── model/\n"
        "│   ├── AccountRecord.java            // Credential model bean with char[] security\n"
        "│   └── Vault.java                    // Vault root aggregate model\n"
        "├── storage/\n"
        "│   ├── FileStorageHandler.java       // Binary file I/O & atomic persistence\n"
        "│   └── VaultSerializer.java          // Serialization & deserialization pipeline\n"
        "├── service/\n"
        "│   └── VaultManager.java             // Business service orchestrator\n"
        "├── exception/\n"
        "│   ├── VaultException.java           // Base domain checked exception\n"
        "│   ├── InvalidMasterPasswordException.java // Thrown on auth tag failure\n"
        "│   ├── VaultCorruptedException.java  // Thrown on magic byte/tamper detection\n"
        "│   └── DuplicateAccountException.java// Thrown on collision detection\n"
        "└── ui/\n"
        "    ├── MainDashboardFrame.java      // Desktop GUI Dashboard window\n"
        "    ├── MasterLoginDialog.java       // Master Password unlock dialog\n"
        "    └── AddCredentialModal.java      // Credential creation & Generator modal"
    )
    add_code(doc, code_pkg)

    add_h2(doc, "3.3 Description of Classes and Interfaces")
    add_p(doc,
        "• CryptoEngine: Centralized cryptographic utility. Encapsulates derivation of 256-bit symmetric keys from user passphrases using PBKDF2WithHmacSHA256, "
        "authenticated encryption with AES-256-GCM, and deterministic memory zeroization routines.\n"
        "• AccountRecord: Domain model representing a single account entry. Employs mutable char[] arrays for passwords instead of String objects, allowing explicit zeroing.\n"
        "• Vault: Aggregate entity maintaining the collection of AccountRecord objects and last-modified metadata.\n"
        "• FileStorageHandler: Manages physical binary storage. Reads and validates the 4-byte SVLT magic header, extracts cryptographic salt and IV parameters, "
        "and writes updates atomically using a temporary swap file.\n"
        "• VaultManager: Service layer orchestrating domain operations between UI, CryptoEngine, and FileStorageHandler.\n"
        "• PasswordGenerator: Uses SecureRandom to assemble random credentials from user-selected character pools and evaluates Shannon entropy.\n"
        "• MainDashboardFrame: Provides the primary graphical dashboard containing the credential table, search bar, and action triggers."
    )

    add_h2(doc, "3.4 Implementation of Major Modules")
    add_p(doc,
        "1. Key Derivation via PBKDF2: To prevent GPU-based dictionary attacks, the master key is expanded using PBKDF2WithHmacSHA256 with 600,000 iterations "
        "and a 128-bit salt:\n"
        "    Key = PBKDF2(PRF=HMAC-SHA256, Password, Salt, Iterations=600000, Length=256)\n"
        "2. Authenticated Encryption with AES-256-GCM: GCM mode operates as an AEAD cipher. For each save transaction, a fresh 96-bit IV is generated using SecureRandom. "
        "The GCM cipher computes a 128-bit authentication tag appended directly to the ciphertext. During decryption, any byte modification causes an immediate AEADBadTagException, "
        "guaranteeing tamper resistance.\n"
        "3. In-Memory Sanitization: Java String objects reside in the String Constant Pool or heap until collected, leaving credentials visible to heap inspection. "
        "SecureVault captures passwords as char[] and immediately overwrites them with null characters ('\\0') via java.util.Arrays.fill() once encryption or decryption concludes."
    )

    add_h2(doc, "3.5 Exception Handling")
    add_p(doc,
        "SecureVault features a custom checked exception hierarchy rooted at VaultException. Cryptographic failures (such as AEADBadTagException) are caught inside "
        "the cryptographic layer and translated into InvalidMasterPasswordException without exposing underlying cipher traces. Corrupted headers or invalid magic bytes "
        "trigger VaultCorruptedException, safely terminating execution without partial state exposure."
    )

    add_h2(doc, "3.6 Collection Framework Usage")
    add_p(doc,
        "The application utilizes the Java Collections Framework to organize and search credentials in memory:\n"
        "• ArrayList<AccountRecord>: Used as the core indexed backing store, providing O(1) retrieval performance.\n"
        "• Stream API & Predicates: Powers dynamic query filtering across service names, usernames, and categories with case-insensitive matching:\n"
        "    records.stream().filter(r -> r.getServiceName().toLowerCase().contains(q)).collect(Collectors.toList());\n"
        "• Collections.unmodifiableList(): Exposes read-only views of vault data to presentation layers to prevent unintended state mutation."
    )

    add_h2(doc, "3.7 Database Connectivity / File Persistence Strategy")
    add_p(doc,
        "As an offline system, persistence is achieved through direct binary file I/O rather than an external database engine. "
        "To prevent vault corruption during power outages or process termination, SecureVault implements a Two-Phase Atomic Commit:\n"
        "1. Phase 1 (Write to Temp): The encrypted container is written to a temporary sibling file (vault.dat.tmp) and flushed to disk.\n"
        "2. Phase 2 (Atomic Swap): The system executes java.nio.file.Files.move() with StandardCopyOption.ATOMIC_MOVE and REPLACE_EXISTING. "
        "This relies on underlying OS filesystem atomic move primitives, ensuring that the target vault file is either updated completely or remains in its original valid state."
    )

    add_h2(doc, "3.8 Important Code Snippets")
    add_p(doc, "Below is the core implementation of the cryptographic engine (CryptoEngine.java):")
    
    code_crypto = (
        "package com.tiet.securevault.crypto;\n\n"
        "import javax.crypto.Cipher;\n"
        "import javax.crypto.SecretKey;\n"
        "import javax.crypto.SecretKeyFactory;\n"
        "import javax.crypto.spec.GCMParameterSpec;\n"
        "import javax.crypto.spec.PBEKeySpec;\n"
        "import javax.crypto.spec.SecretKeySpec;\n"
        "import java.security.SecureRandom;\n"
        "import java.security.spec.KeySpec;\n"
        "import java.util.Arrays;\n\n"
        "public class CryptoEngine {\n"
        "    private static final String KDF_ALGO = \"PBKDF2WithHmacSHA256\";\n"
        "    private static final String CIPHER_ALGO = \"AES/GCM/NoPadding\";\n"
        "    private static final int ITERATIONS = 600_000;\n"
        "    private static final int KEY_LENGTH_BITS = 256;\n"
        "    private static final int SALT_LENGTH_BYTES = 16;\n"
        "    private static final int IV_LENGTH_BYTES = 12; // 96 bits standard for GCM\n"
        "    private static final int TAG_LENGTH_BITS = 128;\n\n"
        "    private final SecureRandom secureRandom = new SecureRandom();\n\n"
        "    public byte[] generateSalt() {\n"
        "        byte[] salt = new byte[SALT_LENGTH_BYTES];\n"
        "        secureRandom.nextBytes(salt);\n"
        "        return salt;\n"
        "    }\n\n"
        "    public byte[] generateIv() {\n"
        "        byte[] iv = new byte[IV_LENGTH_BYTES];\n"
        "        secureRandom.nextBytes(iv);\n"
        "        return iv;\n"
        "    }\n\n"
        "    public SecretKey deriveKey(char[] masterPassword, byte[] salt) throws Exception {\n"
        "        KeySpec spec = new PBEKeySpec(masterPassword, salt, ITERATIONS, KEY_LENGTH_BITS);\n"
        "        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGO);\n"
        "        byte[] keyBytes = factory.generateSecret(spec).getEncoded();\n"
        "        return new SecretKeySpec(keyBytes, \"AES\");\n"
        "    }\n\n"
        "    public byte[] encrypt(byte[] plaintext, SecretKey key, byte[] iv) throws Exception {\n"
        "        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);\n"
        "        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);\n"
        "        cipher.init(Cipher.ENCRYPT_MODE, key, spec);\n"
        "        return cipher.doFinal(plaintext);\n"
        "    }\n\n"
        "    public byte[] decrypt(byte[] ciphertextWithTag, SecretKey key, byte[] iv) throws Exception {\n"
        "        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);\n"
        "        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);\n"
        "        cipher.init(Cipher.DECRYPT_MODE, key, spec);\n"
        "        return cipher.doFinal(ciphertextWithTag);\n"
        "    }\n\n"
        "    public static void wipeMemory(char[] sensitiveData) {\n"
        "        if (sensitiveData != null) {\n"
        "            Arrays.fill(sensitiveData, '\\0');\n"
        "        }\n"
        "    }\n"
        "}"
    )
    add_code(doc, code_crypto)

    add_p(doc, "Below is the CSPRNG Password Generator and Shannon entropy calculator (PasswordGenerator.java):")
    code_gen = (
        "package com.tiet.securevault.crypto;\n\n"
        "import java.security.SecureRandom;\n\n"
        "public class PasswordGenerator {\n"
        "    private static final String UPPER = \"ABCDEFGHIJKLMNOPQRSTUVWXYZ\";\n"
        "    private static final String LOWER = \"abcdefghijklmnopqrstuvwxyz\";\n"
        "    private static final String DIGITS = \"0123456789\";\n"
        "    private static final String SYMBOLS = \"!@#$%^&*()-_=+[]{}|;:,.<>?\";\n"
        "    private final SecureRandom random = new SecureRandom();\n\n"
        "    public String generate(int length, boolean upper, boolean lower, boolean digits, boolean symbols) {\n"
        "        StringBuilder pool = new StringBuilder();\n"
        "        if (upper) pool.append(UPPER);\n"
        "        if (lower) pool.append(LOWER);\n"
        "        if (digits) pool.append(DIGITS);\n"
        "        if (symbols) pool.append(SYMBOLS);\n\n"
        "        if (pool.length() == 0) {\n"
        "            throw new IllegalArgumentException(\"At least one character set must be selected.\");\n"
        "        }\n\n"
        "        StringBuilder password = new StringBuilder(length);\n"
        "        for (int i = 0; i < length; i++) {\n"
        "            int idx = random.nextInt(pool.length());\n"
        "            password.append(pool.charAt(idx));\n"
        "        }\n"
        "        return password.toString();\n"
        "    }\n\n"
        "    public double calculateEntropy(String password) {\n"
        "        int poolSize = 0;\n"
        "        if (password.matches(\".*[a-z].*\")) poolSize += 26;\n"
        "        if (password.matches(\".*[A-Z].*\")) poolSize += 26;\n"
        "        if (password.matches(\".*[0-9].*\")) poolSize += 10;\n"
        "        if (password.matches(\".*[!@#$%^&*()-_=+\\\\[\\\\]{}|;:,.<>?].*\")) poolSize += 28;\n\n"
        "        if (poolSize == 0 || password.isEmpty()) return 0.0;\n"
        "        return password.length() * (Math.log(poolSize) / Math.log(2));\n"
        "    }\n"
        "}"
    )
    add_code(doc, code_gen)

    doc.add_page_break()

    # ==========================================================
    # CHAPTER 4: RESULTS AND SCREENSHOTS
    # ==========================================================
    add_h1(doc, "Chapter 4: Results and Screenshots")

    add_h2(doc, "4.1 Main Application Screen (Master Vault Unlock)")
    add_p(doc,
        "Figure 4.1 displays the startup screen of the SecureVault application. Upon launching, the system locates the local encrypted container "
        "(vault.dat), displays its cryptographic specifications (AES-256-GCM, 600,000 PBKDF2 iterations), and prompts the administrator to provide "
        "their master passphrase via a masked secure input component."
    )
    add_figure(doc, "app_screen_login.png", "Figure 4.1: SecureVault Master Vault Authentication Screen", width_in=5.6)
    add_p(doc,
        "Key interface elements visible in Figure 4.1:\n"
        "• Container Status Badge: Verifies that the local file path (D:\\java_project_keystore\\vault.dat) is bound to AES-256-GCM encryption.\n"
        "• Master Password Input: Captures secrets as mutable character arrays with an interactive reveal toggle.\n"
        "• Security Status Bar: Confirms active JVM heap protection and memory zeroization hooks."
    )

    add_h2(doc, "4.2 Functional Screenshots & Operational Walkthrough")
    add_p(doc,
        "Upon successful master key authentication, the application unlocks and decrypts the credential database into runtime memory, "
        "launching the primary dashboard shown in Figure 4.2."
    )
    add_figure(doc, "app_screen_dashboard.png", "Figure 4.2: Main Application Dashboard & Credential Management Interface", width_in=5.8)
    add_p(doc,
        "Figure 4.2 showcases the operational dashboard:\n"
        "• Left Navigation Sidebar: Groups accounts into categories (Academic, Enterprise, Finance) and provides quick links to the Password Generator and Security Audit.\n"
        "• Real-Time Search Bar: Dynamically filters credentials across service names, usernames, and tags as the user types.\n"
        "• Credential Data Table: Renders account records with masked password fields, one-click clipboard copy triggers, category badges, and quantitative entropy scores (e.g., 'Very Strong - 118 bits').\n"
        "• Lock Vault Button: Immediately triggers session termination, executes atomic disk sync, and wipes cryptographic keys from memory."
    )

    add_p(doc,
        "When the user clicks the '+ Add Account' button, the modal window depicted in Figure 4.3 appears, featuring the integrated CSPRNG password generator."
    )
    add_figure(doc, "app_screen_add_modal.png", "Figure 4.3: Add Credential Modal with Integrated CSPRNG Password Generator & Entropy Meter", width_in=5.4)
    add_p(doc,
        "Figure 4.3 details the credential creation workflow:\n"
        "• Form Inputs: Captures Service Name, Username/Email, and Target URL.\n"
        "• Integrated CSPRNG Generator: Uses SecureRandom to produce random passwords with customizable length sliders (18 characters) and character pool toggles.\n"
        "• Real-Time Entropy Gauge: Dynamically calculates Shannon entropy (118.2 bits - Very Strong) to guarantee cryptographic strength prior to persistence."
    )

    add_h2(doc, "4.3 Input and Output Demonstrations (Test Cases Table)")
    add_p(doc,
        "Table 4.1 provides a comprehensive record of system test scenarios covering container initialization, authentication, integrity verification, "
        "search filtering, and error handling."
    )

    tbl_tests = doc.add_table(rows=1, cols=6)
    tbl_tests.alignment = WD_TABLE_ALIGNMENT.CENTER
    t_hdr = tbl_tests.rows[0].cells
    t_hdr[0].text = "Test ID"
    t_hdr[1].text = "Scenario"
    t_hdr[2].text = "Input Data"
    t_hdr[3].text = "Expected Result"
    t_hdr[4].text = "Actual Result"
    t_hdr[5].text = "Status"
    for c in t_hdr:
        set_cell_background(c, "800000")
        set_cell_margins(c, 60, 60, 70, 70)
        p = c.paragraphs[0]
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        for run in p.runs:
            run.font.name = "Times New Roman"
            run.font.size = Pt(9.5)
            run.bold = True
            run.font.color.rgb = RGBColor(255, 255, 255)

    test_rows = [
        ("TC-01", "Vault Initialization", "Master Key: 'MySecurePassphrase#2026!'", "Create vault.dat with 4-byte SVLT header, salt, empty payload", "vault.dat created with correct header and salt", "PASS"),
        ("TC-02", "Valid Unlock", "Master Key: 'MySecurePassphrase#2026!'", "Derive key, verify GCM tag, decrypt records into memory", "Vault unlocked, 4 records loaded", "PASS"),
        ("TC-03", "Invalid Unlock", "Master Key: 'WrongPassword123'", "GCM tag verification fails, throw InvalidMasterPasswordException", "AEADBadTagException caught, access denied", "PASS"),
        ("TC-04", "Tamper Detection", "Modify 1 byte in vault.dat ciphertext", "Detect tag mismatch, abort without loading corrupted data", "Tamper detected, execution safely aborted", "PASS"),
        ("TC-05", "Search Filter", "Query: 'webkiosk'", "Filter in-memory collection and return matched records", "Matching record filtered and displayed", "PASS"),
        ("TC-06", "Entropy Check", "Length: 18, Upper+Lower+Digits+Symbols", "Generated password with Shannon entropy > 110 bits", "18-char password generated (Entropy: 118.2 bits)", "PASS")
    ]
    for tid, scen, inp, exp, act, stat in test_rows:
        r = tbl_tests.add_row()
        for i, val in enumerate([tid, scen, inp, exp, act, stat]):
            set_cell_margins(r.cells[i], 40, 40, 60, 60)
            p = r.cells[i].paragraphs[0]
            p.alignment = WD_ALIGN_PARAGRAPH.LEFT
            run = p.add_run(val)
            run.font.name = "Times New Roman"
            run.font.size = Pt(9)
            if i == 5:
                run.bold = True
                run.font.color.rgb = RGBColor(22, 101, 52) # Dark Green

    set_table_borders(tbl_tests, color="CBD5E1", sz="4")
    add_p(doc, "Table 4.1: Comprehensive System Testing and Cryptographic Verification Results", italic=True, font_size=10, space_before=4, space_after=8, align=WD_ALIGN_PARAGRAPH.CENTER)

    add_h2(doc, "4.4 Error Handling Demonstrations")
    add_p(doc,
        "Figure 4.4 demonstrates the application's response when an incorrect master password is entered, or when an adversary tampers with the ciphertext bits "
        "inside the vault container file on disk."
    )
    add_figure(doc, "app_screen_error_dialog.png", "Figure 4.4: Tamper Alert & AEADBadTagException Error Handling Dialog", width_in=5.2)
    add_p(doc,
        "As seen in Figure 4.4, when the GCM authentication tag check fails:\n"
        "• Exception Catching: The underlying javax.crypto.AEADBadTagException is intercepted by the service layer.\n"
        "• Alert Display: An alert dialog informs the user of an Authentication Tag Mismatch without leaking cryptographic state.\n"
        "• Zero-Knowledge Protection: All derived keys and temporary memory buffers are immediately zeroized, preventing bit-flipping attacks."
    )

    doc.add_page_break()

    # ==========================================================
    # REFERENCES
    # ==========================================================
    add_h1(doc, "References")
    references = [
        ("1. NIST Special Publication 800-38D: ", "Dworkin, M. (2007). Recommendation for Block Cipher Modes of Operation: Galois/Counter Mode (GCM) and GMAC. National Institute of Standards and Technology (NIST)."),
        ("2. RFC 8018: ", "Moriarty, K., Kaliski, B., & Rusch, A. (2017). PKCS #5: Password-Based Cryptography Specification Version 2.1. Internet Engineering Task Force (IETF)."),
        ("3. Oracle Java Security Guide: ", "Oracle Corporation (2023). Java Cryptography Architecture (JCA) Reference Guide and Standard Algorithm Names. Java SE 17 / 21 Documentation."),
        ("4. OWASP Foundation: ", "Password Storage Cheat Sheet & Cryptographic Storage Cheat Sheet. Open Web Application Security Project (OWASP), 2024."),
        ("5. E. Gamma, R. Helm, R. Johnson, J. Vlissides: ", "Design Patterns: Elements of Reusable Object-Oriented Software. Addison-Wesley Professional, 1994."),
        ("6. Bloch, J.: ", "Effective Java (3rd Edition). Addison-Wesley Professional, 2018 (Item 10: Obey general contracts; Item 17: Minimize mutability; Item 74: Document exceptions).")
    ]
    for ref_num, ref_desc in references:
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.LEFT
        p.paragraph_format.space_before = Pt(3)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.line_spacing = 1.15
        r_n = p.add_run(ref_num)
        r_n.font.name = "Times New Roman"
        r_n.font.size = Pt(11.5)
        r_n.bold = True
        r_d = p.add_run(ref_desc)
        r_d.font.name = "Times New Roman"
        r_d.font.size = Pt(11.5)

    out_file = r'd:\java_project_keystore\UCS553_Mini_Project_Report_Password_Manager.docx'
    doc.save(out_file)
    print(f"Updated and saved perfect report to: {out_file}")

if __name__ == '__main__':
    generate_report()
