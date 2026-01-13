package edu.univ.erp;
import edu.univ.erp.data.DBConnection;
import edu.univ.erp.ui.LoginFrame;
import java.io.InputStream;
import java.util.Properties;
//this is used for the entry point of your entire ERP application.
//It loads the database settings, creates DB connections, and opens the Login UI.
//Without Main.java, the program cannot start.
public class Main {
    public static void main(String[] args) {
        try {
            Properties p=new Properties();
            try (InputStream in=Main.class.getClassLoader().getResourceAsStream("application.properties")) {
                if (in!=null) p.load(in);
            }
            DBConnection.initFromProperties(p);
            // show login
            LoginFrame.showLogin();
            // add a shutdown hook to close pools
            Runtime.getRuntime().addShutdownHook(new Thread(DBConnection::shutdown));
        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("Fatal error in Main: " + ex.getMessage());
            System.exit(1);
        }
    }
}
