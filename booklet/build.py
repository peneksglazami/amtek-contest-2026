"""Build the contest booklet from the Windows-1251 problem statements."""

import argparse
import base64
from datetime import date
from html import escape, unescape
import json
import os
from pathlib import Path
import re
import shutil
from string import Template
import struct
import subprocess
import tempfile


BOOKLET_DIR = Path(__file__).resolve().parent
ROOT = BOOKLET_DIR.parent
LETTERS = "ABCDEFGHIJ"
CONTEST_DATE = date(2026, 12, 23)
TITLE = "Задачи открытого чемпионата по программированию лицея АМТЭК"
DEFAULT_PDF = ROOT / "amtek-2026-problems.pdf"


def make_examples(match):
    rows = re.findall(r"<tr\b[^>]*>(.*?)</tr>", match[0], re.S | re.I)
    if len(rows) < 2:
        raise ValueError("в таблице примеров ожидаются заголовок и хотя бы один пример")

    examples = []
    for row in rows[1:]:
        cells = re.findall(r"<td\b[^>]*>(.*?)</td>", row, re.S | re.I)
        if len(cells) != 2:
            raise ValueError("в примере ожидаются столбцы входных и выходных данных")
        formatted = []
        for cell in cells:
            lines = re.findall(r"<p\b[^>]*>(.*?)</p>", cell, re.S | re.I)
            if not lines or any(re.search(r"<[a-z/]", line, re.I) for line in lines):
                raise ValueError("в ячейке примера ожидается один HTML-абзац на строку данных")
            data = "\n".join(unescape(line).strip() for line in lines)
            formatted.append(f"<td><pre>{escape(data)}</pre></td>")
        examples.append("<tr>" + "".join(formatted) + "</tr>")
    return (
        '<h2 class="examples-heading">Примеры</h2>'
        '<table class="samples"><thead><tr><th scope="col"><code>input.txt</code></th>'
        '<th scope="col">Стандартный поток вывода</th></tr></thead><tbody>'
        + "\n".join(examples)
        + "</tbody></table>"
    )


def load_problem(letter, template):
    sources = sorted((ROOT / f"problem{letter}").glob("*.htm"))
    if len(sources) != 1:
        raise ValueError(f"в problem{letter} ожидается один файл условия .htm")
    source = sources[0]
    try:
        return parse_problem(letter, source, template)
    except (ValueError, OSError, struct.error) as error:
        raise ValueError(f"{source.relative_to(ROOT)}: {error}") from error


def parse_problem(letter, source, template):
    html = source.read_text(encoding="cp1251")
    title = re.search(r"<title>\s*" + letter + r"\s+-\s+(.+?)\s*</title>", html, re.I)
    body = re.search(r"<body\b[^>]*>(.*?)</body>", html, re.S | re.I)
    if not title or not body:
        raise ValueError("ожидаются заголовок задачи и блок <body>")
    name = unescape(title[1])
    parts = re.split(r"<p[^>]*>\s*<b>Условие задачи</b>\s*</p>", body[1], maxsplit=1, flags=re.I)
    if len(parts) != 2:
        raise ValueError("не найден заголовок «Условие задачи»")
    metadata, statement = parts

    def limit(label):
        match = re.search(label + r":\s*<b>\s*(.*?)</b>", metadata, re.S | re.I)
        if not match:
            raise ValueError(f"не найдено поле «{label}»")
        return " ".join(unescape(match[1]).split())

    time_limit = limit("Ограничение по времени").removesuffix(" на тест")
    memory_limit = limit("Ограничение по памяти").replace(" Мб", " МБ")

    headings = {
        "Входные данные": ' class="input-heading"',
        "Выходные данные": "",
        "Пояснение к примеру": "",
        "Пояснение к примерам": "",
    }
    for heading, attributes in headings.items():
        statement, count = re.subn(
            rf"<p[^>]*>\s*<b>{heading}</b>\s*</p>",
            f"<h2{attributes}>{heading}</h2>",
            statement,
            flags=re.I,
        )
        if heading in ("Входные данные", "Выходные данные") and count != 1:
            raise ValueError(f"ожидается один заголовок «{heading}»")

    statement, table_count = re.subn(
        r"<table\b[^>]*>.*?</table>", make_examples, statement, flags=re.S | re.I
    )
    if table_count != 1:
        raise ValueError("ожидается одна таблица примеров")

    def embed_diagram(match):
        # Inline the asset so the browser can print from an isolated temporary folder.
        src, alt = match.groups()
        image = (source.parent / unescape(src)).read_bytes()
        if not image.startswith(b"\x89PNG\r\n\x1a\n"):
            raise ValueError(f"ожидается схема в формате PNG ({src})")
        width, height = struct.unpack(">II", image[16:24])
        encoded = base64.b64encode(image).decode("ascii")
        return (
            f'<figure class="diagram"><img src="data:image/png;base64,{encoded}" '
            f'width="{width}" height="{height}" alt="{escape(unescape(alt))}"></figure>'
        )

    statement = re.sub(
        r'<p>\s*<img\s+src="([^"]+)"[^>]+alt="([^"]*)"[^>]*>\s*</p>',
        embed_diagram,
        statement,
        flags=re.I,
    )
    if re.search(r'<img\b(?!\s+src="data:image/png;base64,)', statement, re.I):
        raise ValueError("для схемы ожидается <p><img src=\"имя.png\" … alt=\"описание\"></p>")
    if letter == "A":
        # Keep the explanations together when placing the illustration on the first page.
        figures = re.findall(r'<figure class="diagram">.*?</figure>', statement)
        for figure in figures:
            statement = statement.replace(figure, "", 1)
        statement += "\n".join(figures)

    return name, template.substitute(
        letter=letter,
        name=escape(name),
        time_limit=escape(time_limit),
        memory_limit=escape(memory_limit),
        statement=statement,
    )


