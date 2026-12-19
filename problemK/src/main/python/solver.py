n, limit = map(int, input().split())
# dp[i][t] — максимум за не более чем t секунд, если начать с ролика i.
videos = [tuple(map(int, input().split())) for _ in range(n)]
dp = [[0] * (limit + 1) for _ in range(n + 1)]
for i in range(n - 1, -1, -1):
    duration, fun = videos[i]
    for t in range(1, limit + 1):
        dp[i][t] = dp[i + 1][t - 1]
        if t >= duration:
            dp[i][t] = max(dp[i][t], fun + dp[i + 1][t - duration])
print(dp[0][limit])
