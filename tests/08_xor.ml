# Construct B: xor between or and and
# true or (false xor (true and false)) = true or (false xor false) = true or false = true
# expect ast: (or true (xor false (and true false)))
# expect check: OK
# expect static: true
# expect dynamic: true
true or false xor true and false