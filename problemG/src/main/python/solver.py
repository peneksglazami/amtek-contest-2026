n, m, k = map(int, input().split())
best = 3
for height in range(1, n + 1):
    for width in range(1, m + 1):
        if height * width == k:
            cuts = int(height < n) + int(width < m)
            best = min(best, cuts)
print(best if best < 3 else -1)
