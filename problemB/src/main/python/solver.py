current = best = 0
for day in input():
    if day == '1':
        current += 1
        best = max(best, current)
    else:
        current = 0
print(best)
