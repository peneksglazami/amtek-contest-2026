n, m = map(int, input().split())
given = [0] * n
received = [0] * n
ok = True
for _ in range(m):
    u, v = map(int, input().split())
    if u == v:
        ok = False
    given[u - 1] += 1
    received[v - 1] += 1
for i in range(n):
    if given[i] != 1 or received[i] != 1:
        ok = False
print("YES" if ok else "NO")
