package edu.univ.erp.util;
// this is used  to generate BCrypt hashes from plain text.
//run it like: java HashGen test123 → outputs the hash to use in seed SQL.
//Helps to create secure passwords for the Auth DB.
public class HashGen {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: HashGen <password>");
            System.exit(1);
        }
        String hash=PasswordHash.hash(args[0]);
        System.out.println("Hash for \"" + args[0] + "\":");
        System.out.println(hash);
    }
}
