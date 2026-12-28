# 25440107_25440888_MCS2301

# MiniLang — MCS2301 Group Assignment

**Members**
- Member 1: Y.A.I.D Yapa, Index 25440107
- Member 2: A.P.J.K.V.Gunawardana, Index 25440888

**Variant**
- d1 = 7 (odd) → `^` is left-associative
- d2 = 8 → Construct A = `max(e1, e2)`, Construct B = `e1 xor e2`

**Video:** https://www.youtube.com/watch?v=JOFXqdMjqdM

## Build (Java 17)
```bash
bash build.sh          # Linux / macOS
build.bat              # Windows

## Commands to run each test
java -jar minilang.jar ast tests\01_arithmetic.ml
java -jar minilang.jar check tests\02_let_if.ml
java -jar minilang.jar run tests\03_scoping.ml --scope=static
java -jar minilang.jar run tests\03_scoping.ml --scope=dynamic
java -jar minilang.jar check tests\04_type_error.ml
java -jar minilang.jar ast   tests\05_parse_error.ml
java -jar minilang.jar run tests\06_left_assoc_pow.ml --scope=static
java -jar minilang.jar run tests\07_max.ml --scope=static
java -jar minilang.jar run tests\08_xor.ml --scope=static
java -jar minilang.jar run   tests\09_runtime_error.ml --scope=static
java -jar minilang.jar run   tests\10_type_error2.ml --scope=static
java -jar minilang.jar ast tests\11_parse_error2.ml
java -jar minilang.jar run tests\12_scoping_own.ml

## Command to run all tests at once
python run_tests.py