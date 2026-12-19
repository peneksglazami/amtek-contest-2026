"""Read the main round's numbered test files, answers and jury notes."""
from html import escape
import re
from string import Template


def read_notes(source):
    notes = {}
    for line in source.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        key, _, text = line.partition(" ")
        if not re.fullmatch(r"[A-Z](?:[0-9]{2})?", key) or key in notes or not text:
            raise ValueError(f"некорректная или повторная запись в {source.name}: {key}")
        notes[key] = text
    return notes


def load_pairs(directory):
    files = {path.name: path for path in directory.iterdir() if re.fullmatch(r"[0-9]{2}(?:\.a)?", path.name)}
    numbers = [f"{i:02}" for i in range(1, len(files) // 2 + 1)]
    if not numbers or set(files) != {n + suffix for n in numbers for suffix in ("", ".a")}:
        raise ValueError(f"{directory}: ожидаются пары тестов и ответов с номерами от 01")
    return [(files[n].read_text(encoding="ascii").rstrip("\n"),
             files[n + ".a"].read_text(encoding="ascii").rstrip("\n")) for n in numbers]


def input_summary(letter, data):
    if len(data) <= 80 and data.count("\n") <= 8:
        return None

    lines = data.splitlines()
    if letter == "B":
        return f"{len(data)} дней, единиц — {data.count('1')}"
    if letter == "F":
        return f"Длина {len(lines[0])}, K = {lines[1]}"
    if letter == "H":
        return f"n = {len(data)}, видов — {len(set(data))}"
    if letter == "L":
        return f"n = {lines[0]}, по 3 размера"
    params = {"C": ("n", "m"), "E": ("N", "R"), "I": ("N", "K"), "K": ("N", "T")}
    if letter not in params:
        raise ValueError(f"нужно описание длинного входа задачи {letter}")
    return ", ".join(f"{key} = {val}" for key, val in zip(params[letter], lines[0].split(), strict=True))


def literal(value):
    lines = [escape(line).replace(" ", "&nbsp;") if len(line) <= 16 else escape(line)
             for line in value.splitlines()]
    return "<code>" + ' <span class="newline">↵</span> '.join(lines) + "</code>"


def render_table(letter, name, pairs, examples, notes):
    if pairs[:len(examples)] != examples:
        raise ValueError(f"примеры задачи {letter} расходятся с первыми тестами")
    rows = []
    for i, (data, answer) in enumerate(pairs, 1):
        summary = input_summary(letter, data)
        value = f'<em>{escape(summary)}</em>' if summary else literal(data)
        sample = f"<strong>Пример {i}.</strong> " if i <= len(examples) else ""
        note = escape(notes[f"{letter}{i:02}"])
        rows.append(f'<tr><th scope="row">{i:02}</th><td>{value}</td><td>{literal(answer)}</td>'
                    f'<td>{sample}{note}</td></tr>')
    return f"""<article id="problem-{letter}" style="page: p{letter}">
    <header><span>{letter}</span><h1>{escape(name)}</h1><b>Тестов · {len(pairs)}</b></header>
    <p class="intro">{escape(notes[letter])}</p>
    <table>
        <colgroup><col class="number"><col class="input"><col class="output"><col></colgroup>
        <thead><tr><th>№ теста</th><th>Входные данные</th><th>Выходные данные</th><th>Комментарий</th></tr></thead>
        <tbody>{''.join(rows)}</tbody>
    </table>
    </article>"""


def load_tables(directory, sources):
    notes = read_notes(directory / "test-notes.txt")
    problems = {}
    total = 0
    for letter, (module, name, examples) in sources.items():
        pairs = load_pairs(module / "src/test/resources")
        keys = {letter} | {f"{letter}{i:02}" for i in range(1, len(pairs) + 1)}
        mismatch = keys ^ {key for key in notes if key.startswith(letter)}
        if mismatch:
            raise ValueError(f"проверьте номера в test-notes.txt: {sorted(mismatch)}")
        problems[letter] = (name, render_table(letter, name, pairs, examples, notes))
        total += len(pairs)
    html = (directory / "tests.html").read_text(encoding="utf-8")
    return Template(html.replace("$total", str(total))), problems
