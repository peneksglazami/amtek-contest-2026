program = input()
k = int(input())
steps = [(0, 1), (1, 0), (0, -1), (-1, 0)]
x = y = direction = best = 0
for _ in range(k):
    for command in program:
        if command == "L":
            direction = (direction - 1) % 4
        elif command == "R":
            direction = (direction + 1) % 4
        else:
            dx, dy = steps[direction]
            x += dx
            y += dy
            best = max(best, abs(x) + abs(y))
print(x, y)
print(best)
