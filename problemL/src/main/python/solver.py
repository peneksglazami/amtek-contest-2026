n = int(input())
boxes = [sorted(map(int, input().split())) for _ in range(n)]
boxes.sort()
dp = [1] * n
for i in range(n):
    a, b, c = boxes[i]
    for j in range(i):
        x, y, z = boxes[j]
        if x < a and y < b and z < c:
            dp[i] = max(dp[i], dp[j] + 1)
print(max(dp))
