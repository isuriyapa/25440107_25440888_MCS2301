package minilang;

import java.util.HashMap;
import java.util.Map;

/**
 * Interpreter (Task 4). scope is "static" or "dynamic".
 * Throw MiniLangException.runtime(message) for run-time errors.
 * Integer division rounds toward zero (Java / already does).
 * Negative exponent in ^ is a run-time error. Values stay within the int range.
 */
public final class Interpreter {
    private Interpreter() {}

    /** Closure for static scoping: remembers the defining environment. */
    record Closure(String param, Ast body, Map<String, Object> defEnv) {}

    public static Object evaluate(Ast node, Map<String, Object> env, String scope) {
        if (node instanceof Ast.Num n) return n.value();
        if (node instanceof Ast.Bool b) return b.value();

        if (node instanceof Ast.Var v) {
            if (!env.containsKey(v.name()))
                throw MiniLangException.runtime("undeclared variable '" + v.name() + "'");
            return env.get(v.name());
        }

        if (node instanceof Ast.BinOp b) {
            Object l = evaluate(b.left(), env, scope);
            Object r = evaluate(b.right(), env, scope);
            return applyBinOp(b.op(), l, r);
        }

        if (node instanceof Ast.Not n) {
            Object v = evaluate(n.expr(), env, scope);
            return !((Boolean) v);
        }

        if (node instanceof Ast.Let l) {
            Object v = evaluate(l.value(), env, scope);
            Map<String, Object> env2 = new HashMap<>(env);
            env2.put(l.name(), v);
            return evaluate(l.body(), env2, scope);
        }

        if (node instanceof Ast.If i) {
            Object c = evaluate(i.cond(), env, scope);
            return (Boolean) c
                    ? evaluate(i.thenBranch(), env, scope)
                    : evaluate(i.elseBranch(), env, scope);
        }

        if (node instanceof Ast.FunDef f) {
            Closure clo = new Closure(f.param(), f.body(), new HashMap<>(env));
            Map<String, Object> env2 = new HashMap<>(env);
            env2.put(f.name(), clo);
            return evaluate(f.rest(), env2, scope);
        }

        if (node instanceof Ast.Call c) {
            if (!env.containsKey(c.name()))
                throw MiniLangException.runtime("undeclared function '" + c.name() + "'");
            Object callee = env.get(c.name());
            if (!(callee instanceof Closure clo))
                throw MiniLangException.runtime("'" + c.name() + "' is not a function");
            Object arg = evaluate(c.arg(), env, scope);

            Map<String, Object> callEnv;
            if ("static".equals(scope)) {
                callEnv = new HashMap<>(clo.defEnv());   // closure env
            } else {
                callEnv = new HashMap<>(env);            // caller env
            }
            callEnv.put(clo.param(), arg);
            callEnv.put(c.name(), clo);                  // name visible inside body
            return evaluate(clo.body(), callEnv, scope);
        }

        if (node instanceof Ast.Max m) {
            Object l = evaluate(m.left(), env, scope);
            Object r = evaluate(m.right(), env, scope);
            return Math.max((Integer) l, (Integer) r);
        }

        if (node instanceof Ast.Neg n) {
            Object v = evaluate(n.expr(), env, scope);
            return -((Integer) v);
        }

        throw MiniLangException.runtime("unknown AST node");
    }

    private static Object applyBinOp(String op, Object l, Object r) {
        switch (op) {
            case "+": return (Integer) l + (Integer) r;
            case "-": return (Integer) l - (Integer) r;
            case "*": return (Integer) l * (Integer) r;
            case "/": {
                int rv = (Integer) r;
                if (rv == 0) throw MiniLangException.runtime("division by zero");
                return (Integer) l / rv;   // Java rounds toward zero
            }
            case "^": {
                int base = (Integer) l, exp = (Integer) r;
                if (exp < 0) throw MiniLangException.runtime("negative exponent");
                int result = 1;
                for (int i = 0; i < exp; i++) result *= base;
                return result;
            }
            case "<":  return (Integer) l < (Integer) r;
            case "==": return l.equals(r);
            case "and": return (Boolean) l && (Boolean) r;
            case "or":  return (Boolean) l || (Boolean) r;
            case "xor": return (Boolean) l ^  (Boolean) r;
            default: throw MiniLangException.runtime("unknown operator '" + op + "'");
        }
    }

    /** Print values as required: 7, true or false. */
    public static String formatValue(Object v) { return String.valueOf(v); }
}