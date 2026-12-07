package minilang;

import java.util.List;

/**
 * Recursive-descent parser. One parse method per nonterminal of grammar.ebnf.
 * '^' is left-associative (d1 = 7 is odd), so parsePow uses a while loop.
 */
public final class Parser {
    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) { this.tokens = tokens; }

    public static Ast parse(String source) {
        return new Parser(Lexer.tokenize(source)).parseProgram();
    }

    // ---- helpers ----

    Token peek() { return tokens.get(pos); }

    Token advance() {
        Token t = tokens.get(pos);
        if (!t.kind().equals("EOF")) pos++;
        return t;
    }

    boolean check(String kind, String value) { return peek().is(kind, value); }

    boolean match(String kind, String value) {
        if (check(kind, value)) { advance(); return true; }
        return false;
    }

    Token expect(String kind, String value) {
        if (check(kind, value)) return advance();
        Token t = peek();
        throw MiniLangException.parse(t.line(), t.col(),
                value != null ? value : kind.toLowerCase());
    }

    // ---- grammar ----

    Ast parseProgram() {
        Ast node = parseExpr();
        expect("EOF", null);
        return node;
    }

    Ast parseExpr() { return parseOr(); }

    Ast parseOr() {
        Ast left = parseXor();
        while (check("KEYWORD", "or")) {
            advance();
            left = new Ast.BinOp("or", left, parseXor());
        }
        return left;
    }

    Ast parseXor() {
        Ast left = parseAnd();
        while (check("KEYWORD", "xor")) {
            advance();
            left = new Ast.BinOp("xor", left, parseAnd());
        }
        return left;
    }

    Ast parseAnd() {
        Ast left = parseNot();
        while (check("KEYWORD", "and")) {
            advance();
            left = new Ast.BinOp("and", left, parseNot());
        }
        return left;
    }

    Ast parseNot() {
        if (check("KEYWORD", "not")) {
            advance();
            return new Ast.Not(parseNot());
        }
        return parseCmp();
    }

    Ast parseCmp() {
        Ast left = parseAdd();
        if (check("OP", "<") || check("OP", "==")) {
            String op = advance().value();
            Ast right = parseAdd();
            return new Ast.BinOp(op, left, right);   // non-associative
        }
        return left;
    }

    Ast parseAdd() {
        Ast left = parseMul();
        while (check("OP", "+") || check("OP", "-")) {
            String op = advance().value();
            left = new Ast.BinOp(op, left, parseMul());
        }
        return left;
    }

    Ast parseMul() {
        Ast left = parsePow();
        while (check("OP", "*") || check("OP", "/")) {
            String op = advance().value();
            left = new Ast.BinOp(op, left, parsePow());
        }
        return left;
    }

    /** '^' is LEFT-associative because d1 = 7 (odd). */
    Ast parsePow() {
        Ast left = parseAtom();
        while (check("OP", "^")) {
            advance();
            left = new Ast.BinOp("^", left, parseAtom());
        }
        return left;
    }

    Ast parseAtom() {
        if (check("INT", null)) {
            return new Ast.Num(Integer.parseInt(advance().value()));
        }
        if (check("KEYWORD", "true"))  { advance(); return new Ast.Bool(true); }
        if (check("KEYWORD", "false")) { advance(); return new Ast.Bool(false); }

        // max(e1, e2) — Construct A
        if (check("KEYWORD", "max")) {
            advance();
            expect("OP", "(");
            Ast a = parseExpr();
            expect("OP", ",");
            Ast b = parseExpr();
            expect("OP", ")");
            return new Ast.Max(a, b);
        }

        // let ...
        if (check("KEYWORD", "let")) {
            advance();
            if (check("KEYWORD", "fun")) {
                advance();
                String fname = expect("IDENT", null).value();
                expect("OP", "(");
                String param = expect("IDENT", null).value();
                expect("OP", ")");
                expect("OP", "=");
                Ast body = parseExpr();
                expect("KEYWORD", "in");
                Ast rest = parseExpr();
                return new Ast.FunDef(fname, param, body, rest);
            } else {
                String name = expect("IDENT", null).value();
                expect("OP", "=");
                Ast value = parseExpr();
                expect("KEYWORD", "in");
                Ast body = parseExpr();
                return new Ast.Let(name, value, body);
            }
        }

        // if
        if (check("KEYWORD", "if")) {
            advance();
            Ast cond   = parseExpr();
            expect("KEYWORD", "then");
            Ast thenB  = parseExpr();
            expect("KEYWORD", "else");
            Ast elseB  = parseExpr();
            return new Ast.If(cond, thenB, elseB);
        }

        // IDENT or IDENT(expr)
        if (check("IDENT", null)) {
            String name = advance().value();
            if (check("OP", "(")) {
                advance();
                Ast arg = parseExpr();
                expect("OP", ")");
                return new Ast.Call(name, arg);
            }
            return new Ast.Var(name);
        }

        // ( expr )
        if (check("OP", "(")) {
            advance();
            Ast e = parseExpr();
            expect("OP", ")");
            return e;
        }

        Token t = peek();
        throw MiniLangException.parse(t.line(), t.col(), "an expression");
    }
}