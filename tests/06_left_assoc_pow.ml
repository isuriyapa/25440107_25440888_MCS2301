# '^' is left-associative: (2^3)^2 - 4 - 1*7 = 64 - 4 - 7 = 53
# expect ast: (- (- (^ (^ 2 3) 2) 4) (* 1 7))
# expect check: OK
# expect static: 53
# expect dynamic: 53
2 ^ 3 ^ 2 - 4 - 1 * 7