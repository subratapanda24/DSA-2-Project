#!/usr/bin/env python3
"""Convert project Markdown deliverables into styled PDFs via headless Chrome."""

import html
import os
import re
import subprocess
import tempfile
from pathlib import Path

CHROME_BIN = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / "docs" / "pdf"

REPORT_CSS = """
@page {
  size: A4;
  margin: 16mm 16mm 18mm 16mm;
}
body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  font-size: 10.2pt;
  line-height: 1.48;
  color: #1e293b;
  max-width: 100%;
}
h1 {
  font-size: 18pt;
  color: #0f172a;
  border-bottom: 2px solid #2563eb;
  padding-bottom: 6px;
  margin-top: 0;
}
h2 {
  font-size: 13.2pt;
  color: #1e40af;
  margin-top: 18px;
  margin-bottom: 6px;
  border-bottom: 1px solid #e2e8f0;
  padding-bottom: 3px;
  page-break-after: avoid;
}
h3 {
  font-size: 11.2pt;
  color: #0f172a;
  margin-top: 12px;
  margin-bottom: 4px;
  page-break-after: avoid;
}
p, li {
  margin-top: 4px;
  margin-bottom: 5px;
}
ul, ol {
  padding-left: 20px;
}
code {
  font-family: "SFMono-Regular", Menlo, Consolas, monospace;
  font-size: 8.8pt;
  background: #f1f5f9;
  padding: 1px 4px;
  border-radius: 3px;
  color: #0f172a;
}
pre {
  background: #f8fafc;
  border: 1px solid #cbd5e1;
  border-left: 3px solid #2563eb;
  border-radius: 4px;
  padding: 8px 10px;
  font-family: "SFMono-Regular", Menlo, Consolas, monospace;
  font-size: 8.3pt;
  line-height: 1.38;
  overflow-x: auto;
  white-space: pre-wrap;
  page-break-inside: avoid;
}
pre code {
  background: none;
  padding: 0;
}
table {
  width: 100%;
  border-collapse: collapse;
  margin: 10px 0 14px 0;
  font-size: 8.6pt;
  page-break-inside: auto;
}
tr {
  page-break-inside: avoid;
}
th, td {
  border: 1px solid #cbd5e1;
  padding: 5px 7px;
  text-align: left;
}
th {
  background: #eff6ff;
  color: #1e3a8a;
  font-weight: 600;
}
tr:nth-child(even) td {
  background: #f8fafc;
}
img {
  display: block;
  max-width: 96%;
  height: auto;
  margin: 10px auto;
  border: 1px solid #e2e8f0;
  border-radius: 4px;
  page-break-inside: avoid;
}
hr {
  border: none;
  border-top: 1px solid #cbd5e1;
  margin: 14px 0;
}
a {
  color: #2563eb;
  text-decoration: none;
}
"""

SLIDES_CSS = """
@page {
  size: A4 landscape;
  margin: 14mm 18mm;
}
body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  font-size: 13pt;
  line-height: 1.5;
  color: #0f172a;
}
.slide {
  page-break-after: always;
  padding: 12px 16px;
  border: 1px solid #dbeafe;
  border-top: 6px solid #2563eb;
  border-radius: 6px;
  background: #ffffff;
  min-height: 150mm;
  box-sizing: border-box;
}
.slide:last-child {
  page-break-after: auto;
}
h1 {
  font-size: 20pt;
  color: #1e3a8a;
  margin-top: 0;
  margin-bottom: 8px;
}
h2 {
  font-size: 17pt;
  color: #1e40af;
  border-bottom: 2px solid #93c5fd;
  padding-bottom: 6px;
  margin-top: 4px;
}
ul {
  padding-left: 24px;
}
li {
  margin-bottom: 8px;
}
code {
  font-family: "SFMono-Regular", Menlo, Consolas, monospace;
  font-size: 11pt;
  background: #f1f5f9;
  padding: 2px 5px;
  border-radius: 3px;
}
a {
  color: #2563eb;
  text-decoration: none;
}
"""


