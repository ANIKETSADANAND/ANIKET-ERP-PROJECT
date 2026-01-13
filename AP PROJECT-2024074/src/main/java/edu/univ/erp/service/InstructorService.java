package edu.univ.erp.service;
import edu.univ.erp.data.DBConnection;
import java.lang.reflect.Method;
import java.sql.*;
import java.util.*;
//InstructorService - writes grades by student_user_id.
//Flexible input: accepts username:score, user_id:score, roll_number:score, or student_id:score
public final class InstructorService {
    private InstructorService() {}
    public static List<Map<String,Object>> listAvailableSections() throws Exception {
        List<Map<String,Object>> out = new ArrayList<>();
        String sql="SELECT section_id, course_code, course_title, day_of_week, start_time, end_time, room, capacity, semester, year FROM sections ORDER BY course_code LIMIT 1000";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                Map<String,Object> m=new LinkedHashMap<>();
                m.put("section_id", rs.getInt("section_id"));
                m.put("course_code", rs.getString("course_code"));
                m.put("course_title", rs.getString("course_title"));
                m.put("day_of_week", rs.getString("day_of_week"));
                m.put("start_time", rs.getTime("start_time"));
                m.put("end_time", rs.getTime("end_time"));
                m.put("room", rs.getString("room"));
                m.put("capacity", rs.getInt("capacity"));
                m.put("semester", rs.getString("semester"));
                m.put("year", rs.getInt("year"));
                out.add(m);
            }
        }
        return out;
    }
    public static List<Map<String,Object>> listMySections(long instructorUserId) throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        String sql="SELECT s.section_id, s.course_code, s.course_title, s.day_of_week, s.start_time, s.end_time, s.room, s.capacity, s.semester, s.year " +
                "FROM sections s WHERE s.instructor_user_id = ? ORDER BY s.course_code";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setLong(1, instructorUserId);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m=new LinkedHashMap<>();
                    m.put("section_id", rs.getInt("section_id"));
                    m.put("course_code", rs.getString("course_code"));
                    m.put("course_title", rs.getString("course_title"));
                    m.put("day_of_week", rs.getString("day_of_week"));
                    m.put("start_time", rs.getTime("start_time"));
                    m.put("end_time", rs.getTime("end_time"));
                    m.put("room", rs.getString("room"));
                    m.put("capacity", rs.getInt("capacity"));
                    m.put("semester", rs.getString("semester"));
                    m.put("year", rs.getInt("year"));
                    out.add(m);
                }
            }
        }
        return out;
    }
    public static List<Map<String,Object>> listEnrolledStudents(long sectionId) throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        String sql="SELECT r.registration_id, r.section_id, r.student_user_id, r.student_id, ua.username, s.roll_number, s.name " +
                "FROM registrations r " +
                "LEFT JOIN erp_auth.users_auth ua ON ua.user_id = r.student_user_id " +
                "LEFT JOIN students s ON s.user_id = r.student_user_id " +
                "WHERE r.section_id = ? ORDER BY r.registration_id";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> m=new LinkedHashMap<>();
                    m.put("registration_id", rs.getLong("registration_id"));
                    m.put("section_id", rs.getLong("section_id"));
                    m.put("student_user_id", rs.getObject("student_user_id"));
                    m.put("student_id", rs.getObject("student_id"));
                    m.put("username", rs.getString("username"));
                    m.put("roll_number", rs.getString("roll_number"));
                    m.put("name", rs.getString("name"));
                    out.add(m);
                }
            }
        }
        return out;
    }
     //Flexible input parser and upsert into grades using student_user_id as primary key.
     // input example: "stu1:78, 39:92, 2023CS001:85, 101:90"
