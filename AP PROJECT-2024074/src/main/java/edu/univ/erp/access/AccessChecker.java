package edu.univ.erp.access;
import edu.univ.erp.auth.Session;
//These are the Small helpers to check or access/roles in UI code
public final class AccessChecker {
    private AccessChecker() {}
    public static boolean isAdmin() {
        String r = Session.getCurrentRole();
        return r != null && r.equalsIgnoreCase("ADMIN");
    }
    public static boolean isInstructor() {
        String r = Session.getCurrentRole();
        return r != null && r.equalsIgnoreCase("INSTRUCTOR");
    }
    public static boolean isStudent() {
        String r = Session.getCurrentRole();
        return r != null && r.equalsIgnoreCase("STUDENT");
    }
}
