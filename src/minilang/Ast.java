package minilang;

/** AST node types. Every node has sexp() (the ast command output). */
public sealed interface Ast {
    String sexp();

    record Num(int value) implements Ast {
        public String sexp() { return Integer.toString(value); }
    }

    record Bool(boolean value) implements Ast {
        public String sexp() { return value ? "true" : "false"; }
    }

    record Var(String name) implements Ast {
        public String sexp() { return name; }
    }

    /** Binary operator: + - * / ^ < == and or xor */
    record BinOp(String op, Ast left, Ast right) implements Ast {
        public String sexp() { return "(" + op + " " + left.sexp() + " " + right.sexp() + ")"; }
    }

    record Not(Ast expr) implements Ast {
        public String sexp() { return "(not " + expr.sexp() + ")"; }
    }

    record Let(String name, Ast value, Ast body) implements Ast {
        public String sexp() { return "(let " + name + " " + value.sexp() + " " + body.sexp() + ")"; }
    }

    record If(Ast cond, Ast thenBranch, Ast elseBranch) implements Ast {
        public String sexp() { return "(if " + cond.sexp() + " " + thenBranch.sexp() + " " + elseBranch.sexp() + ")"; }
    }

    /** let fun name(param) = body in rest */
    record FunDef(String name, String param, Ast body, Ast rest) implements Ast {
        public String sexp() { return "(fun " + name + " " + param + " " + body.sexp() + " " + rest.sexp() + ")"; }
    }

    record Call(String name, Ast arg) implements Ast {
        public String sexp() { return "(call " + name + " " + arg.sexp() + ")"; }
    }

    /** Built-in max(a, b) — variant 2/7 row, used here as Construct A for d1=7. */
    record Max(Ast left, Ast right) implements Ast {
        public String sexp() { return "(max " + left.sexp() + " " + right.sexp() + ")"; }
    }

    /** Unary minus — not part of this variant, but included for completeness. */
    record Neg(Ast expr) implements Ast {
        public String sexp() { return "(neg " + expr.sexp() + ")"; }
    }
}