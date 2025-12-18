import java.util.*;

public class MiniCompiler {

    static class Token {
        String value;
        String type;

        Token(String v, String t) {
            value = v;
            type = t;
        }
    }

    static List<Token> tokens = new ArrayList<>();
    static int index = 0;
    static Set<String> symbolTable = new HashSet<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("Enter code:");
        String code = sc.nextLine();

        lexicalAnalysis(code);
        syntaxAnalysis();
        semanticAnalysis();

        System.out.println("\n===== COMPILATION SUCCESSFUL =====");
        sc.close();
    }

    // ================= LEXICAL ANALYSIS =================
    static void lexicalAnalysis(String code) {

        String[] keywords = {"int", "float", "double", "char"};

        String[] parts = code.split(
                "(?=[=+\\-*/();<>])|(?<=[=+\\-*/();<>])|\\s+"
        );

        System.out.println("\n===== LEXICAL ANALYSIS =====");

        for (String p : parts) {
            p=p.trim();
            if (p.isEmpty()) continue;

            String type;

            if (Arrays.asList(keywords).contains(p))
                type = "KEYWORD";
            else if (p.matches("[0-9]+"))
                type = "NUMBER";
            else if (p.matches("'[a-zA-Z0-9]'"))
                type = "CHAR_LITERAL";
            else if (p.matches("[a-zA-Z_][a-zA-Z0-9_]*"))
                type = "IDENTIFIER";
            else if (p.matches("[=+\\-*/<>]"))
                type = "OPERATOR";
            else if (p.matches("[();]"))
                type = "SYMBOL";
            else
                type = "UNKNOWN";

            tokens.add(new Token(p, type));
            System.out.println(p + " -> " + type);
        }

        System.out.println("LEXICAL ANALYSIS : OK");
    }

    // ================= SYNTAX ANALYSIS =================
    static void syntaxAnalysis() {

        index = 0;

        System.out.println("\n===== SYNTAX ANALYSIS =====");

        stmt();

        if (index != tokens.size())
            error();

        System.out.println("SYNTAX ANALYSIS : OK");
    }

    static void stmt() {
        if (lookahead().type.equals("KEYWORD")) {
            declaration();
        } else if (lookahead().type.equals("IDENTIFIER")) {
            assignment();
        } else {
            error();
        }
    }

    static void declaration() {
        match("KEYWORD");
        match("IDENTIFIER");
        match("OPERATOR");
        expr();
        match("SYMBOL");
    }

    static void assignment() {
        match("IDENTIFIER");
        match("OPERATOR");
        expr();
        match("SYMBOL");
    }

    static void expr() {
        term();
        while (index < tokens.size() && lookahead().type.equals("OPERATOR")) {
            match("OPERATOR");
            term();
        }
    }

    static void term() {
        if (lookahead().type.equals("NUMBER") ||
            lookahead().type.equals("IDENTIFIER") ||
            lookahead().type.equals("CHAR_LITERAL")) {
            index++;
        } else {
            error();
        }
    }

    static void match(String expectedType) {
        if (index < tokens.size() &&
            tokens.get(index).type.equals(expectedType)) {
            index++;
        } else {
            error();
        }
    }

    static Token lookahead() {
        return tokens.get(index);
    }

    static void error() {
        System.out.println("Syntax error at " + tokens.get(index).value);
        System.exit(0);
    }

    // ================= SEMANTIC ANALYSIS =================
    static void semanticAnalysis() {

        System.out.println("\n===== SEMANTIC ANALYSIS =====");

        for (int i = 0; i < tokens.size(); i++) {

            Token t = tokens.get(i);

            if (t.type.equals("KEYWORD")) {
                String var = tokens.get(i + 1).value;
                symbolTable.add(var);
            }

            if (t.type.equals("IDENTIFIER")) {
                if (!symbolTable.contains(t.value)) {
                    System.out.println(
                        "Semantic error: Variable '" + t.value + "' not declared"
                    );
                    System.exit(0);
                }
            }
        }

        System.out.println("SEMANTIC ANALYSIS : OK");
    }
}
