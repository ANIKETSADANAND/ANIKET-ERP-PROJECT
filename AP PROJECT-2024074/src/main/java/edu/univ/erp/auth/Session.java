package edu.univ.erp.auth;
//Simple static session holders for a single-user desktop app.
public final class Session {
    private static volatile User current;
    private Session() {}
    public static synchronized void setCurrent(User u) {
        current = u;
    }
    public static synchronized User getCurrent() {
        return current;
    }
    public static synchronized void clear() {
        current = null;
    }
    public static synchronized String getCurrentRole() {
        return current == null ? null : current.getRole();
    }
    public static synchronized boolean isAuthenticated() {
        return current != null;
    }
}
