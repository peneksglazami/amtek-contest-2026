n, r = map(int, input().split())
trees = [tuple(map(int, input().split())) for _ in range(n)]

best = 0
answer = 0
for i in range(n):
    x, y = trees[i]
    count = 0
    for a, b in trees:
        dx = x - a
        dy = y - b
        if dx * dx + dy * dy <= r * r:
            count += 1
    if count > best:
        best = count
        answer = i + 1

print(answer, best)
