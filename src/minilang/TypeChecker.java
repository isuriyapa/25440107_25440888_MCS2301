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

        
        throw MiniLangException.type("unknown AST node");
    }

    public static String check(Ast node) {
        return typeOf(node, new HashMap<>());
    }
}
