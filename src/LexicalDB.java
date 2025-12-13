// Source code is decompiled from a .class file using FernFlower decompiler (from Intellij IDEA).
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Scanner;

public class LexicalDB {
   public LexicalDB() {
   }

   public static void main(String[] var0) {
      String[] var1 = new String[]{"int", "float", "double", "char", "if", "else", "for", "while", "return"};
      Scanner var2 = new Scanner(System.in);

      try {
         Class.forName("com.mysql.cj.jdbc.Driver");
         Connection var3 = DriverManager.getConnection("jdbc:mysql://localhost:3306/lex", "root", "Maheswari7*#");
         Statement var4 = var3.createStatement();
         System.out.println("Enter code:");
         String var5 = var2.nextLine();
         String[] var6 = var5.split("(?=[=+\\-*/();])|(?<=[=+\\-*/();])|\\s+");
         String[] var7 = var6;
         int var8 = var6.length;

         for(int var9 = 0; var9 < var8; ++var9) {
            String var10 = var7[var9];
            var10 = var10.trim();
            if (!var10.isEmpty()) {
               String var11 = "";
               if (Arrays.asList(var1).contains(var10)) {
                  var11 = "KEYWORD";
               } else if (var10.matches("[0-9]+")) {
                  var11 = "NUMBER";
               } else if (var10.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                  var11 = "IDENTIFIER";
               } else if (var10.matches("[=+\\-*/]")) {
                  var11 = "OPERATOR";
               } else if (var10.matches("[();]")) {
                  var11 = "SYMBOL";
               } else {
                  var11 = "UNKNOWN";
               }

               System.out.println(var10 + " -> " + var11);
               String var12 = "INSERT INTO tookens(token_value, token_type) VALUES(?,?)";
               PreparedStatement var13 = var3.prepareStatement(var12);
               var13.setString(1, var10);
               var13.setString(2, var11);
               var13.executeUpdate();
            }
         }

         var3.close();
         var2.close();
      } catch (Exception var14) {
         System.out.println(var14);
      }

   }
}
