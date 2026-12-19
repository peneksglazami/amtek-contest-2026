digits = input()


def count(start, total):
    if start == len(digits):
        return int(total == 2027)
    ways = 0
    for end in range(start + 1, len(digits) + 1):
        number = int(digits[start:end])
        ways += count(end, total + number)
        if start > 0:
            ways += count(end, total - number)
    return ways


print(count(0, 0))
