n = int(input())
count = 0
best = n
for b in range(n // 7 + 1):
    rest = n - 7 * b
    if rest % 6 == 0:
        a = rest // 6
        count += 1
        best = min(best, a + b)
print(count, best if count else -1)
