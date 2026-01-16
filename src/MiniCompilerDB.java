import java.sql.*;
import java.util.*;

public class MiniCompilerDB {

    static class Token {
        String value, type;
        Token(String v, String t) {
            value = v;
            type = t;
        }
    }

    static List<Token> tokens = new ArrayList<>();
    static int index = 0;
    static Map<String, String> symbolTable = new HashMap<>();
    static List<String> intermediate = new ArrayList<>();

    static final String URL =
        "jdbc:mysql://localhost:3306/compilerdb?useSSL=false&allowPublicKeyRetrieval=true";
    static final String USER = "root";
    static final String PASSWORD = "Maheswari7*#"; // CHANGE

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        System.out.println("Enter code:");
        String code = sc.nextLine();

        clearDB();
        lexicalAnalysis(code);
        retrieveTokens();
        syntaxAnalysis();
        semanticAnalysis();
        intermediateCodeGen();

        System.out.println("\n===== COMPILATION SUCCESSFUL =====");
        sc.close();
    }

    // ================= DB =================
    static void clearDB() {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement s = c.createStatement()) {
            s.executeUpdate("TRUNCATE TABLE tokens");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= LEXICAL =================
    static void lexicalAnalysis(String code) {

        String[] keywords = {
            "int","float","double","char","string","boolean"
        };

        String[] parts = code.split(
            "(?=[=+\\-*/();])|(?<=[=+\\-*/();])|\\s+"
        );

        System.out.println("\n===== LEXICAL ANALYSIS =====");

        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement ps =
                c.prepareStatement("INSERT INTO tokens VALUES(NULL,?,?)")) {

            for (String p : parts) {

                p = p.trim();
                if (p.isEmpty()) continue;

                String type;

                if (Arrays.asList(keywords).contains(p))
                    type = "KEYWORD";
                else if (p.matches("[0-9]+(\\.[0-9]+)?"))
                    type = "NUMBER";
                else if (p.matches("'[^']'"))
                    type = "CHAR";
                else if (p.matches("\".*\""))
                    type = "STRING";
                else if (p.equals("true") || p.equals("false"))
                    type = "BOOLEAN";
                else if (p.matches("[a-zA-Z_][a-zA-Z0-9_]*"))
                    type = "IDENTIFIER";
                else if (p.matches("[=+\\-*/]"))
                    type = "OPERATOR";
                else if (p.matches("[();]"))
                    type = "SYMBOL";
                else
                    type = "UNKNOWN";

                System.out.println(p + " -> " + type);

                ps.setString(1, p);
                ps.setString(2, type);
                ps.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }

        System.out.println("LEXICAL ANALYSIS : OK");
    }

    static void retrieveTokens() {
        try (Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                 "SELECT token_value, token_type FROM tokens")) {

            tokens.clear();
            while (r.next())
                tokens.add(new Token(r.getString(1), r.getString(2)));

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(0);
        }
    }

    // ================= SYNTAX =================
    static void syntaxAnalysis() {

        index = 0;
        System.out.println("\n===== SYNTAX ANALYSIS =====");

        stmt();

        if (index != tokens.size())
            error("Extra tokens");

        System.out.println("SYNTAX ANALYSIS : OK");
    }

    static void stmt() {
        match("KEYWORD");
        match("IDENTIFIER");
        matchValue("=");
        expr();
        match("SYMBOL");
    }

    static void expr() {
        value();
        if (index < tokens.size() &&
            tokens.get(index).type.equals("OPERATOR")) {
            index++;
            value();
        }
    }

    static void value() {
        String t = tokens.get(index).type;
        if (t.equals("NUMBER") || t.equals("CHAR")
         || t.equals("STRING") || t.equals("BOOLEAN")
         || t.equals("IDENTIFIER"))
            index++;
        else
            error("Invalid expression");
    }

    static void match(String type) {
        if (tokens.get(index).type.equals(type))
            index++;
        else
            error("Expected " + type);
    }

    static void matchValue(String v) {
        if (tokens.get(index).value.equals(v))
            index++;
        else
            error("Expected " + v);
    }

    static void error(String msg) {
        System.out.println("Syntax Error: " + msg +
            " near " + tokens.get(index).value);
        System.exit(0);
    }

    // ================= SEMANTIC =================
    static void semanticAnalysis() {

        System.out.println("\n===== SEMANTIC ANALYSIS =====");

        for (int i = 0; i < tokens.size(); i++) {

            if (tokens.get(i).type.equals("KEYWORD")) {
                symbolTable.put(
                    tokens.get(i + 1).value,
                    tokens.get(i).value
                );
            }

            if (tokens.get(i).type.equals("IDENTIFIER")) {
                if (!symbolTable.containsKey(tokens.get(i).value)) {
                    System.out.println(
                        "Semantic Error: Undeclared variable " +
                        tokens.get(i).value);
                    System.exit(0);
                }
            }
        }

        System.out.println("SEMANTIC ANALYSIS : OK");
    }

    // ================= INTERMEDIATE =================
    static void intermediateCodeGen() {

        System.out.println("\n===== INTERMEDIATE CODE =====");

        String lhs = tokens.get(1).value;

        if (tokens.size() > 6) {
            String t1 = "t1 = " +
                tokens.get(3).value + " " +
                tokens.get(4).value + " " +
                tokens.get(5).value;
            String t2 = lhs + " = t1";

            System.out.println(t1);
            System.out.println(t2);
        } else {
            System.out.println(lhs + " = " + tokens.get(3).value);
        }
    }
}
