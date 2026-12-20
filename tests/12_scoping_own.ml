# expect ast: (let x 1 (fun f y (+ x y) (let x 100 (call f 10))))
# expect check: OK
# expect static: 11
# expect dynamic: 110
let x = 1 in
let fun f(y) = x + y in
let x = 100 in
f(10)