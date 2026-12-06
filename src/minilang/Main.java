package minilang;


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
    }
}
