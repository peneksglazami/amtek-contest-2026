"""Build a YANDEX archive per task."""

import argparse
from dataclasses import dataclass
from html import unescape
from pathlib import Path
import re
from tempfile import TemporaryDirectory
from zipfile import ZIP_DEFLATED, ZipFile

if __package__:
    from .native import problem_entries
else:
    from native import problem_entries


ROOT = Path(__file__).resolve().parent.parent
SHORT_NAMES = {
    "A": "mandarins",
    "B": "snow_streak",
    "C": "secret_santa",
    "D": "six_seven",
    "E": "snow_cannon",
    "F": "delivery_rover",
    "G": "dubai_chocolate",
    "H": "labubomat",
    "I": "holiday_ribbons",
    "J": "make_2027",
    "K": "reels_at_recess",
    "L": "gift_wrapping",
    "M": "snake",
    "N": "collage",
    "O": "new_year_garland",
    "P": "robot_laser_tag",
}
LETTERS = "".join(SHORT_NAMES)
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
BLOCK = re.compile(r"<(p|ol|ul)\b[^>]*>(.*?)</\1>", re.I | re.S)
HEADING = r"<p\b[^>]*>\s*<b>\s*{}\s*</b>\s*</p>"
INLINE = re.compile(
    r"<b><i>([A-Za-z]+)<sub>([A-Za-z0-9]+)</sub></i></b>"
    r"|<b><i>([A-Za-z]+)</i></b><sub>(?:<i>)?([A-Za-z0-9]+)(?:</i>)?</sub>"
    r"|(\d+)<sup>(\d+)</sup>"
    r"|<[^>]+>",
    re.I,
)
EMPHASIS = {
    "<b>": "**", "</b>": "**",
    "<i>": "*", "</i>": "*",
    "<u>": "*", "</u>": "*",
}


@dataclass
class Statement:
    name: str
    header: str
    sections: dict[str, str]
    markdown: dict[str, str]
    assets: dict[str, bytes]
    sample_count: int


def markdown_text(text):
    text = re.sub(r"\s+", " ", unescape(text))
    return re.sub(r"([\\#*_\[\]`<$>])", r"\\\1", text)


def inline_markdown(html):
    parts = []
    end = 0
    for token in INLINE.finditer(html):
        parts.append(markdown_text(html[end:token.start()]))
        nested_base, nested_index, base, index, number, exponent = token.groups()
        if nested_base or base:
            parts.append("$" + f"{nested_base or base}_{{{nested_index or index}}}$")
        elif number:
            parts.append("$" + f"{number}^{{{exponent}}}$")
        elif token[0].lower() in EMPHASIS:
            parts.append(EMPHASIS[token[0].lower()])
        else:
            raise ValueError(f"неподдерживаемый HTML в условии: {token[0]}")
        end = token.end()
    parts.append(markdown_text(html[end:]))
    return "".join(parts).strip()


def render_paragraph(html, source, assets):
    image = re.fullmatch(r"<img\s+([^>]+)>", html, re.I | re.S)
    if image:
        attributes = dict(re.findall(r'([\w-]+)\s*=\s*"([^"]*)"', image[1]))
        name = unescape(attributes.get("src", ""))
        if not re.fullmatch(r"[a-zA-Z0-9_-]+\.png", name):
            raise ValueError(f"ожидается локальная схема PNG: {name!r}")
        contents = (source.parent / name).read_bytes()
        if not contents.startswith(PNG_SIGNATURE):
            raise ValueError(f"неверная сигнатура PNG: {name}")
        assets[name] = contents
        alt = markdown_text(attributes.get("alt", ""))
        return f"![{alt}](statements/{name})"

    code = re.fullmatch(r'<font\s+face="Courier New">(.*?)</font>', html, re.I | re.S)
    if code:
        lines = [unescape(line) for line in re.split(r"<br\s*/?>", code[1], flags=re.I)]
        fence = "```"
        return "\n".join([fence, *lines, fence])
    return inline_markdown(html)


def render_section(html, source, assets):
    paragraphs = []
    end = 0
    for block in BLOCK.finditer(html):
        if html[end:block.start()].strip():
            raise ValueError("неожиданная разметка между абзацами")
        kind, content = block[1].lower(), block[2].strip()
        if kind == "p":
            paragraphs.append(render_paragraph(content, source, assets))
        else:
            items = re.split(r"<li>\s*<p\b[^>]*>(.*?)</p>\s*</li>", content, flags=re.I | re.S)
            if len(items) < 3 or any(part.strip() for part in items[::2]):
                raise ValueError("неожиданная разметка списка")
            lines = []
            for index, item in enumerate(items[1::2], 1):
                marker = f"{index}." if kind == "ol" else "-"
                lines.append(f"{marker} {inline_markdown(item)}")
            paragraphs.append("\n".join(lines))
        end = block.end()
    if html[end:].strip():
        raise ValueError("неожиданная разметка после абзацев")
    return "\n\n".join(part for part in paragraphs if part)


def split_heading(html, heading):
    parts = re.split(HEADING.format(heading), html, flags=re.I)
    if len(parts) != 2:
        raise ValueError(f"в условии ожидается один раздел «{heading}»")
    return parts


