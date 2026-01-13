package edu.univ.erp.auth;
//Simple immutable User model used by AuthService / Session / UI.
//Constructor matches how AuthService constructs users:
//new User(id, username, role, status)
 //Provides:
 // - getId()           -> numeric user id (user_id in DB)
 // - getUsername()     -> username string
 // - getRole()         -> role (ADMIN / INSTRUCTOR / STUDENT)
 // - getStatus()       -> account status (ACTIVE, etc.)
 // - isActive(), isAdmin(), isInstructor(), isStudent() helpers
 
public final class User {
    private final long id;
    private final String username;
    private final String role;
    private final String status;
    public User(long id, String username, String role, String status) {
        this.id=id;
        this.username=username==null ? "" : username;
        this.role=role==null ? "" : role.toUpperCase().trim();
        this.status=status==null ? "" : status.toUpperCase().trim();
    }
    // Numeric user id (maps to users_auth.user_id) 
    public long getId() {
        return id;
    }
    // Username string (maps to users_auth.username) 
    public String getUsername() {
        return username;
    }
    // Role string (e.g. ADMIN, INSTRUCTOR, STUDENT) 
    public String getRole() {
        return role;
    }
    // Account status (e.g. ACTIVE, DISABLED) 
    public String getStatus() {
        return status;
    }
    // Convenience check: is the account active? 
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }
    // Convenience: is admin role 
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
    // Convenience: is instructor role 
    public boolean isInstructor() {
        return "INSTRUCTOR".equalsIgnoreCase(role);
    }
    // Convenience: is student role 
    public boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(role);
    }
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
