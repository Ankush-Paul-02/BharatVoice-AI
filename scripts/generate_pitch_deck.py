#!/usr/bin/env python3
"""
Generates a 7-slide Widescreen (16:9, 960x540 pt) Pitch Deck PDF for BharatVoice AI
directly using valid PDF 1.4 syntax and standard Type1 Base-14 PDF fonts (Helvetica, Helvetica-Bold).
Zero external font files or binary dependencies required.

Covers:
1. Executive Summary & Vision (BharatVoice AI)
2. The Problem (Digital Exclusion & Cyber Fraud Targeting Seniors)
3. Your Users (140M+ Indian Seniors, Regional Speakers & Family Caregivers)
4. The Solution & Live Workflows (Voice WhatsApp/SMS, Today's SMS Shield, 2-Voice Live Call Guard)
5. What It Depends On (Native Android Stack, Permissions, Offline Heuristics & Web Fallbacks)
6. Your Launch Plan (3-Phase Rollout: RWA/Senior Clubs -> Play Store & Regional -> Bank CSR & OEMs)
7. Judge Evaluation Guide & Live Prototype Walkthrough
"""

import os
import zlib

WIDTH = 960
HEIGHT = 540


def pdf_escape(text: str) -> str:
    return (
        text.replace("\\", "\\\\")
        .replace("(", "\\(")
        .replace(")", "\\)")
    )


