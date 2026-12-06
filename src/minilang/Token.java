package minilang;

/** A token with its 1-based line and column. kind is INT, IDENT, KEYWORD, OP or EOF. */
public record Token(String kind, String value, int line, int col) {
    public boolean is(String k, String v) {
        return kind.equals(k) && (v == null || value.equals(v));
    }

    @Override
    public String toString() {
        return "Token(" + kind + ", '" + value + "', " + line + ":" + col + ")";
    }
}
