package edu.univ.erp.service;
import edu.univ.erp.data.DBConnection;
import java.sql.*;
import java.util.*;
//StudentService: DB helpers used by StudentDashboard UI.
 // The class provides both static helpers and instance wrappers so my UI calls (studentService.register(...))
 // will compile and run.
 //- SQL is defensive based on my schema/databases:
 //registrations(registration_id, section_id, registered_at, student_user_id, student_id)
 //students(user_id, ..., student_id)
 //sections(section_id, course_code, course_title, ...)
 //grades(grade_id, section_id, student_id, student_user_id, score, final_grade, ...)
public final class StudentService {
    public StudentService() {}
    // These are my small helpers
    private static Object safeGet(ResultSet rs, String col) {
        try { return rs.getObject(col); }
        catch (SQLException ex) { return null; }
    }
    private static boolean tableExists(Connection c, String tname) throws SQLException {
        DatabaseMetaData md=c.getMetaData();
        try (ResultSet rs=md.getTables(null, null, tname, null)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs=md.getTables(null, null, tname.toUpperCase(), null)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs=md.getTables(null, null, tname.toLowerCase(), null)) {
            return rs.next();
        }
    }
    // Try to find students.student_id for a given auth user id (students.user_id = auth user id).
    //Returns null if not found
    private static Long findStudentIdForAuthUser(Connection c, long authUserId) throws SQLException {
        String q="SELECT student_id FROM students WHERE user_id = ? LIMIT 1";
        try (PreparedStatement ps=c.prepareStatement(q)) {
            ps.setLong(1, authUserId);
            try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) return rs.getLong("student_id");
            }
        }
        return null;
    }
    //LIST sections 
    // Static: list available sections with some fields
    public static List<Map<String,Object>> listAvailableSections() throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        String sql=
            "SELECT s.section_id, s.course_code, s.course_title, s.day_of_week, s.start_time, s.end_time, s.room, s.capacity, s.semester, s.year " +
            "FROM sections s ORDER BY s.course_code, s.section_id LIMIT 1000";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                Map<String,Object> m=new LinkedHashMap<>();
                m.put("section_id", safeGet(rs,"section_id"));
                m.put("course_code", safeGet(rs,"course_code"));
                m.put("course_title", safeGet(rs,"course_title"));
                m.put("day_of_week", safeGet(rs,"day_of_week"));
                m.put("start_time", safeGet(rs,"start_time"));
                m.put("end_time", safeGet(rs,"end_time"));
                m.put("room", safeGet(rs,"room"));
                m.put("capacity", safeGet(rs,"capacity"));
                m.put("semester", safeGet(rs,"semester"));
                m.put("year", safeGet(rs,"year"));
                out.add(m);
            }
        }
        return out;
    }
    // Instance wrapper for UI 
    public List<Map<String,Object>> listAvailableSectionsInstance() throws Exception {
        return listAvailableSections();
    }
    //REGISTER / DROP 
     //Static: register auth user into sectionId.
     // Tries to insert using registrations.student_user_id if present, otherwise registrations.student_id (lookup students)
    public static boolean registerToSection(long authUserId, int sectionId) throws Exception {
        if (authUserId<=0) return false;
        try (Connection c=DBConnection.getMainConnection()) {
            DatabaseMetaData md=c.getMetaData();
            boolean hasStudentUserId=false;
            boolean hasStudentIdInRegistrations = false;
            try (ResultSet r=md.getColumns(null, null, "registrations", "student_user_id")) { hasStudentUserId=r.next(); }
            try (ResultSet r=md.getColumns(null, null, "registrations", "student_id")) { hasStudentIdInRegistrations=r.next(); }
            if (hasStudentUserId) {
                // prevent duplicates
                String check="SELECT 1 FROM registrations WHERE section_id = ? AND student_user_id = ? LIMIT 1";
                try (PreparedStatement ps=c.prepareStatement(check)) {
                    ps.setInt(1, sectionId);
                    ps.setLong(2, authUserId);
                    try (ResultSet rs=ps.executeQuery()) { if (rs.next()) return false; }
                }
                String insert="INSERT INTO registrations (section_id, student_user_id) VALUES (?, ?)";
                try (PreparedStatement ps=c.prepareStatement(insert)) {
                    ps.setInt(1, sectionId);
                    ps.setLong(2, authUserId);
                    return ps.executeUpdate() > 0;
                }
            } else if (hasStudentIdInRegistrations) {
                Long sid=findStudentIdForAuthUser(c, authUserId);
                if (sid==null) return false;
                String check="SELECT 1 FROM registrations WHERE section_id = ? AND student_id = ? LIMIT 1";
                try (PreparedStatement ps = c.prepareStatement(check)) {
                    ps.setInt(1, sectionId);
                    ps.setLong(2, sid);
                    try (ResultSet rs=ps.executeQuery()) { if (rs.next()) return false; }
                }
                String insert="INSERT INTO registrations (section_id, student_id) VALUES (?, ?)";
                try (PreparedStatement ps=c.prepareStatement(insert)) {
                    ps.setInt(1, sectionId);
                    ps.setLong(2, sid);
                    return ps.executeUpdate() > 0;
                }
            } else {
                return false;
            }
        }
    }
    //Instance wrapper for UI (register expects int,int) 
    public boolean register(int authUserId, int sectionId) {
        try { return registerToSection((long)authUserId, sectionId); }
        catch (Exception ex) { ex.printStackTrace(); return false; }
    }
    //Static: drop registration for auth user and sectionId
    public static boolean dropFromSection(long authUserId, int sectionId) throws Exception {
        if (authUserId<=0) return false;
        try (Connection c=DBConnection.getMainConnection()) {
            DatabaseMetaData md=c.getMetaData();
            boolean hasStudentUserId=false;
            boolean hasStudentIdInRegistrations = false;
            try (ResultSet r=md.getColumns(null, null, "registrations", "student_user_id")) { hasStudentUserId=r.next(); }
            try (ResultSet r=md.getColumns(null, null, "registrations", "student_id")) { hasStudentIdInRegistrations=r.next(); }
            if (hasStudentUserId) {
                String del="DELETE FROM registrations WHERE section_id = ? AND student_user_id = ?";
                try (PreparedStatement ps=c.prepareStatement(del)) {
                    ps.setInt(1, sectionId);
                    ps.setLong(2, authUserId);
                    return ps.executeUpdate() > 0;
                }
            } else if (hasStudentIdInRegistrations) {
                Long sid=findStudentIdForAuthUser(c, authUserId);
                if (sid==null) return false;
                String del="DELETE FROM registrations WHERE section_id = ? AND student_id = ?";
                try (PreparedStatement ps = c.prepareStatement(del)) {
                    ps.setInt(1, sectionId);
                    ps.setLong(2, sid);
                    return ps.executeUpdate() > 0;
                }
            } else {
                return false;
            }
        }
    }
    // Instance wrapper for UI (drop expects int,int) 
    public boolean drop(int authUserId, int sectionId) {
        try { return dropFromSection((long)authUserId, sectionId); }
        catch (Exception ex) { ex.printStackTrace(); return false; }
    }
    //LIST MY ENROLLMENTS
     //Static: list enrollments for authenticated user (joins to sections for display).
     // Returns rows with keys: registration_id, section_id, course_code, course_title, day_of_week, start_time, registered_at
    public static List<Map<String,Object>> listMyEnrollmentsByAuthUser(long authUserId) throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        if (authUserId<=0) return out;
        String regSub=
            "SELECT r.registration_id, r.section_id, r.student_user_id, r.student_id, r.registered_at " +
            "FROM registrations r " +
            "WHERE (r.student_user_id IS NOT NULL AND r.student_user_id = ?) " +
            "   OR (r.student_id IS NOT NULL AND r.student_id = (SELECT s.student_id FROM students s WHERE s.user_id = ? LIMIT 1))";
        String sql=
            "SELECT rr.registration_id, rr.section_id, sec.course_code, sec.course_title, sec.day_of_week, sec.start_time, rr.registered_at " +
            "FROM (" + regSub + ") rr JOIN sections sec ON sec.section_id = rr.section_id " +
            "ORDER BY rr.registration_id";

        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setLong(1, authUserId);
            ps.setLong(2, authUserId);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m=new LinkedHashMap<>();
                    m.put("registration_id", safeGet(rs,"registration_id"));
                    m.put("section_id", safeGet(rs,"section_id"));
                    m.put("course_code", safeGet(rs,"course_code"));
                    m.put("course_title", safeGet(rs,"course_title"));
                    m.put("day_of_week", safeGet(rs,"day_of_week"));
                    m.put("start_time", safeGet(rs,"start_time"));
                    m.put("registered_at", safeGet(rs,"registered_at"));
                    out.add(m);
                }
            }
        }
        return out;
    }
    // Instance wrapper for UI 
    public List<Map<String,Object>> listMyEnrollmentsByAuthUserInstance(long authUserId) {
        try { return listMyEnrollmentsByAuthUser(authUserId); }
        catch (Exception ex) { ex.printStackTrace(); return Collections.emptyList(); }
    }
    //GRADES/TRANSCRIPT
     //Static: list grades for auth user. It expects grades joined by registration_id (preferred).
     // Returns rows: grade_id, registration_id, section_id, course_code, course_title, score, final_grade, updated_at
    public static List<Map<String,Object>> listGradesByAuthUser(long authUserId) throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        if (authUserId<=0) return out;
        try (Connection c=DBConnection.getMainConnection()) {
            if (!tableExists(c, "grades")) return out;
            // prefer join by registration_id
            String regSub=
                "SELECT r.registration_id, r.section_id FROM registrations r " +
                "WHERE (r.student_user_id IS NOT NULL AND r.student_user_id = ?) " +
                "   OR (r.student_id IS NOT NULL AND r.student_id = (SELECT s.student_id FROM students s WHERE s.user_id = ? LIMIT 1))";
            String sql=
                "SELECT g.grade_id, r.registration_id, r.section_id, sec.course_code, sec.course_title, g.score, g.final_grade, g.updated_at " +
                "FROM (" + regSub + ") r " +
                "JOIN sections sec ON sec.section_id = r.section_id " +
                "JOIN grades g ON (g.registration_id IS NOT NULL AND g.registration_id = r.registration_id) OR (g.student_user_id IS NOT NULL AND g.student_user_id = ?) OR (g.student_id IS NOT NULL AND g.student_id = (SELECT s.student_id FROM students s WHERE s.user_id = ? LIMIT 1)) " +
                "ORDER BY sec.course_code, g.updated_at";
            try (PreparedStatement ps=c.prepareStatement(sql)) {
                ps.setLong(1, authUserId);
                ps.setLong(2, authUserId);
                ps.setLong(3, authUserId);
                ps.setLong(4, authUserId);
                try (ResultSet rs=ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String,Object> m = new LinkedHashMap<>();
                        m.put("grade_id", safeGet(rs,"grade_id"));
                        m.put("registration_id", safeGet(rs,"registration_id"));
                        m.put("section_id", safeGet(rs,"section_id"));
                        m.put("course_code", safeGet(rs,"course_code"));
                        m.put("course_title", safeGet(rs,"course_title"));
                        m.put("score", safeGet(rs,"score"));
                        m.put("final_grade", safeGet(rs,"final_grade"));
                        m.put("updated_at", safeGet(rs,"updated_at"));
                        out.add(m);
                    }
                }
            }
        }
        return out;
    }
    //Instance wrapper for UI
    public List<Map<String,Object>> listGradesByAuthUserInstance(long authUserId) {
        try { return listGradesByAuthUser(authUserId); }
        catch (Exception ex) { ex.printStackTrace(); return Collections.emptyList(); }
    }
    // Generate a CSV transcript string for auth user
    public static String generateTranscriptByAuthUser(long authUserId) throws Exception {
        List<Map<String,Object>> grades=listGradesByAuthUser(authUserId);
        if (grades.isEmpty()) {
            try (Connection c=DBConnection.getMainConnection()) {
                if (!tableExists(c, "grades")) return "NO_GRADES_TABLE";
            }
            return "NO_GRADES_FOUND";
        }
        StringBuilder sb=new StringBuilder();
        sb.append("course_code,course_title,section_id,score,final_grade,updated_at\n");
        for (Map<String,Object> g : grades) {
            String course=g.get("course_code")==null?"":g.get("course_code").toString();
            String title=g.get("course_title")==null?"":g.get("course_title").toString();
            String sec=g.get("section_id")==null?"":g.get("section_id").toString();
            String score=g.get("score")==null?"":g.get("score").toString();
            String fgrade=g.get("final_grade")==null?"":g.get("final_grade").toString();
            String updated=g.get("updated_at")==null?"":g.get("updated_at").toString();
            sb.append('"').append(course.replace("\"","\"\"")).append("\",");
            sb.append('"').append(title.replace("\"","\"\"")).append("\",");
            sb.append(sec).append(",");
            sb.append(score).append(",");
            sb.append('"').append(fgrade.replace("\"","\"\"")).append("\",");
            sb.append('"').append(updated.replace("\"","\"\"")).append("\"\n");
        }
        return sb.toString();
    }
    // Instance wrapper 
    public String generateTranscript(int authUserId) {
        try { return generateTranscriptByAuthUser((long)authUserId); }
        catch (Exception ex) { ex.printStackTrace(); return "ERROR"; }
    }
}
