package minilang;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;


/**
 * java -jar minilang.jar run FILE --scope=static|dynamic
 * java -jar minilang.jar ast FILE
 * java -jar minilang.jar check FILE
 */
public final class Main {
    static final String USAGE =
        "usage: java -jar minilang.jar (run FILE --scope=static|dynamic | ast FILE | check FILE)";

    public static void main(String[] args) throws Exception {
        if (args.length < 2 ||
                !(args[0].equals("run") || args[0].equals("ast") || args[0].equals("check"))) {
            System.out.println(USAGE);
            System.exit(2);
        }
        String command = args[0];
        String scope = "static";
        for (int i = 2; i < args.length; i++)
            if (args[i].startsWith("--scope=")) scope = args[i].substring("--scope=".length());
        if (!scope.equals("static") && !scope.equals("dynamic")) {
            System.out.println(USAGE);
            System.exit(2);
        }

        String source = Files.readString(Path.of(args[1]));
        try {
            Ast tree = Parser.parse(source);
            switch (command) {
                case "ast" -> System.out.println(tree.sexp());
                case "check" -> { TypeChecker.check(tree); System.out.println("OK"); }
                default -> {
                    TypeChecker.check(tree);
                    Object value = Interpreter.evaluate(tree, new HashMap<>(), scope);
                    System.out.println(Interpreter.formatValue(value));
                }
            }
        } catch (MiniLangException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        }
    
    }
}