def validate_samples(table, tests):
    rows = re.findall(r"<tr\b[^>]*>(.*?)</tr>", table, re.I | re.S)[1:]
    if not rows or len(rows) > len(tests) // 2:
        raise ValueError("неверное количество примеров")
    for number, row in enumerate(rows, 1):
        cells = re.findall(r"<td\b[^>]*>(.*?)</td>", row, re.I | re.S)
        if len(cells) != 2:
            raise ValueError(f"в примере {number} ожидаются два столбца")
        for suffix, cell in zip(("", ".a"), cells):
            sample = [unescape(line).strip() for line in re.findall(
                r"<p\b[^>]*>(.*?)</p>", cell, re.I | re.S
            )]
            filename = f"{number:02}{suffix}"
            expected = [line.strip() for line in tests[filename].read_text(encoding="ascii").splitlines()]
            if sample != expected:
                raise ValueError(f"пример {number} расходится с тестовым файлом {filename}")
    return len(rows)


def prepare_statement(letter, source, tests):
    html = source.read_text(encoding="cp1251")
    title = re.search(rf"<title>\s*{letter}\s+-\s+(.+?)\s*</title>", html, re.I)
    body = re.search(r"<body\b[^>]*>(.*?)</body>", html, re.I | re.S)
    if not title or not body:
        raise ValueError("не найден заголовок задачи или блок body")

    header, statement = split_heading(body[1], "Условие задачи")
    legend, statement = split_heading(statement, "Входные данные")
    input_format, statement = split_heading(statement, "Выходные данные")
    parts = re.split(r"<table\b[^>]*>(.*?)</table>", statement, flags=re.I | re.S)
    if len(parts) != 3:
        raise ValueError("в условии ожидается одна таблица примеров")
    output_format, table, notes = parts
    notes = re.sub(HEADING.format("Пояснение к пример(?:у|ам)"), "", notes, count=1, flags=re.I)
    sections = dict(legend=legend, input=input_format, output=output_format, notes=notes)
    assets = {}
    markdown = {name: render_section(section, source, assets) for name, section in sections.items()}
    return Statement(unescape(title[1]), header, sections, markdown, assets, validate_samples(table, tests))


def test_files(module):
    directory = module / "src/test/resources"
    files = {path.name: path for path in directory.iterdir()
             if path.is_file() and re.fullmatch(r"[0-9]{2}(?:\.a)?", path.name)}
    inputs = sorted(name for name in files if len(name) == 2)
    if not inputs or inputs != [f"{i:02}" for i in range(1, len(inputs) + 1)]:
        raise ValueError("тесты должны иметь непрерывную нумерацию с 01")
    answers = {f"{name}.a" for name in inputs}
    missing = answers - files.keys()
    extra = files.keys() - answers - set(inputs)
    if missing or extra:
        raise ValueError(f"нет пар для файлов: {', '.join(sorted(missing | extra))}")
    return files


def write_zip(path, files):
    with ZipFile(path, "w", compression=ZIP_DEFLATED) as archive:
        for name, source in sorted(files.items()):
            if isinstance(source, Path):
                archive.write(source, arcname=name)
            else:
                archive.writestr(name, source)
    with ZipFile(path) as archive:
        if archive.namelist() != sorted(files) or archive.testzip() is not None:
            raise ValueError(f"проверка архива не пройдена: {path.name}")


def build(letters, output):
    summaries = []
    output.parent.mkdir(parents=True, exist_ok=True)
    with TemporaryDirectory(dir=output.parent) as temporary:
        staging = Path(temporary)
        for letter in letters:
            module = ROOT / f"problem{letter}"
            try:
                sources = list(module.glob("*.htm"))
                if len(sources) != 1:
                    raise ValueError("ожидается один файл условия .htm")
                files = test_files(module)
                solution = module / "src/main/java/solver.java"
                if not solution.is_file():
                    raise ValueError(f"нет эталонного решения {solution.relative_to(ROOT)}")
                statement = prepare_statement(letter, sources[0], files)
                entries = problem_entries(SHORT_NAMES[letter], statement, files, solution)
                write_zip(staging / f"{letter}.yandex.zip", entries)
            except (ValueError, OSError) as error:
                raise ValueError(f"{module.name}: {error}") from error
            summaries.append(
                f"{letter}. {statement.name} — тестов: {len(files) // 2}, "
                f"примеров: {statement.sample_count}"
            )
        output.mkdir(exist_ok=True)
        for path in staging.iterdir():
            path.replace(output / path.name)
    print("\n".join(summaries))
    print(f"Файлы готовы: {output}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--problems", nargs="+", choices=tuple(LETTERS), default=(ROOT / "contest-plan/main.txt").read_text(encoding="ascii").split(),
                        metavar="LETTER", help=f"буквы задач через пробел ({LETTERS[0]}–{LETTERS[-1]})")
    parser.add_argument("--output", type=Path, default=ROOT / "target/yandex-contest",
                        help="родительский каталог для результатов сборки")
    args = parser.parse_args()
    letters = sorted(set(args.problems))
    selection = f"{LETTERS[0]}-{LETTERS[-1]}" if "".join(letters) == LETTERS else "".join(letters)
    try:
        build(letters, args.output.resolve() / selection / "problems")
    except (OSError, ValueError) as error:
        parser.exit(1, f"Ошибка сборки: {error}\n")


if __name__ == "__main__":
    main()
