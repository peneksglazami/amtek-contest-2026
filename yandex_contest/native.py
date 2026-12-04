"""Build the metadata and statement files for a YANDEX task archive."""

from html import escape, unescape
import json
import re


LOCALE = "ru"
STATEMENT_DIR = f"statements/.html/{LOCALE}"
STATEMENT_PATH = f"{STATEMENT_DIR}/full_page.html"
SOLUTION_PATH = "solutions/solver.java"
MIB = 1024 * 1024
SECTIONS = {
    "legend": "legend",
    "input": "inputFormat",
    "output": "outputFormat",
    "notes": "notes",
}


def limits(time, idle, memory, output):
    return dict(timeLimitMillis=time, idlenessLimitMillis=idle, memoryLimit=memory, outputLimit=output)


def read_header(header):
    def field(label):
        match = re.search(rf"{label}:\s*<b>(.*?)</b>", header, flags=re.I | re.S)
        if not match:
            raise ValueError(f"нет поля «{label}»")
        return " ".join(unescape(match[1]).split())

    input_file = field("Входной файл")
    if not re.fullmatch(r"[A-Za-z0-9_.-]+", input_file):
        raise ValueError(f"неподдерживаемое имя входного файла: {input_file!r}")
    output = field("Выходной файл")
    if not output.startswith("стандартный поток вывода"):
        raise ValueError(f"неподдерживаемый режим вывода: {output!r}")
    time = re.fullmatch(r"([1-9]\d*) секунд(?:а|ы)?(?: на тест)?", field("Ограничение по времени"))
    memory = re.fullmatch(r"([1-9]\d*) МБ", field("Ограничение по памяти"), flags=re.I)
    if not time or not memory:
        raise ValueError("ожидаются лимиты в секундах и мегабайтах")
    return input_file, int(time[1]), int(memory[1])


def sample_tables(tests, count, input_file):
    output_label = "Стандартный поток вывода"
    markdown = ["## Примеры", "", f"| {input_file} | {output_label} |", "| --- | --- |"]
    rendered = [
        '<h2 id="примеры">Примеры</h2>',
        f"<table><thead><tr><th>{escape(input_file)}</th><th>{output_label}</th></tr></thead><tbody>",
    ]
    for index in range(1, count + 1):
        number = f"{index:02}"
        values = [tests[name].read_text(encoding="ascii").strip("\n") for name in (number, number + ".a")]
        cells = [re.sub(r"[|\\*_$\[\]\x60]", lambda m: f"&#{ord(m[0])};", escape(value)).replace("\n", "<br>")
                 for value in values]
        markdown.append(f"| {cells[0]} | {cells[1]} |")
        rendered.append("<tr>" + "".join(f"<td><pre>{escape(value)}</pre></td>" for value in values) + "</tr>")
    rendered.append("</tbody></table>")
    return "\n".join(markdown), "\n".join(rendered)


def statement_fragments(statement, tests, input_file):
    markdown_examples, html_examples = sample_tables(tests, statement.sample_count, input_file)
    raw = {key: statement.markdown[name] for name, key in SECTIONS.items()}
    raw.update(interaction=None, scoring=None, showLimits=None)
    raw["outputFormat"] += "\n\n" + markdown_examples

    parts = {}
    for name, key in SECTIONS.items():
        fragment = statement.sections[name].strip()
        fragment = re.sub(r'<p\b[^>]*>', "<p>", fragment, flags=re.I)
        for asset in statement.assets:
            fragment = fragment.replace(f'src="{asset}"', f'src="statements/{asset}"')
        parts[key] = fragment or None
    parts.update(interaction=None, scoring=None)
    parts["outputFormat"] = (parts["outputFormat"] or "") + "\n" + html_examples
    return raw, parts


def render_statement(title, input_file, time, memory, parts, *, markdown):
    rows = []
    for kind, label, value in (
        ("time-limit", "Ограничение времени", f"{time} с"),
        ("memory-limit", "Ограничение памяти", f"{memory} Мб"),
        ("input-file", "Ввод", input_file),
        ("output-file", "Вывод", "стандартный вывод"),
    ):
        rows.append(f'<tr class="{kind}"><td class="property-title">{label}</td><td>{escape(value)}</td></tr>')
    chunks = [
        f'<div class="header"><h1 class="title">{escape(title)}</h1>'
        '<table class="limits"><tbody>' + "\n".join(rows) + "</tbody></table></div>",
    ]
    for key, css_class, heading in (
        ("legend", "legend", ""),
        ("inputFormat", "input-specification", "Формат ввода"),
        ("outputFormat", "output-specification", "Формат вывода"),
        ("notes", "notes", "Примечания"),
    ):
        if parts[key]:
            if heading:
                chunks.append(f"<h2>{heading}</h2>")
            fragment = parts[key].replace('src="statements/', 'src="../../')
            if markdown:
                fragment = f'<div class="Markdown">{fragment}</div>'
            chunks.append(f'<div class="{css_class}">{fragment}</div>')
    outer_class = "problem-statement" + (" problem-statement_type_markdown" if markdown else "")
    document = f'<div class="{outer_class}">\n' + "\n".join(chunks) + "\n</div>\n"
    if not markdown:
        document = '<!doctype html>\n<meta charset="UTF-8">\n' + document
    return document.encode("utf-8")