def clean_latex_inline(text: str) -> str:
    """Convert simple LaTeX math spans to readable Unicode/HTML for clean PDF rendering."""
    replacements = {
        r"\approx": "≈",
        r"\le": "≤",
        r"\ge": "≥",
        r"\neq": "≠",
        r"\times": "×",
        r"\cdot": "·",
        r"\implies": "⇒",
        r"\rightarrow": "→",
        r"\forall": "∀",
        r"\in": "∈",
        r"\Theta": "Θ",
        r"\Sigma": "Σ",
        r"\lceil": "⌈",
        r"\rceil": "⌉",
        r"\log_2": "log₂",
        r"\log": "log",
        r"\text{": "",
        r"\;": " ",
        r"\,": " ",
    }

    def replace_math(match):
        expr = match.group(1)
        for k, v in replacements.items():
            expr = expr.replace(k, v)
        expr = expr.replace("{", "").replace("}", "")
        expr = re.sub(r"\^2\b", "²", expr)
        expr = re.sub(r"\^n\b", "ⁿ", expr)
        return f"<i>{expr}</i>"

    text = re.sub(r"\$\$(.+?)\$\$", replace_math, text)
    text = re.sub(r"\$(.+?)\$", replace_math, text)
    return text


def format_inline(text: str, base_dir: Path) -> str:
    text = clean_latex_inline(text)
    escaped = html.escape(text, quote=False)

    # Restore <i> tags created by clean_latex_inline
    escaped = escaped.replace("&lt;i&gt;", "<i>").replace("&lt;/i&gt;", "</i>")

    # Inline code
    escaped = re.sub(r"`([^`]+)`", lambda m: f"<code>{m.group(1)}</code>", escaped)
    # Bold & italic
    escaped = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", escaped)
    escaped = re.sub(r"\*(.+?)\*", r"<em>\1</em>", escaped)

    # Images ![alt](path)
    def img_repl(m):
        alt, src = m.group(1), m.group(2)
        resolved = (base_dir / src).resolve()
        return f'<img src="file://{resolved}" alt="{alt}" />'

    escaped = re.sub(r"!\[([^\]]*)\]\(([^)]+)\)", img_repl, escaped)

    # Links [text](path)
    def link_repl(m):
        label, target = m.group(1), m.group(2)
        if not target.startswith("http"):
            resolved = (base_dir / target).resolve()
            return f'<a href="file://{resolved}">{label}</a>'
        return f'<a href="{target}">{label}</a>'

    escaped = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", link_repl, escaped)
    return escaped


def markdown_to_html(md_text: str, base_dir: Path) -> str:
    lines = md_text.splitlines()
    out = []
    i = 0
    in_code = False
    code_lines = []
    in_ul = False
    in_ol = False

    def close_lists():
        nonlocal in_ul, in_ol
        if in_ul:
            out.append("</ul>")
            in_ul = False
        if in_ol:
            out.append("</ol>")
            in_ol = False

    while i < len(lines):
        line = lines[i]

        if line.strip().startswith("```"):
            close_lists()
            if not in_code:
                in_code = True
                code_lines = []
            else:
                in_code = False
                out.append("<pre><code>" + html.escape("\n".join(code_lines)) + "</code></pre>")
            i += 1
            continue

        if in_code:
            code_lines.append(line)
            i += 1
            continue

        stripped = line.strip()
        if not stripped:
            close_lists()
            i += 1
            continue

        if stripped == "---":
            close_lists()
            out.append("<hr />")
            i += 1
            continue

        # Headings
        m_head = re.match(r"^(#{1,4})\s+(.*)$", stripped)
        if m_head:
            close_lists()
            level = len(m_head.group(1))
            out.append(f"<h{level}>{format_inline(m_head.group(2), base_dir)}</h{level}>")
            i += 1
            continue

        # Tables
        if stripped.startswith("|") and i + 1 < len(lines) and lines[i + 1].strip().startswith("|") and "---" in lines[i + 1]:
            close_lists()
            headers = [c.strip() for c in stripped.strip("|").split("|")]
            out.append("<table><thead><tr>")
            for h in headers:
                out.append(f"<th>{format_inline(h, base_dir)}</th>")
            out.append("</tr></thead><tbody>")
            i += 2
            while i < len(lines) and lines[i].strip().startswith("|"):
                cols = [c.strip() for c in lines[i].strip().strip("|").split("|")]
                out.append("<tr>")
                for c in cols:
                    out.append(f"<td>{format_inline(c, base_dir)}</td>")
                out.append("</tr>")
                i += 1
            out.append("</tbody></table>")
            continue

        # Unordered list
        m_ul = re.match(r"^[-*]\s+(.*)$", stripped)
        if m_ul:
            if in_ol:
                out.append("</ol>")
                in_ol = False
            if not in_ul:
                out.append("<ul>")
                in_ul = True
            out.append(f"<li>{format_inline(m_ul.group(1), base_dir)}</li>")
            i += 1
            continue

        # Ordered list
        m_ol = re.match(r"^\d+\.\s+(.*)$", stripped)
        if m_ol:
            if in_ul:
                out.append("</ul>")
                in_ul = False
            if not in_ol:
                out.append("<ol>")
                in_ol = True
            out.append(f"<li>{format_inline(m_ol.group(1), base_dir)}</li>")
            i += 1
            continue

        close_lists()
        out.append(f"<p>{format_inline(stripped, base_dir)}</p>")
        i += 1

    close_lists()
    return "\n".join(out)


