"""Проверка решений основного комплекта на тестах из модулей."""
from pathlib import Path
import subprocess
import sys
from time import perf_counter


ROOT = Path(__file__).resolve().parent.parent


def check(letter):
    module = ROOT / f"problem{letter}" / "src"
    solver = module / "main/python/solver.py"
    tests = sorted((module / "test/resources").glob("[0-9][0-9]"))
    if not tests:
        raise ValueError(f"{letter} — нет тестов")
    slowest = 0
    for test in tests:
        start = perf_counter()
        result = subprocess.run([sys.executable, "-B", solver], input=test.read_bytes(),
                                stdout=subprocess.PIPE, check=True, timeout=10)
        slowest = max(slowest, perf_counter() - start)
        answer = test.with_suffix(".a").read_bytes()
        if result.stdout.splitlines() != answer.splitlines():
            raise ValueError(f"{letter}/{test.name} — получено {result.stdout!r}, ожидалось {answer!r}")
    print(f"{letter} — {len(tests)} тестов, максимум с запуском Python {slowest:.3f} с")


if __name__ == "__main__":
    for problem in (ROOT / "contest-plan/main.txt").read_text(encoding="ascii").split():
        check(problem)
