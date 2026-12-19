def left(a, b, p):
    return (b[0] - a[0]) * (p[1] - a[1]) > (b[1] - a[1]) * (p[0] - a[0])


def crosses(a, b, c, d):
    return left(a, b, c) != left(a, b, d) and left(c, d, a) != left(c, d, b)


n, m = map(int, input().split())
robots = [tuple(map(int, input().split())) for _ in range(n)]
walls = []
for _ in range(m):
    x, y, u, v = map(int, input().split())
    walls.append(((x, y), (u, v)))

graph = [[] for _ in range(n)]
pairs = 0
for i in range(n):
    for j in range(i):
        if not any(crosses(robots[i], robots[j], c, d) for c, d in walls):
            pairs += 1
            graph[i].append(j)
            graph[j].append(i)

distance = [-1] * n
distance[0] = 0
queue = [0]
for v in queue:
    for u in graph[v]:
        if distance[u] == -1:
            distance[u] = distance[v] + 1
            queue.append(u)
print(pairs, distance[-1])
