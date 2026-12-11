package minilang;

import java.util.HashMap;
import java.util.Map;

/**
 * Type checker (Task 3). env is the inherited attribute;
 * the returned type is the synthesised attribute.
 * Task 3 is about how your type checker works and how it follows the attribute
grammar
 */
public final class TypeChecker {
    public static final String INT = "int", BOOL = "bool", FUN = "int -> int";

    private TypeChecker() {}

    public static String typeOf(Ast node, Map<String, String> env) {
        /* one case per node type (a switch over the sealed Ast types works well) */

        /* Checking Number and Boolean nodes */
        if (node instanceof Ast.Num) return INT;
        if (node instanceof Ast.Bool) return BOOL;

        /* checks whether a variable has been declared */
        if (node instanceof Ast.Var v) {
            if (!env.containsKey(v.name()))
                throw MiniLangException.type("undeclared variable '" + v.name() + "'");
            return env.get(v.name());
        }

        /* Checking Binary Operations */
        if (node instanceof Ast.BinOp b) {
            String lt = typeOf(b.left(), env);
            String rt = typeOf(b.right(), env);
            switch (b.op()) {
                case "+", "-", "*", "/", "^" -> {
                    if (!lt.equals(INT) || !rt.equals(INT))
                        throw MiniLangException.type("operator '" + b.op()
                                + "' requires int operands, got " + lt + " and " + rt);
                    return INT;
                }
                case "<", "==" -> {
                    if (!lt.equals(INT) || !rt.equals(INT))
                        throw MiniLangException.type("operator '" + b.op()
                                + "' requires int operands, got " + lt + " and " + rt);
                    return BOOL;
                }
                case "and", "or", "xor" -> {
                    if (!lt.equals(BOOL) || !rt.equals(BOOL))
                        throw MiniLangException.type("operator '" + b.op()
                                + "' requires bool operands, got " + lt + " and " + rt);
                    return BOOL;
                }
                default -> throw MiniLangException.type("unknown operator '" + b.op() + "'");
            }
        }

        /* Checking Checking NOT operator – Ast.Not */
        if (node instanceof Ast.Not n) {
            String t = typeOf(n.expr(), env);
            if (!t.equals(BOOL))
                throw MiniLangException.type("'not' requires bool, got " + t);
            return BOOL;
        }

        /* Checking LET expressions – Ast.Let */
        if (node instanceof Ast.Let l) {
            String vt = typeOf(l.value(), env);
            Map<String, String> env2 = new HashMap<>(env);
            env2.put(l.name(), vt);
            return typeOf(l.body(), env2);
        }

        /* Checking IF expressions – Ast.If */
        if (node instanceof Ast.If i) {
            String ct = typeOf(i.cond(), env);
            if (!ct.equals(BOOL))
                throw MiniLangException.type("if condition must be bool, got " + ct);
            String tt = typeOf(i.thenBranch(), env);
            String et = typeOf(i.elseBranch(), env);
            if (!tt.equals(et))
                throw MiniLangException.type("if branches have different types: " + tt + " and " + et);
            return tt;
        }

        /* Checking Function Definitions – Ast.FunDef */
        if (node instanceof Ast.FunDef f) {
            // body sees param : int and f : int->int
            Map<String, String> bodyEnv = new HashMap<>(env);
            bodyEnv.put(f.param(), INT);
            bodyEnv.put(f.name(), FUN);
            String bt = typeOf(f.body(), bodyEnv);
            if (!bt.equals(INT))
                throw MiniLangException.type("function '" + f.name() + "' body must be int, got " + bt);
            // rest sees f : int->int
            Map<String, String> restEnv = new HashMap<>(env);
            restEnv.put(f.name(), FUN);
            return typeOf(f.rest(), restEnv);
        }

        /* Checking Function Calls – Ast.Call */
        if (node instanceof Ast.Call c) {
            if (!env.containsKey(c.name()))
                throw MiniLangException.type("undeclared function '" + c.name() + "'");
            if (!env.get(c.name()).equals(FUN))
                throw MiniLangException.type("'" + c.name() + "' is not a function");
            String at = typeOf(c.arg(), env);
            if (!at.equals(INT))
                throw MiniLangException.type("argument to '" + c.name() + "' must be int, got " + at);
            return INT;
        }

        /* Checking MAX expressions – Ast.Max */
        if (node instanceof Ast.Max m) {
            String lt = typeOf(m.left(), env);
            String rt = typeOf(m.right(), env);
            if (!lt.equals(INT) || !rt.equals(INT))
                throw MiniLangException.type("max requires int arguments, got " + lt + " and " + rt);
            return INT;
        }

        /* checks negative numbers or unary minus expressions - Ast.Neg */
        if (node instanceof Ast.Neg n) {
            String t = typeOf(n.expr(), env);
            if (!t.equals(INT))
                throw MiniLangException.type("unary minus requires int, got " + t);
            return INT;
        }

        
        throw MiniLangException.type("unknown AST node");
    }

    public static String check(Ast node) {
        return typeOf(node, new HashMap<>());
    }
}
