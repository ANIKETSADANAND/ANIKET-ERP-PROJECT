package edu.univ.erp.test;
import edu.univ.erp.data.DBConnection;
import edu.univ.erp.service.AuthService;
import java.io.InputStream;
import java.util.Properties;
import java.util.Scanner;
public class TestLogin {
    public static void main(String[] args) throws Exception {
        // Loading the properties
        Properties p=new Properties();
        try (InputStream in=TestLogin.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (in!=null) {
                p.load(in);
            } else {
                System.err.println("Could not find application.properties in classpath (src/main/resources).");
                return;
            }
        }
        // Initialize DB connections
        try {
            DBConnection.initFromProperties(p);
        } catch (Exception e) {
            System.err.println("Failed to initialize DB connections: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        // Create scanner for user input. Suppress resource warning because I don't want to close System.in
        @SuppressWarnings("resource")
        Scanner sc=new Scanner(System.in);
        System.out.print("Username: ");
        String u=sc.nextLine().trim();
        System.out.print("Password: ");
        String pass=sc.nextLine().trim();
        boolean ok=false;
        try {
            ok=AuthService.login(u, pass);
            System.out.println("Login success: " + ok);
            if (ok) {
                System.out.println("Session started. Now you can open the UI (or run further tests).");
            } else {
                System.out.println("Login failed. Check username/password or DB seed.");
            }
        } catch (Exception ex) {
            System.err.println("Error during login: " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            if (ok) {
                AuthService.logout();
            }
        }
    }
}