def problem_metadata(short_name, title, input_file, time, memory, raw, tests):
    matches = [
        dict(inputPath=f"tests/{name}", answerPath=f"tests/{name}.a", inputExists=True, answerExists=True)
        for name in sorted(tests) if not name.endswith(".a")
    ]
    metadata = {
        "problemTypeMeta": "WITH_CHECKER",
        "testFileType": "TEXT",
        "shortName": short_name,
        "defaultLocale": LOCALE,
        "names": {LOCALE: title},
        "statements": [
            dict(locale=LOCALE, type="MARKDOWN", path=STATEMENT_PATH,
                 texStatement=None, markdownStatement=None, rawStatement=raw)
        ],
        "fileSet": dict(inputFile=input_file, outputFile="", redirectStdin=False, redirectStdout=True),
        "solutionLimits": limits(time * 1000, 100000, memory * MIB, 64 * MIB),
        "compilerGroupLimits": [],
        "testSets": [
            dict(name="All tests", inputFilePattern="tests/{01-}", answerFilePattern="*.a", matchedTests=matches)
        ],
        "generators": [],
        "generatorCompilerId": None,
        "generateTestCommands": [],
        "solutions": [dict(compilerId="jdk21", sourcePath=SOLUTION_PATH, comment="", verdict="OK", testNumber=0)],
        "tags": [],
        "includeForCompileFiles": [],
        "includeForRunFiles": [],
        "postProcessFiles": [],
        "validators": [],
        "compilationLimits": limits(60000, 60000, 1598029824, 100000000),
        "customCompilationLimits": [],
        "fieldTypeMeta": None,
        "validation": {},
        "parentProblemId": "",
        "rootProblemId": "",
        "problemCorrectAnswers": [],
        "problemCompilers": {"additionalCompilers": {}},
        "metaInfo": None,
        "testDataTypeSettings": None,
        "checkerSettings": dict(checkerType="STANDARD", limits=limits(10000, 10000, 256 * MIB, 256 * MIB),
                                env={}, checkerFiles=None, compilerId=None, isScoring=None,
                                checkerId="cmp_file", eps=None, absolute=None),
        "postProcessorSettings": None,
        "interactorSettingsMeta": None,
        "answerTypeMeta": None,
        "pictureSettingsMeta": None,
        "solutionTemplates": [],
        "sectionVisibility": dict(showLimits=True, showIo=True, showSamples=True),
        "gitlabSettingsMeta": None,
        "benchmarkTestSettings": None,
    }
    return dict(localizedNames={}, author=None, invocationLimits=None, testSets={},
                perCompilerInvocationLimits={}, maxSourceSizeBytes=None, authorSolutionFile2CompilerId={},
                checkerSettings=None, interactor=None, problemType=None, testFileType=None,
                generatorLaunchers=[], defaultLocale=None, fileSet=None, problemMetadata=metadata)


def json_bytes(value):
    return json.dumps(value, ensure_ascii=False, separators=(",", ":")).encode("utf-8")


def problem_entries(short_name, statement, tests, solution):
    input_file, time, memory = read_header(statement.header)
    raw, parts = statement_fragments(statement, tests, input_file)
    return {
        "meta.json": json_bytes(problem_metadata(short_name, statement.name, input_file, time, memory, raw, tests)),
        f"{STATEMENT_DIR}/parts.json": json_bytes(parts),
        STATEMENT_PATH: render_statement(statement.name, input_file, time, memory, parts, markdown=False),
        f"{STATEMENT_DIR}/texstatement.html": render_statement(statement.name, input_file, time, memory, parts,
                                                             markdown=True),
        SOLUTION_PATH: solution,
        **{f"tests/{name}": path for name, path in tests.items()},
        **{f"statements/{name}": contents for name, contents in statement.assets.items()},
    }