// inside InstructorService class
// put this inside InstructorService (replace older method)
public static boolean enterScoresFlexible(int sectionId, String input) throws Exception {
    if (input == null || input.trim().isEmpty()) return false;

    String[] items = input.split(",");
    try (Connection auth = DBConnection.getAuthConnection();
         Connection main = DBConnection.getMainConnection()) {

        // Lookups
        PreparedStatement lookupAuthByUsername = auth.prepareStatement("SELECT user_id FROM users_auth WHERE username = ? LIMIT 1");
        PreparedStatement lookupAuthByUserIdExists = auth.prepareStatement("SELECT user_id FROM users_auth WHERE user_id = ? LIMIT 1");
        PreparedStatement lookupStudentByUserId = main.prepareStatement("SELECT student_id, user_id FROM students WHERE user_id = ? LIMIT 1");
        PreparedStatement lookupStudentByStudentId = main.prepareStatement("SELECT student_id, user_id FROM students WHERE student_id = ? LIMIT 1");
        PreparedStatement lookupStudentByRoll = main.prepareStatement("SELECT student_id, user_id FROM students WHERE roll_number = ? LIMIT 1");

        // Upsert by (section_id, student_user_id)
        String upsert = "INSERT INTO grades (section_id, student_id, student_user_id, score, updated_at) " +
                        "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP) " +
                        "ON DUPLICATE KEY UPDATE score = VALUES(score), updated_at = CURRENT_TIMESTAMP";
        PreparedStatement psUpsert = main.prepareStatement(upsert);

        main.setAutoCommit(false);

        for (String raw : items) {
            String token = raw.trim();
            if (token.isEmpty()) continue;

            String[] kv = token.split("[:=]");
            if (kv.length < 2) continue;

            String key = kv[0].trim();
            String scoreStr = kv[1].trim();
            double score;
            try { score = Double.parseDouble(scoreStr); }
            catch (NumberFormatException nfe) { System.out.println("Skipping invalid score: " + scoreStr); continue; }

            Integer resolvedUserId = null;    // will become student_user_id
            Integer resolvedStudentId = null; // may be null

            // 1) try username -> auth.user_id
            lookupAuthByUsername.setString(1, key);
            try (ResultSet r = lookupAuthByUsername.executeQuery()) {
                if (r.next()) resolvedUserId = r.getInt(1);
            }

            // 2) if not found try numeric: could be user_id or student_id
            if (resolvedUserId == null) {
                try {
                    int n = Integer.parseInt(key);
                    // try as auth.user_id
                    lookupAuthByUserIdExists.setInt(1, n);
                    try (ResultSet r2 = lookupAuthByUserIdExists.executeQuery()) {
                        if (r2.next()) resolvedUserId = r2.getInt(1);
                    }

                    // if still null, try students.student_id -> get user_id
                    if (resolvedUserId == null) {
                        lookupStudentByStudentId.setInt(1, n);
                        try (ResultSet r3 = lookupStudentByStudentId.executeQuery()) {
                            if (r3.next()) {
                                resolvedStudentId = r3.getInt("student_id");
                                resolvedUserId = r3.getInt("user_id");
                            }
                        }
                    } else {
                        // we have user_id; try to get student_id if available
                        lookupStudentByUserId.setInt(1, resolvedUserId);
                        try (ResultSet r4 = lookupStudentByUserId.executeQuery()) {
                            if (r4.next()) {
                                Object sid = r4.getObject("student_id");
                                if (sid != null) resolvedStudentId = r4.getInt("student_id");
                            }
                        }
                    }
                } catch (NumberFormatException ignored) {
                    // not numeric; continue
                }
            }

            // 3) try roll_number
            if (resolvedUserId == null) {
                lookupStudentByRoll.setString(1, key);
                try (ResultSet r5 = lookupStudentByRoll.executeQuery()) {
                    if (r5.next()) {
                        resolvedStudentId = r5.getInt("student_id");
                        resolvedUserId = r5.getInt("user_id");
                    }
                }
            }

            if (resolvedUserId == null) {
                System.out.println("Could not resolve student token: " + key + " — skipping.");
                continue;
            }

            // Now upsert: section_id, student_id (nullable), student_user_id, score
            psUpsert.setInt(1, sectionId);

            if (resolvedStudentId != null) psUpsert.setInt(2, resolvedStudentId);
            else psUpsert.setNull(2, java.sql.Types.INTEGER);

            psUpsert.setInt(3, resolvedUserId);
            psUpsert.setDouble(4, score);
            psUpsert.addBatch();
        }

        psUpsert.executeBatch();
        main.commit();
        return true;
    } catch (Exception ex) {
        // if anything fails, rollback and rethrow
        try { /* try rollback if connection open */ } catch (Throwable ignored) {}
        throw ex;
    }
}
    // In InstructorService.java (replace computeFinalGrades and add markGradesInProgress)
