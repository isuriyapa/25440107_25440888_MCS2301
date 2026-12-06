package minilang;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Lexer for MiniLang. Comments start with '#' and run to the end of the line.
 * Keywords for this variant: xor and max are KEYWORD tokens.
 */
public final class Lexer {
    static final Set<String> KEYWORDS = Set.of("let", "in", "fun", "if", "then", "else",
            "true", "false", "and", "or", "not", "xor", "max");

    /** Longest operators first. */
    static final String[] OPERATORS = {
        "<=", "==", "!=", "+", "-", "*", "/", "^", "%", "<", "=", "(", ")", ","
    };

    private Lexer() {}

    private static boolean isDigit(char c) { return c >= '0' && c <= '9'; }
    private static boolean isLetter(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z'); }

    public static List<Token> tokenize(String src) {
        List<Token> tokens = new ArrayList<>();
        int i = 0, line = 1, col = 1, n = src.length();
        while (i < n) {
            char ch = src.charAt(i);
            if (ch == '\n') { i++; line++; col = 1; continue; }
            if (ch == ' ' || ch == '\t' || ch == '\r') { i++; col++; continue; }
            if (ch == '#') { while (i < n && src.charAt(i) != '\n') i++; continue; }

            int startCol = col;

            if (isDigit(ch)) {
                int j = i;
                while (j < n && isDigit(src.charAt(j))) j++;
                tokens.add(new Token("INT", src.substring(i, j), line, startCol));
                col += j - i; i = j; continue;
            }

            if (isLetter(ch)) {
                int j = i;
                while (j < n && (isLetter(src.charAt(j)) || isDigit(src.charAt(j)) || src.charAt(j) == '_')) j++;
                String word = src.substring(i, j);
                String kind = KEYWORDS.contains(word) ? "KEYWORD" : "IDENT";
                tokens.add(new Token(kind, word, line, startCol));
                col += j - i; i = j; continue;
            }

            boolean matched = false;
            for (String op : OPERATORS) {
                if (src.startsWith(op, i)) {
                    tokens.add(new Token("OP", op, line, startCol));
                    i += op.length(); col += op.length(); matched = true; break;
                }
            }
            if (!matched) throw MiniLangException.parse(line, col, "a valid token, found '" + ch + "'");
        }
        tokens.add(new Token("EOF", "", line, col));
        return tokens;
    }
}