def render_pdf(html_body: str, css: str, title: str, pdf_path: Path):
    pdf_path.parent.mkdir(parents=True, exist_ok=True)
    full_html = f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <title>{html.escape(title)}</title>
  <style>{css}</style>
</head>
<body>
{html_body}
</body>
</html>
"""
    with tempfile.NamedTemporaryFile("w", suffix=".html", delete=False, encoding="utf-8") as tmp:
        tmp.write(full_html)
        tmp_path = tmp.name

    try:
        subprocess.run(
            [
                CHROME_BIN,
                "--headless",
                "--disable-gpu",
                "--no-pdf-header-footer",
                f"--print-to-pdf={pdf_path}",
                f"file://{tmp_path}",
            ],
            check=True,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL,
        )
    finally:
        os.unlink(tmp_path)


def export_slides(md_path: Path, pdf_path: Path):
    raw = md_path.read_text(encoding="utf-8")
    sections = [s.strip() for s in raw.split("\n---\n") if s.strip()]
    # Merge title banner (sections[0]) into Slide 1 (sections[1])
    if len(sections) >= 2 and sections[0].startswith("# ") and "## Slide 1" in sections[1]:
        sections[1] = sections[0] + "\n\n" + sections[1]
        sections = sections[1:]

    slide_divs = []
    for sec in sections:
        body = markdown_to_html(sec, md_path.parent)
        slide_divs.append(f'<div class="slide">{body}</div>')
    render_pdf("\n".join(slide_divs), SLIDES_CSS, "Case Study 140 Presentation", pdf_path)


def main():
    docs = [
        (ROOT / "docs" / "analytical_report.md", OUT_DIR / "analytical_report.pdf", "Analytical Report — Case Study 140"),
        (ROOT / "docs" / "algorithm_design.md", OUT_DIR / "algorithm_design.pdf", "Algorithm Design — Case Study 140"),
        (ROOT / "results" / "summary_table.md", OUT_DIR / "benchmark_summary_table.pdf", "Benchmark Summary Table — Case Study 140"),
    ]
    college_report = Path("/tmp/college_project_report.md")
    if college_report.exists():
        body = markdown_to_html(college_report.read_text(encoding="utf-8"), ROOT / "docs")
        render_pdf(body, REPORT_CSS, "DSA-2 College Project Report — Case Study 140", OUT_DIR / "college_project_report.pdf")
        print(f"Created {OUT_DIR / 'college_project_report.pdf'}")

    for src, dst, title in docs:
        if not src.exists():
            continue
        body = markdown_to_html(src.read_text(encoding="utf-8"), src.parent)
        render_pdf(body, REPORT_CSS, title, dst)
        print(f"Created {dst}")

    pres_path = ROOT / "docs" / "presentation.md"
    if not pres_path.exists() and Path("/tmp/presentation_head.md").exists():
        pres_path = Path("/tmp/presentation_head.md")
    if pres_path.exists():
        raw = pres_path.read_text(encoding="utf-8")
        sections = [s.strip() for s in raw.split("\n---\n") if s.strip()]
        if len(sections) >= 2 and sections[0].startswith("# ") and "## Slide 1" in sections[1]:
            sections[1] = sections[0] + "\n\n" + sections[1]
            sections = sections[1:]
        slide_divs = [f'<div class="slide">{markdown_to_html(sec, ROOT / "docs")}</div>' for sec in sections]
        render_pdf("\n".join(slide_divs), SLIDES_CSS, "Case Study 140 Presentation", OUT_DIR / "presentation_slides.pdf")
        print(f"Created {OUT_DIR / 'presentation_slides.pdf'}")


if __name__ == "__main__":
    main()
