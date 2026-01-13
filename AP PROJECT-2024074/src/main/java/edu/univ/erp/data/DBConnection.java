package edu.univ.erp.data;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

//Central DB connection helper.
//Two initialization styles:
// - initFromProperties(Properties p)  
// - initFromResource()               
//Exposes:
// - getAuthConnection()
// - getMainConnection()
// - getConnection()   (legacy convenience -> returns auth connection)
// Call DBConnection.shutdown() on shutdown.
 //DB connection is the Java file where my program connects to MySQL
public final class DBConnection {
    private static volatile HikariDataSource authDs;
    private static volatile HikariDataSource mainDs;
    private DBConnection() {}
     // Initialize pools using a java.util.Properties.
     // Required keys:
     // - erp.auth.jdbcUrl
     // - erp.main.jdbcUrl
     // - erp.db.user
     //  - erp.db.password
    public static synchronized void initFromProperties(Properties p) {
        if (p==null) throw new IllegalArgumentException("Properties cannot be null");
        String authUrl=p.getProperty("erp.auth.jdbcUrl");
        String mainUrl=p.getProperty("erp.main.jdbcUrl");
        String user=p.getProperty("erp.db.user");
        String pass=p.getProperty("erp.db.password");
        if (authUrl==null || mainUrl==null || user==null) {
            throw new IllegalArgumentException("Missing DB connection properties (erp.auth.jdbcUrl, erp.main.jdbcUrl, erp.db.user)");
        }
        // only create each ds once
        if (authDs==null) {
            HikariConfig c=new HikariConfig();
            c.setJdbcUrl(authUrl);
            c.setUsername(user);
            c.setPassword(pass);
            c.setMaximumPoolSize(5);
            c.setPoolName("erp-auth-pool");
            authDs=new HikariDataSource(c);
        }
        if (mainDs==null) {
            HikariConfig c=new HikariConfig();
            c.setJdbcUrl(mainUrl);
            c.setUsername(user);
            c.setPassword(pass);
            c.setMaximumPoolSize(5);
            c.setPoolName("erp-main-pool");
            mainDs=new HikariDataSource(c);
        }
    }
     //Convenience initializer: reads application.properties from classpath root.
     // I use it when I don't want to construct Properties manually.
    public static void initFromResource() throws Exception {
        Properties p=new Properties();
        try (InputStream is=DBConnection.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (is==null) throw new IllegalStateException("application.properties not found on classpath");
            p.load(is);
        }
        initFromProperties(p);
    }
    //Returns a Connection to the auth DB (users_auth)
    public static Connection getAuthConnection() throws SQLException {
        if (authDs==null) throw new IllegalStateException("DBConnection not initialized. Call initFromProperties(...) or initFromResource() first.");
        return authDs.getConnection();
    }
    //Returns a Connection to the main DB (courses/sections/students etc)
    public static Connection getMainConnection() throws SQLException {
        if (mainDs==null) throw new IllegalStateException("DBConnection not initialized. Call initFromProperties(...) or initFromResource() first.");
        return mainDs.getConnection();
    }
    //Legacy convenience: returns auth connection
    public static Connection getConnection() throws SQLException {
        return getAuthConnection();
    }
    // Shutdown pools (call on app exit)
    public static synchronized void shutdown() {
        if (authDs!=null) {
            try { authDs.close(); } catch (Exception ignored) {}
            authDs=null;
        }
        if (mainDs!=null) {
            try { mainDs.close(); } catch (Exception ignored) {}
            mainDs=null;
        }
    }
}