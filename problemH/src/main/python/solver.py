s = input()
n = len(s)
kinds = len(set(s))
s += s
best = n + 1
for start in range(n):
    seen = set()
    for end in range(start, start + n):
        seen.add(s[end])
        if len(seen) == kinds:
            length = end - start + 1
            if length < best:
                best = length
                first = start + 1
            break
print(best, first)