def render_html(template, problems, page_numbers):
    contents = []
    footers = []
    for letter, (name, _) in problems.items():
        number = page_numbers.get(letter, "—")
        contents.append(
            f'<li><a href="#problem-{letter}"><b>{letter}</b><span>{escape(name)}</span>'
            f'<span class="page-number">{number}</span></a></li>'
        )
        label = json.dumps(f"Задача {letter}. {name}", ensure_ascii=False).replace("<", r"\3c ")
        footers.append(f"@page p{letter} {{ @bottom-left {{ content: {label}; }} }}")
    return template.substitute(
        title=escape(TITLE),
        date=CONTEST_DATE.strftime("%d.%m.%Y"),
        iso_date=CONTEST_DATE.isoformat(),
        contents="\n".join(contents),
        problem_footers="\n".join(footers),
        problems="\n".join(statement for _, statement in problems.values()),
    )


def find_browser():
    for command in ("chrome", "chromium", "chromium-browser", "google-chrome", "msedge", "microsoft-edge"):
        executable = shutil.which(command)
        if executable:
            return executable

    for variable in ("ProgramFiles", "ProgramFiles(x86)", "LOCALAPPDATA"):
        directory = os.environ.get(variable)
        if not directory:
            continue
        for relative in ("Google/Chrome/Application/chrome.exe", "Microsoft/Edge/Application/msedge.exe"):
            executable = Path(directory, relative)
            if executable.is_file():
                return str(executable)
    mac_chrome = Path("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome")
    if mac_chrome.is_file():
        return str(mac_chrome)
    raise ValueError("браузер Chrome, Chromium или Edge не найден. Укажите путь через --browser.")


def print_pdf(browser, html_file, pdf_file, profile):
    result = subprocess.run(
        [
            browser,
            "--headless",
            "--disable-gpu",
            "--disable-background-networking",
            "--no-first-run",
            "--no-pdf-header-footer",
            f"--user-data-dir={profile}",
            f"--print-to-pdf={pdf_file}",
            html_file.as_uri(),
        ],
        capture_output=True,
        text=True,
        errors="replace",
        timeout=120,
    )
    if result.returncode or not pdf_file.is_file():
        raise ValueError(f"браузер не создал PDF. {result.stderr.strip()}")


def read_page_numbers(pdf_file, pdf_reader):
    reader = pdf_reader(pdf_file)
    destinations = {name.removeprefix("/"): dest for name, dest in reader.named_destinations.items()}
    numbers = {}
    for letter in LETTERS:
        destination = destinations.get(f"problem-{letter}")
        if destination is None:
            raise ValueError(f"в PDF отсутствует ссылка на задачу {letter}")
        page = reader.get_destination_page_number(destination)
        if page is None or page < 1:
            raise ValueError(f"в PDF некорректная страница для задачи {letter}")
        numbers[letter] = page + 1
    return numbers


def save_pdf(pdf_file, output):
    output.parent.mkdir(parents=True, exist_ok=True)
    # Stage beside the destination so replacing an older PDF works across drives.
    with tempfile.NamedTemporaryFile(dir=output.parent, suffix=".pdf", delete=False) as staged:
        staged_path = Path(staged.name)
    try:
        shutil.copyfile(pdf_file, staged_path)
        staged_path.replace(output)
    finally:
        staged_path.unlink(missing_ok=True)


def build_pdf(browser, output, pdf_reader):
    booklet_template = Template((BOOKLET_DIR / "booklet.html").read_text(encoding="utf-8"))
    problem_template = Template((BOOKLET_DIR / "problem.html").read_text(encoding="utf-8"))
    problems = {letter: load_problem(letter, problem_template) for letter in LETTERS}
    with tempfile.TemporaryDirectory(prefix="amtek-booklet-") as directory:
        work = Path(directory).resolve()
        html_file = work / "booklet.html"
        proof = work / "proof.pdf"
        final_pdf = work / "booklet.pdf"

        # The first pass discovers the positions of the same links used by the contents.
        html_file.write_text(render_html(booklet_template, problems, {}), encoding="utf-8")
        print_pdf(browser, html_file, proof, work / "chrome")
        page_numbers = read_page_numbers(proof, pdf_reader)

        html_file.write_text(render_html(booklet_template, problems, page_numbers), encoding="utf-8")
        print_pdf(browser, html_file, final_pdf, work / "chrome")
        if read_page_numbers(final_pdf, pdf_reader) != page_numbers:
            raise ValueError("номера страниц в оглавлении изменились при повторной вёрстке")
        save_pdf(final_pdf, output)


def main():
    parser = argparse.ArgumentParser(description="Собрать PDF с задачами чемпионата АМТЭК.")
    parser.add_argument("-o", "--output", type=Path, default=DEFAULT_PDF, help="путь к выходному PDF")
    parser.add_argument("--browser", help="путь к установленному Chrome, Chromium или Edge")
    args = parser.parse_args()
    try:
        from pypdf import PdfReader
        from pypdf.errors import PdfReadError
    except ImportError:
        parser.exit(1, "Для сборки установите pypdf: python -m pip install pypdf\n")

    output = args.output.resolve()
    try:
        build_pdf(args.browser or find_browser(), output, PdfReader)
    except (ValueError, OSError, PdfReadError, subprocess.TimeoutExpired) as error:
        parser.exit(1, f"Сборка PDF не удалась: {error}\n")
    print(output)


if __name__ == "__main__":
    main()