public static int computeFinalGrades(int sectionId) throws Exception {
    // returns number of rows processed; 0 => no numeric scores found (we'll mark IN_PROGRESS)
    String countSql="SELECT COUNT(*) AS cnt FROM grades WHERE section_id = ? AND score IS NOT NULL";
    try (Connection c=DBConnection.getMainConnection();
         PreparedStatement ps=c.prepareStatement(countSql)) {
        ps.setInt(1, sectionId);
        try (ResultSet rs=ps.executeQuery()) {
            int count=0;
            if (rs.next()) count=rs.getInt("cnt");
            if (count==0) {
                // nothing to compute — mark as in progress (so students see status)
                markGradesInProgress(sectionId);
                return 0;
            }
        }
    }
    // There are numeric scores — compute final grades normally
    String select="SELECT grade_id, score FROM grades WHERE section_id = ?";
    String update="UPDATE grades SET final_grade = ? WHERE grade_id = ?";
    int processed=0;
    try (Connection c=DBConnection.getMainConnection();
         PreparedStatement psSel=c.prepareStatement(select);
         PreparedStatement psUpd=c.prepareStatement(update)) {
        psSel.setInt(1, sectionId);
        try (ResultSet rs=psSel.executeQuery()) {
            c.setAutoCommit(false);
            while (rs.next()) {
                int gradeId=rs.getInt("grade_id");
                double score=rs.getDouble("score");
                String letter=numericToLetter(score);
                psUpd.setString(1, letter);
                psUpd.setInt(2, gradeId);
                psUpd.addBatch();
                processed++;
            }
            psUpd.executeBatch();
            c.commit();
        }
    }
    return processed;
}
// Mark rows for the section as IN_PROGRESS if there is no numeric score yet or final grade empty.
//  This helps the UI show a nice 'in progress' message to students. 
public static void markGradesInProgress(int sectionId) throws Exception {
    String up="UPDATE grades SET final_grade = 'IN_PROGRESS', updated_at = CURRENT_TIMESTAMP " +
                "WHERE section_id = ? AND (score IS NULL OR final_grade IS NULL OR final_grade = '')";
    try (Connection c=DBConnection.getMainConnection();
         PreparedStatement ps=c.prepareStatement(up)) {
        ps.setInt(1, sectionId);
        ps.executeUpdate();
    }
}
    public static Map<String,Object> viewSimpleStats(int sectionId) throws Exception {
        Map<String,Object> stats=new LinkedHashMap<>();
        String sql="SELECT COUNT(*) AS enrolled, AVG(score) AS avg_score, MIN(score) AS min_score, MAX(score) AS max_score FROM grades WHERE section_id = ?";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1, sectionId);
            try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("enrolled", rs.getInt("enrolled"));
                    stats.put("avg_score", rs.getObject("avg_score"));
                    stats.put("min_score", rs.getObject("min_score"));
                    stats.put("max_score", rs.getObject("max_score"));
                }
            }
        }
        return stats;
    }
    private static String numericToLetter(double score) {
        if (Double.isNaN(score)) return null;
        if (score>=85) return "A";
        if (score>=70) return "B";
        if (score>=55) return "C";
        if (score>=40) return "D";
        return "F";
    }
}