class PDFSlideBuilder:
    def __init__(self):
        self.pages = []
        self.cmds = []

    def new_page(self, bg_rgb=(0.961, 0.961, 0.969)):  # #F5F5F7 Apple Store Surface
        if self.cmds:
            self.pages.append("\n".join(self.cmds))
        self.cmds = []
        r, g, b = bg_rgb
        self.cmds.append(f"{r:.3f} {g:.3f} {b:.3f} rg")
        self.cmds.append(f"0 0 {WIDTH} {HEIGHT} re f")

    def finish(self):
        if self.cmds:
            self.pages.append("\n".join(self.cmds))
            self.cmds = []

    def rect_rounded(self, x, y_top, w, h, r, fill_rgb=None, stroke_rgb=None, stroke_width=1.0):
        # Convert top-left y_top to PDF bottom-left y
        y = HEIGHT - y_top - h
        r = min(r, w / 2.0, h / 2.0)
        k = 0.552284749831 * r  # Bezier control point offset for quarter circle

        path = []
        if r <= 0.1:
            path.append(f"{x:.2f} {y:.2f} {w:.2f} {h:.2f} re")
        else:
            x0, y0 = x, y
            x1, y1 = x + w, y + h
            path.append(f"{x0 + r:.2f} {y0:.2f} m")
            path.append(f"{x1 - r:.2f} {y0:.2f} l")
            path.append(f"{x1 - r + k:.2f} {y0:.2f} {x1:.2f} {y0 + r - k:.2f} {x1:.2f} {y0 + r:.2f} c")
            path.append(f"{x1:.2f} {y1 - r:.2f} l")
            path.append(f"{x1:.2f} {y1 - r + k:.2f} {x1 - r + k:.2f} {y1:.2f} {x1 - r:.2f} {y1:.2f} c")
            path.append(f"{x0 + r:.2f} {y1:.2f} l")
            path.append(f"{x0 + r - k:.2f} {y1:.2f} {x0:.2f} {y1 - r + k:.2f} {x0:.2f} {y1 - r:.2f} c")
            path.append(f"{x0:.2f} {y0 + r:.2f} l")
            path.append(f"{x0:.2f} {y0 + r - k:.2f} {x0 + r - k:.2f} {y0:.2f} {x0 + r:.2f} {y0:.2f} c")
            path.append("h")

        if fill_rgb is not None and stroke_rgb is not None:
            fr, fg, fb = fill_rgb
            sr, sg, sb = stroke_rgb
            self.cmds.append(f"{fr:.3f} {fg:.3f} {fb:.3f} rg")
            self.cmds.append(f"{sr:.3f} {sg:.3f} {sb:.3f} RG")
            self.cmds.append(f"{stroke_width:.2f} w")
            self.cmds.extend(path)
            self.cmds.append("B")
        elif fill_rgb is not None:
            fr, fg, fb = fill_rgb
            self.cmds.append(f"{fr:.3f} {fg:.3f} {fb:.3f} rg")
            self.cmds.extend(path)
            self.cmds.append("f")
        elif stroke_rgb is not None:
            sr, sg, sb = stroke_rgb
            self.cmds.append(f"{sr:.3f} {sg:.3f} {sb:.3f} RG")
            self.cmds.append(f"{stroke_width:.2f} w")
            self.cmds.extend(path)
            self.cmds.append("S")

    def circle(self, cx, cy_top, r, fill_rgb):
        self.rect_rounded(cx - r, cy_top - r, 2 * r, 2 * r, r, fill_rgb=fill_rgb)

    def line(self, x1, y1_top, x2, y2_top, rgb=(0.88, 0.88, 0.90), width=1.0):
        y1 = HEIGHT - y1_top
        y2 = HEIGHT - y2_top
        r, g, b = rgb
        self.cmds.append(f"{r:.3f} {g:.3f} {b:.3f} RG")
        self.cmds.append(f"{width:.2f} w")
        self.cmds.append(f"{x1:.2f} {y1:.2f} m {x2:.2f} {y2:.2f} l S")

    def text(self, x, y_top, txt, size=14, bold=False, rgb=(0.114, 0.114, 0.122)):
        y = HEIGHT - y_top
        font_tag = "/F2" if bold else "/F1"
        r, g, b = rgb
        self.cmds.append("BT")
        self.cmds.append(f"{font_tag} {size} Tf")
        self.cmds.append(f"{r:.3f} {g:.3f} {b:.3f} rg")
        self.cmds.append(f"1 0 0 1 {x:.2f} {y:.2f} Tm")
        self.cmds.append(f"({pdf_escape(txt)}) Tj")
        self.cmds.append("ET")

    def text_two_tone(self, x, y_top, bold_txt, muted_txt, size=24,
                      bold_rgb=(0.114, 0.114, 0.122), muted_rgb=(0.431, 0.431, 0.451)):
        self.text(x, y_top, bold_txt, size=size, bold=True, rgb=bold_rgb)
        # Approximate width of bold_txt in Helvetica-Bold (~0.56 * size per char)
        offset = len(bold_txt) * size * 0.54 + 8
        self.text(x + offset, y_top, muted_txt, size=size, bold=True, rgb=muted_rgb)

    def header_bar(self, slide_num, total_slides, section_label):
        self.rect_rounded(0, 0, WIDTH, 44, 0, fill_rgb=(1.0, 1.0, 1.0))
        self.line(0, 44, WIDTH, 44, rgb=(0.89, 0.89, 0.91), width=1.0)
        self.circle(54, 22, 6, (0.0, 0.443, 0.890))  # Apple Blue #0071E3
        self.text(68, 26, "BharatVoice AI", size=12, bold=True, rgb=(0.114, 0.114, 0.122))
        self.text(170, 26, "|   " + section_label, size=11, bold=False, rgb=(0.431, 0.431, 0.451))
        self.text(WIDTH - 115, 26, f"Slide {slide_num} of {total_slides}", size=11, bold=True, rgb=(0.431, 0.431, 0.451))

    def pill_badge(self, x, y_top, w, h, label, bg_rgb, text_rgb):
        self.rect_rounded(x, y_top, w, h, h / 2.0, fill_rgb=bg_rgb)
        self.text(x + 12, y_top + h - 7, label, size=9, bold=True, rgb=text_rgb)

    def build_pdf_bytes(self) -> bytes:
        objects = []

        def add_obj(content: bytes) -> int:
            objects.append(content)
            return len(objects)

        # 1: Catalog (placeholder)
        # 2: Pages (placeholder)
        # 3: Font F1 (Helvetica)
        # 4: Font F2 (Helvetica-Bold)
        add_obj(b"")  # 1
        add_obj(b"")  # 2
        f1_id = add_obj(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>")
        f2_id = add_obj(b"<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>")

        page_ids = []
        for page_cmds in self.pages:
            raw_stream = page_cmds.encode("latin-1", errors="replace")
            compressed = zlib.compress(raw_stream)
            stream_header = f"<< /Length {len(compressed)} /Filter /FlateDecode >>\nstream\n".encode("ascii")
            stream_footer = b"\nendstream"
            content_id = add_obj(stream_header + compressed + stream_footer)

            page_dict = (
                f"<< /Type /Page /Parent 2 0 R /MediaBox [0 0 {WIDTH} {HEIGHT}] "
                f"/Resources << /Font << /F1 {f1_id} 0 R /F2 {f2_id} 0 R >> >> "
                f"/Contents {content_id} 0 R >>"
            ).encode("ascii")
            pid = add_obj(page_dict)
            page_ids.append(pid)

        kids_str = " ".join(f"{pid} 0 R" for pid in page_ids)
        objects[1] = f"<< /Type /Pages /Kids [{kids_str}] /Count {len(page_ids)} >>".encode("ascii")
        objects[0] = b"<< /Type /Catalog /Pages 2 0 R >>"

        # Assemble PDF
        out = bytearray(b"%PDF-1.4\n%\xe2\xe3\xcf\xd3\n")
        offsets = []
        for idx, obj_bytes in enumerate(objects, 1):
            offsets.append(len(out))
            out.extend(f"{idx} 0 obj\n".encode("ascii"))
            out.extend(obj_bytes)
            out.extend(b"\nendobj\n")

        xref_offset = len(out)
        out.extend(f"xref\n0 {len(objects) + 1}\n".encode("ascii"))
        out.extend(b"0000000000 65535 f \n")
        for off in offsets:
            out.extend(f"{off:010d} 00000 n \n".encode("ascii"))

        out.extend(
            f"trailer\n<< /Size {len(objects) + 1} /Root 1 0 R >>\nstartxref\n{xref_offset}\n%%EOF\n".encode("ascii")
        )
        return bytes(out)


def generate_deck() -> bytes:
    sb = PDFSlideBuilder()
    TOTAL = 7

    # Colors
    DARK = (0.114, 0.114, 0.122)       # #1D1D1F
    MUTED = (0.431, 0.431, 0.451)      # #6E6E73
    WHITE = (1.0, 1.0, 1.0)            # #FFFFFF
    BLUE = (0.0, 0.443, 0.890)         # #0071E3
    BLUE_SOFT = (0.910, 0.949, 1.0)    # #E8F2FF
    ORANGE = (0.749, 0.282, 0.0)       # #BF4800
    GREEN = (0.118, 0.557, 0.243)      # #1E8E3E
    RED = (0.851, 0.188, 0.145)        # #D93025
    RED_SOFT = (0.988, 0.910, 0.902)
    BORDER = (0.898, 0.898, 0.918)     # #E5E5EA
    DARK_CARD = (0.114, 0.114, 0.122)  # #1D1D1F
    DARK_MUTED = (0.631, 0.631, 0.651) # #A1A1A6

    # =========================================================================
    # SLIDE 1: COVER / EXECUTIVE SUMMARY
    # =========================================================================
    sb.new_page()
    sb.header_bar(1, TOTAL, "Pitch Deck  -  Problem, Users, Dependencies & Launch Plan")

    # Pro Dark Hero Card
    sb.rect_rounded(48, 72, 864, 270, 24, fill_rgb=DARK_CARD)
    sb.pill_badge(80, 102, 245, 24, "VOICE-FIRST ELDER SAFETY & ACCESS", (0.18, 0.24, 0.34), (0.45, 0.75, 1.0))

    sb.text(80, 172, "BharatVoice AI.", size=42, bold=True, rgb=WHITE)
    sb.text(412, 172, "Your Voice. Your Safety.", size=42, bold=True, rgb=DARK_MUTED)
    sb.text(80, 212, "Empowering 140M+ Indian senior citizens and regional speakers to send WhatsApp/SMS,", size=15, bold=False, rgb=(0.86, 0.86, 0.89))
    sb.text(80, 236, "detect scam messages out loud, and intercept fake bank/KYC fraud calls with zero typing.", size=15, bold=False, rgb=(0.86, 0.86, 0.89))

    # 3 Highlight Pills inside Hero Card
    sb.rect_rounded(80, 268, 250, 48, 14, fill_rgb=(0.18, 0.18, 0.20))
    sb.text(98, 288, "MULTILINGUAL VOICE", size=9, bold=True, rgb=(0.45, 0.75, 1.0))
    sb.text(98, 305, "English, Hindi, Bengali & Hinglish", size=11, bold=True, rgb=WHITE)

    sb.rect_rounded(346, 268, 250, 48, 14, fill_rgb=(0.18, 0.18, 0.20))
    sb.text(364, 288, "OUT-LOUD SCAM SHIELD", size=9, bold=True, rgb=(0.35, 0.85, 0.50))
    sb.text(364, 305, "Today's SMS & 2-Voice Call Guard", size=11, bold=True, rgb=WHITE)

    sb.rect_rounded(612, 268, 268, 48, 14, fill_rgb=(0.18, 0.18, 0.20))
    sb.text(630, 288, "100% ON-DEVICE PRIVACY", size=9, bold=True, rgb=(1.0, 0.68, 0.30))
    sb.text(630, 305, "Zero Login, Zero Cloud SMS Upload", size=11, bold=True, rgb=WHITE)

    # Bottom 4 Deck Pillars
    pillars = [
        ("01. THE PROBLEM", "Complex UIs & OTP Scams", "Seniors struggle with tiny keyboards while losing Crores to OTP & digital arrest scams."),
        ("02. YOUR USERS", "140M+ Seniors & Bharat", "Ages 60-75, regional speakers, low-vision & motor-impaired smartphone owners."),
        ("03. DEPENDENCIES", "Native Android OS Stack", "SpeechRecognizer, TTS, Contacts/SMS Providers & deterministic fraud heuristics."),
        ("04. LAUNCH PLAN", "3-Phase Bharat Rollout", "RWA & Senior Citizen Clubs -> Regional Languages -> Bank CSR & OEM Preloads.")
    ]
    for i, (tag, title, desc) in enumerate(pillars):
        px = 48 + i * 220
        sb.rect_rounded(px, 362, 204, 142, 18, fill_rgb=WHITE, stroke_rgb=BORDER)
        sb.text(px + 16, 388, tag, size=9, bold=True, rgb=ORANGE)
        sb.text(px + 16, 410, title, size=12, bold=True, rgb=DARK)
        words = desc.split()
        lines, cur = [], ""
        for w in words:
            if len(cur + " " + w) <= 28:
                cur = (cur + " " + w).strip()
            else:
                lines.append(cur)
                cur = w
        if cur:
            lines.append(cur)
        for li, ln in enumerate(lines[:3]):
            sb.text(px + 16, 434 + li * 16, ln, size=10, bold=False, rgb=MUTED)

    # =========================================================================
    # SLIDE 2: THE PROBLEM
    # =========================================================================
    sb.new_page()
    sb.header_bar(2, TOTAL, "01. The Problem  -  Why Seniors Are Left Behind & Targeted")

    sb.text(48, 82, "THE PROBLEM", size=10, bold=True, rgb=ORANGE)
    sb.text_two_tone(48, 114, "The Problem.", "Smartphones were not built for ageing eyes or voice-first users.", size=22)

    # Left Big Dark Metric Card
    sb.rect_rounded(48, 138, 290, 366, 22, fill_rgb=DARK_CARD)
    sb.pill_badge(70, 162, 175, 22, "CRISIS IN NUMBERS", (0.28, 0.14, 0.14), (1.0, 0.55, 0.50))
    sb.text(70, 228, "Rs 1,750+ Cr", size=32, bold=True, rgb=WHITE)
    sb.text(70, 250, "Lost annually to cyber & OTP fraud", size=12, bold=True, rgb=DARK_MUTED)
    sb.text(70, 268, "with senior citizens as prime targets.", size=11, bold=False, rgb=DARK_MUTED)

    sb.line(70, 292, 316, 292, rgb=(0.25, 0.25, 0.28), width=1.0)

    sb.text(70, 332, "78% of Seniors", size=25, bold=True, rgb=(0.35, 0.72, 1.0))
    sb.text(70, 354, "Avoid typing messages or reading", size=11, bold=False, rgb=DARK_MUTED)
    sb.text(70, 370, "dense English SMS alerts on their own.", size=11, bold=False, rgb=DARK_MUTED)

    sb.line(70, 394, 316, 394, rgb=(0.25, 0.25, 0.28), width=1.0)

    sb.text(70, 434, "Zero Second-Check", size=21, bold=True, rgb=(1.0, 0.72, 0.30))
    sb.text(70, 456, "Before sharing OTP/PIN during high-", size=11, bold=False, rgb=DARK_MUTED)
    sb.text(70, 472, "pressure fake bank or KYC phone calls.", size=11, bold=False, rgb=DARK_MUTED)

    # Right 3 Problem Cards
    problems = [
        ("BARRIER 1  -  COMMUNICATION FRICTION",
         "Typing on Small Touchscreens Is Intimidating & Error-Prone",
         "Presbyopia (ageing vision), hand tremors, and deep app menus make sending a simple WhatsApp or SMS to family members exhausting. Seniors end up waiting for someone else to operate their phone.",
         RED_SOFT, RED),
        ("BARRIER 2  -  DECEPTIVE SCAM SMS INBOX",
         "Fake KYC, Electricity Cut & Lottery Links Look Like Real Alerts",
         "SMS inboxes mix genuine hospital/family texts with urgent phishing messages ('Your SBI KYC is blocked, click bit.ly...'). Written in complex English, seniors cannot easily tell SAFE from UNSAFE.",
         (1.0, 0.95, 0.88), ORANGE),
        ("BARRIER 3  -  SOCIAL ENGINEERING CALLS",
         "High-Pressure Impersonation Calls Force Panic Decisions",
         "Scammers pose as bank officers or police demanding immediate OTP or UPI PIN verification. Without an out-loud voice guardian explaining the threat in their own language, seniors fall prey in seconds.",
         BLUE_SOFT, BLUE)
    ]
    for idx, (eyebrow, title, body, badge_bg, badge_fg) in enumerate(problems):
        py = 138 + idx * 126
        sb.rect_rounded(358, py, 554, 114, 18, fill_rgb=WHITE, stroke_rgb=BORDER)
        sb.pill_badge(378, py + 16, 265, 20, eyebrow, badge_bg, badge_fg)
        sb.text(378, py + 56, title, size=13, bold=True, rgb=DARK)
        words = body.split()
        lines, cur = [], ""
        for w in words:
            if len(cur + " " + w) <= 84:
                cur = (cur + " " + w).strip()
            else:
                lines.append(cur)
                cur = w
        if cur:
            lines.append(cur)
        for li, ln in enumerate(lines[:2]):
            sb.text(378, py + 78 + li * 16, ln, size=10, bold=False, rgb=MUTED)

    # =========================================================================
    # SLIDE 3: YOUR USERS
    # =========================================================================
    sb.new_page()
    sb.header_bar(3, TOTAL, "02. Your Users  -  Who We Serve & How They Speak")

    sb.text(48, 82, "YOUR USERS", size=10, bold=True, rgb=ORANGE)
    sb.text_two_tone(48, 114, "Your Users.", "Designed for Bharat's seniors, regional speakers & family caregivers.", size=22)

    personas = [
        ("PRIMARY PERSONA (AGED 60 - 75)",
         "Urban & Semi-Urban Senior Citizens",
         "140M+ in India",
         [
             "Uses smartphone mainly for family calls & WhatsApp.",
             "Speaks naturally in Hindi, Bengali, or Hinglish.",
             "Needs confirmation spoken OUT LOUD before sending",
             "any message so they never fear pressing a wrong button.",
             "Quote: 'Babu ko message bhej do ki main theek hoon.'"
         ],
         BLUE),
        ("SECONDARY PERSONA",
         "Regional-First & Low-Vision Users",
         "300M+ Regional",
         [
             "Comfortable speaking in mother tongue rather than",
             "navigating English settings or typing Roman script.",
             "Struggles with low-contrast screens and small icons.",
             "Benefits from 64dp+ touch targets, Apple-clean high",
             "contrast cards, and instant voice-read SMS verdicts."
         ],
         GREEN),
        ("ECOSYSTEM BUYER / ENABLER",
         "Working Adult Children & Caregivers",
         "50M+ Families",
         [
             "Constantly worried about parents clicking scam links",
             "or falling for fake bank KYC / OTP fraud calls.",
             "Installs & sets up BharatVoice AI on parents' phones",
             "as a 24/7 voice safety net when they are at work",
             "or living in another city."
         ],
         ORANGE)
    ]

    for i, (role, name, stat, bullets, accent) in enumerate(personas):
        px = 48 + i * 294
        sb.rect_rounded(px, 138, 276, 265, 20, fill_rgb=WHITE, stroke_rgb=BORDER)
        sb.text(px + 20, 166, role, size=9, bold=True, rgb=accent)
        sb.text(px + 20, 190, name, size=13, bold=True, rgb=DARK)
        sb.pill_badge(px + 20, 204, 125, 22, stat, (0.94, 0.95, 0.97), accent)
        for bi, btxt in enumerate(bullets):
            sb.text(px + 20, 250 + bi * 22, btxt, size=10, bold=False, rgb=MUTED)

    # Bottom Insight Banner
    sb.rect_rounded(48, 418, 864, 86, 18, fill_rgb=DARK_CARD)
    sb.text(72, 446, "KEY USER DESIGN PRINCIPLE: ZERO COGNITIVE LOAD & FULL AUDIO TRANSPARENCY", size=10, bold=True, rgb=(0.45, 0.75, 1.0))
    sb.text(72, 470, "Every action follows a predictable 3-step voice loop: (1) User speaks naturally -> (2) App confirms recipient & message out loud ->", size=11, bold=False, rgb=WHITE)
    sb.text(72, 488, "(3) User confirms with 'Haan / Yes / Pathao' or single big tap. No hidden menus, no typing, no account login barriers.", size=11, bold=False, rgb=DARK_MUTED)

    # =========================================================================
    # SLIDE 4: THE SOLUTION & CORE PRODUCT FLOWS
    # =========================================================================
    sb.new_page()
    sb.header_bar(4, TOTAL, "03. The Solution  -  Three Core Voice-First Workflows")

    sb.text(48, 82, "THE SOLUTION", size=10, bold=True, rgb=ORANGE)
    sb.text_two_tone(48, 114, "BharatVoice AI.", "One voice assistant for communication and proactive fraud defense.", size=22)

    flows = [
        ("WORKFLOW 1", "Voice WhatsApp & SMS", BLUE,
         [
             "Natural Multilingual Commands:",
             "Understands 'Send WhatsApp to Rahul'",
             "or 'Riya ke bol ami bhalo achi'.",
             "",
             "Real Contact Matching:",
             "Matches device contacts (READ_CONTACTS)",
             "and resolves ambiguity out loud.",
             "",
             "Mandatory Voice Confirmation:",
             "Reads recipient + message back before",
             "opening WhatsApp or SMS intent."
         ]),
        ("WORKFLOW 2", "Today's SMS Scam Shield", ORANGE,
         [
             "Automatic Inbox Triage:",
             "Lists Today's SMS and tags each message",
             "with a clear SAFE or UNSAFE badge.",
             "",
             "Plain-Language Explanation:",
             "Explains *why* an SMS is dangerous",
             "(OTP request, fake KYC, suspicious link).",
             "",
             "Spoken Out Loud in 3 Languages:",
             "Reads safety advice in English, Hindi,",
             "or Bengali with one tap."
         ]),
        ("WORKFLOW 3", "2-Voice Live Call Guard", RED,
         [
             "Realistic Two-Voice Dialogue:",
             "Step 1: Caller speaks from the other side",
             "(deep voice, pitch 0.68) asking for OTP",
             "or confirming a hospital appointment.",
             "",
             "Step 2: AI Guardian Intervenes:",
             "BharatVoice AI immediately speaks out",
             "loud (clear voice, pitch 1.08) warning:",
             "'UNSAFE CALL! Hang up immediately!'",
             "",
             "Prominent 1-Tap 'End Call' Action."
         ])
    ]

    for i, (tag, title, color, lines) in enumerate(flows):
        px = 48 + i * 294
        sb.rect_rounded(px, 138, 276, 366, 22, fill_rgb=WHITE, stroke_rgb=BORDER)
        sb.pill_badge(px + 20, 160, 105, 22, tag, (0.94, 0.95, 0.97), color)
        sb.text(px + 20, 210, title, size=16, bold=True, rgb=DARK)
        sb.line(px + 20, 226, px + 256, 226, rgb=BORDER, width=1.0)
        for li, ln in enumerate(lines):
            is_header = ln.endswith(":")
            sb.text(
                px + 20,
                252 + li * 21,
                ln,
                size=11 if is_header else 10,
                bold=is_header,
                rgb=DARK if is_header else MUTED
            )

    # =========================================================================
    # SLIDE 5: WHAT IT DEPENDS ON (TECHNICAL & SYSTEM DEPENDENCIES)
    # =========================================================================
    sb.new_page()
    sb.header_bar(5, TOTAL, "04. What It Depends On  -  Architecture, OS Capabilities & Dependencies")

    sb.text(48, 82, "WHAT IT DEPENDS ON", size=10, bold=True, rgb=ORANGE)
    sb.text_two_tone(48, 114, "System Dependencies.", "Built on native Android & browser standards with zero backend lock-in.", size=21)

    deps = [
        ("1. SPEECH & VOICE ENGINE", "On-Device STT + Dual-Pitch TTS", BLUE,
         [
             "Android: SpeechRecognizer + TextToSpeech APIs.",
             "Web Demo: Web Speech API (window.speechSynthesis).",
             "Locale packs: en-IN, hi-IN, bn-IN on user device.",
             "Dual-pitch synthesis differentiates Caller (0.68x)",
             "from BharatVoice AI Safety Guardian (1.08x)."
         ]),
        ("2. ANDROID OS PERMISSIONS & INTENTS", "Hardware & App Bridge (Real Device)", GREEN,
         [
             "READ_CONTACTS: Matches real phonebook names.",
             "READ_SMS: Scans Today's SMS inbox locally.",
             "RECORD_AUDIO: Captures live voice commands.",
             "Package Visibility (<queries> com.whatsapp):",
             "Deep-links message drafts to WhatsApp / SMS app."
         ]),
        ("3. DETERMINISTIC FRAUD & NLP ENGINE", "Sub-10ms Offline Heuristic Classifier", ORANGE,
         [
             "TranscriptNormalizer + IntentRecognizer:",
             "Parses English, Hindi, Bengali & Hinglish grammar.",
             "ScamSmsAnalyzer & CallFraudAnalyzer:",
             "Weighted risk scoring on OTP/PIN requests, urgency,",
             "KYC suspension threats, and shortened phishing URLs."
         ]),
        ("4. PRIVACY & DEPLOYMENT INFRASTRUCTURE", "Zero External Database / Zero API Key", DARK,
         [
             "Android: Kotlin + Jetpack Compose + DataStore.",
             "Web Companion: React 19 + TypeScript + Vite.",
             "Graceful Fallback: When run in browser or without",
             "SIM card, automatically falls back to realistic Indian",
             "contacts, SMS inbox & 2-voice call simulations."
         ])
    ]

    for i, (tag, title, accent, bullets) in enumerate(deps):
        col = i % 2
        row = i // 2
        px = 48 + col * 442
        py = 138 + row * 188
        sb.rect_rounded(px, py, 422, 172, 20, fill_rgb=WHITE, stroke_rgb=BORDER)
        sb.text(px + 22, py + 26, tag, size=9, bold=True, rgb=accent)
        sb.text(px + 22, py + 48, title, size=14, bold=True, rgb=DARK)
        sb.line(px + 22, py + 62, px + 400, py + 62, rgb=BORDER, width=1.0)
        for bi, btxt in enumerate(bullets):
            sb.text(px + 22, py + 84 + bi * 17, btxt, size=10, bold=False, rgb=MUTED)

    # =========================================================================
    # SLIDE 6: LAUNCH PLAN & GO-TO-MARKET ROADMAP
    # =========================================================================
    sb.new_page()
    sb.header_bar(6, TOTAL, "05. Your Launch Plan  -  Phased Rollout & Distribution Strategy")

    sb.text(48, 82, "YOUR LAUNCH PLAN", size=10, bold=True, rgb=ORANGE)
    sb.text_two_tone(48, 114, "Launch Plan.", "From family-installed safety utility to nationwide elder fraud shield.", size=22)

    phases = [
        ("PHASE 1  |  MONTHS 1 - 2",
         "Community Beta & Family Onboarding",
         "Target: 5,000 Seniors",
         BLUE,
         [
             "Launch lightweight Android APK + Web Companion",
             "for instant testing by adult children & caregivers.",
             "Partner with 25+ Resident Welfare Associations",
             "(RWAs), Senior Citizen Clubs & laughter clubs in",
             "Delhi NCR, Kolkata & Mumbai for hands-on camps.",
             "Collect real-world regional voice accents (hi-IN,",
             "bn-IN, Hinglish) to tune false-positive rates."
         ]),
        ("PHASE 2  |  MONTHS 3 - 6",
         "Play Store Launch & Regional Expansion",
         "Target: 100,000+ Installs",
         ORANGE,
         [
             "Public Google Play Store launch with 'Caregiver",
             "Setup Link' ('Send BharatVoice to Maa/Baba').",
             "Expand language support to Marathi, Tamil, Telugu,",
             "and Gujarati using on-device Android TTS voices.",
             "Add optional Android NotificationListenerService",
             "to read incoming SMS alerts out loud in real time",
             "while adhering to Google Play policy guidelines."
         ]),
        ("PHASE 3  |  MONTHS 6 - 12",
         "Bank CSR, Telecom & OEM Preloads",
         "Target: 1M+ Protected Elders",
         GREEN,
         [
             "Partner with PSU & private bank CSR cyber-safety",
             "drives (SBI / HDFC senior citizen pension branches).",
             "Integrate with National Cyber Crime Helpline (1930)",
             "awareness campaigns as a free safety utility.",
             "License OEM 'Senior Simple Mode' voice shield for",
             "entry-level smartphones sold across Tier-2/3 India."
         ])
    ]

    for i, (phase, title, target, color, items) in enumerate(phases):
        px = 48 + i * 294
        sb.rect_rounded(px, 138, 276, 260, 20, fill_rgb=WHITE, stroke_rgb=BORDER)
        sb.text(px + 20, 164, phase, size=9, bold=True, rgb=color)
        sb.text(px + 20, 188, title, size=13, bold=True, rgb=DARK)
        sb.pill_badge(px + 20, 202, 155, 22, target, (0.94, 0.95, 0.97), color)
        for bi, it in enumerate(items):
            sb.text(px + 20, 246 + bi * 20, it, size=10, bold=False, rgb=MUTED)

    # Bottom Success Metrics Bar
    sb.rect_rounded(48, 414, 864, 90, 18, fill_rgb=DARK_CARD)
    sb.text(72, 440, "KEY LAUNCH KPIs & SUCCESS METRICS", size=10, bold=True, rgb=(0.35, 0.85, 0.50))
    metrics = [
        ("< 10 ms", "On-Device Scam Triage Latency"),
        ("95%+ Accuracy", "On Top-50 Indian Scam Patterns"),
        ("0 Bytes", "Personal SMS Sent to External Servers"),
        ("< 3 Taps / 1 Voice", "To Complete Any Family Message")
    ]
    for mi, (mval, mlabel) in enumerate(metrics):
        mx = 72 + mi * 208
        sb.text(mx, 468, mval, size=17, bold=True, rgb=WHITE)
        sb.text(mx, 488, mlabel, size=10, bold=False, rgb=DARK_MUTED)

    # =========================================================================
    # SLIDE 7: LIVE PROTOTYPE & JUDGE EVALUATION GUIDE
    # =========================================================================
    sb.new_page()
    sb.header_bar(7, TOTAL, "06. Prototype Summary  -  Try BharatVoice AI Live Today")

    sb.rect_rounded(48, 72, 864, 432, 24, fill_rgb=DARK_CARD)
    sb.pill_badge(80, 104, 245, 24, "READY FOR JUDGE EVALUATION", (0.18, 0.24, 0.34), (0.45, 0.75, 1.0))

    sb.text(80, 168, "Experience BharatVoice AI Live.", size=34, bold=True, rgb=WHITE)
    sb.text(80, 200, "Both the Native Android App (Kotlin + Jetpack Compose) and the Responsive Web Companion are ready to test.", size=13, bold=False, rgb=DARK_MUTED)

    cards = [
        ("1. VOICE WHATSAPP / SMS",
         "Tap 'Send WhatsApp to Rahul'",
         "Hear BharatVoice AI confirm the contact and draft out loud in English, Hindi, or Bengali before opening WhatsApp."),
        ("2. TODAY'S SMS INBOX",
         "Tap Any SAFE or UNSAFE SMS",
         "See Today's 4 pre-loaded SMS messages marked SAFE or UNSAFE and hear the risk explanation read out loud."),
        ("3. 2-VOICE CALL DEMO",
         "Tap Scam vs Safe Call Demo",
         "Hear the Fake Caller voice speak first from the other side, followed by BharatVoice AI's live safety warning.")
    ]
    for ci, (ctag, ctitle, cdesc) in enumerate(cards):
        cx = 80 + ci * 272
        sb.rect_rounded(cx, 232, 256, 175, 18, fill_rgb=(0.17, 0.17, 0.19))
        sb.text(cx + 18, 260, ctag, size=9, bold=True, rgb=(0.45, 0.75, 1.0))
        sb.text(cx + 18, 286, ctitle, size=13, bold=True, rgb=WHITE)
        words = cdesc.split()
        lines, cur = [], ""
        for w in words:
            if len(cur + " " + w) <= 34:
                cur = (cur + " " + w).strip()
            else:
                lines.append(cur)
                cur = w
        if cur:
            lines.append(cur)
        for li, ln in enumerate(lines[:4]):
            sb.text(cx + 18, 314 + li * 18, ln, size=11, bold=False, rgb=DARK_MUTED)

    sb.text(80, 448, "BharatVoice AI  -  Your Voice, Your Access, Your Independence.", size=15, bold=True, rgb=WHITE)
    sb.text(80, 472, "Built with Kotlin, Jetpack Compose, Material 3, React + TypeScript & On-Device Multilingual Speech Intelligence.", size=11, bold=False, rgb=DARK_MUTED)

    sb.finish()
    return sb.build_pdf_bytes()


def main():
    pdf_bytes = generate_deck()
    targets = [
        "BharatVoice_AI_Pitch_Deck.pdf",
        "web-demo/public/BharatVoice_AI_Pitch_Deck.pdf",
        "/.aistudio/artifacts/brain/e63edb97-201a-42e4-9ee5-8c68667ea999/BharatVoice_AI_Pitch_Deck.pdf"
    ]
    os.makedirs("web-demo/public", exist_ok=True)
    os.makedirs("/.aistudio/artifacts/brain/e63edb97-201a-42e4-9ee5-8c68667ea999", exist_ok=True)

    for t in targets:
        with open(t, "wb") as f:
            f.write(pdf_bytes)
        print(f"Generated PDF: {t} ({len(pdf_bytes)} bytes)")


if __name__ == "__main__":
    main()
