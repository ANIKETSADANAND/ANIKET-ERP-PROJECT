package edu.univ.erp.util;
import org.mindrot.jbcrypt.BCrypt;
// this is used  to generate BCrypt hashes from plain text.
//run it like: java HashGen test123 → outputs the hash to use in seed SQL.
//Helps to create secure passwords for the Auth DB.

public class HashGenerator {
    public static void main(String[] args) {
        if (args==null || args.length==0) {
            System.out.println("Usage: java edu.univ.erp.util.HashGenerator <password>");
            return;
        }
        String pwd=args[0];
        String hash=BCrypt.hashpw(pwd, BCrypt.gensalt(10));
        System.out.println(pwd + " => " + hash);
    }
}
