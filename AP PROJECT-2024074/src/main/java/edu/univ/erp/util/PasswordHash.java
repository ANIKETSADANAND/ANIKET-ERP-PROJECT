package edu.univ.erp.util;
import org.mindrot.jbcrypt.BCrypt;
//this is used for a utility class that hashes passwords using BCrypt.
//It ensures you never store real passwords in the database.
//Also verifies user-entered passwords during login.
public final class PasswordHash {
    private PasswordHash() {}
    public static String hash(String passwordPlain) {
        return BCrypt.hashpw(passwordPlain, BCrypt.gensalt(10));
    }
    public static boolean verify(String plain, String hash) {
        if (plain==null || hash==null) return false;
        try {
            return BCrypt.checkpw(plain, hash);
        } catch (Exception ex) {
            return false;
        }
    }
}
