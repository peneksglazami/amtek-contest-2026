n, k = map(int, input().split())
lengths = list(map(int, input().split()))
low = 0
high = max(lengths) + 1
while high - low > 1:
    mid = (low + high) // 2
    pieces = sum(length // mid for length in lengths)
    if pieces >= k:
        low = mid
    else:
        high = mid
print(low)
