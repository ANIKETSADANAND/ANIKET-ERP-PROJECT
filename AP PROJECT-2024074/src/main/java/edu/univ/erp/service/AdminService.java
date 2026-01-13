package edu.univ.erp.service;
import edu.univ.erp.data.DBConnection;
import edu.univ.erp.util.PasswordHash;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
 //AdminService:create users,courses,sections,assign instructors,register students.
 // Adapted to your schema(courses.code,sections.instructor_user_id, students.user_id/roll_number,registrations.student_user_id/student_id). 
public final class AdminService {
    public AdminService() {}
    //Create user in erp_auth and optional main-db record 
    public long createUser(String username,String role,String passwordPlain,boolean createMainRecord,String fullName,String rollOrDept) throws Exception {
        if (username==null || role==null || passwordPlain==null) return -1;
        username=username.trim();
        role=role.trim().toUpperCase();
        if (username.isEmpty() || passwordPlain.isEmpty()) return -1;
        String hash=PasswordHash.hash(passwordPlain);
        // insert into auth DB
        String sql="INSERT INTO users_auth (username, role, pwd_hash, status) VALUES (?, ?, ?, 'ACTIVE')";
        try (Connection auth=DBConnection.getAuthConnection();
             PreparedStatement ps=auth.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, role);
            ps.setString(3, hash);
            int aff=ps.executeUpdate();
            if (aff==0) return -1;
            long userId;
            try (ResultSet keys=ps.getGeneratedKeys()) {
                if (keys.next()) userId=keys.getLong(1);
                else {
                    // fallback: select
                    try (PreparedStatement ps2=auth.prepareStatement("SELECT user_id FROM users_auth WHERE username = ? LIMIT 1")) {
                        ps2.setString(1, username);
                        try (ResultSet rs=ps2.executeQuery()) {
                            if (rs.next()) userId=rs.getLong("user_id");
                            else return -1;
                        }
                    }
                }
            }
            if (createMainRecord) {
                createMainRow(userId, role, fullName, rollOrDept);
            }
            return userId;
        }
    }
    private void createMainRow(long userId, String role, String fullName, String rollOrDept) throws Exception {
        try (Connection c=DBConnection.getMainConnection()) {
            if ("STUDENT".equalsIgnoreCase(role)) {
                String s="INSERT INTO students (user_id, roll_number, name, program, year) VALUES (?, ?, ?, NULL, NULL)";
                try (PreparedStatement ps=c.prepareStatement(s)) {
                    ps.setLong(1, userId);
                    ps.setString(2, (rollOrDept==null || rollOrDept.trim().isEmpty()) ? null : rollOrDept.trim());
                    ps.setString(3, (fullName==null || fullName.trim().isEmpty()) ? null : fullName.trim());
                    ps.executeUpdate();
                }
            } else if ("INSTRUCTOR".equalsIgnoreCase(role)) {
                String s="INSERT INTO instructors (user_id, department) VALUES (?, ?)";
                try (PreparedStatement ps=c.prepareStatement(s)) {
                    ps.setLong(1, userId);
                    ps.setString(2, (rollOrDept==null || rollOrDept.trim().isEmpty()) ? null : rollOrDept.trim());
                    ps.executeUpdate();
                }
            } else {
                // ADMIN: no main-db row
            }
        }
    }
    //Course operations
    public long createCourse(String code, String title, int credits) throws Exception {
        if (code==null || title==null) return -1;
        String sql="INSERT INTO courses (code, title, credits, course_code) VALUES (?, ?, ?, ?)";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, code.trim());
            ps.setString(2, title.trim());
            ps.setInt(3, credits);
            ps.setString(4, code.trim());
            int aff=ps.executeUpdate();
            if (aff==0) return -1;
            try (ResultSet keys=ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return -1;
        }
    }
    public List<Map<String, Object>> listCourses() throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        String sql="SELECT course_id, code, title, credits FROM courses ORDER BY code";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                Map<String,Object> m=new LinkedHashMap<>();
                m.put("course_id", rs.getInt("course_id"));
                m.put("code", rs.getString("code"));
                m.put("title", rs.getString("title"));
                m.put("credits", rs.getInt("credits"));
                out.add(m);
            }
        }
        return out;
    }
    //Section operations
    public long createSection(int courseId, Long instructorUserId, String dayOfWeek, Time startTime, Time endTime, String room, int capacity, String semester, int year) throws Exception {
        // we will also store the course code/title for easy display
        String courseInfoSql="SELECT code, title FROM courses WHERE course_id = ? LIMIT 1";
        String code=null, title=null;
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(courseInfoSql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) {
                    code=rs.getString("code");
                    title=rs.getString("title");
                }
            }
        }
        String insert="INSERT INTO sections (course_id, instructor_user_id, day_of_week, start_time, end_time, room, capacity, semester, year, course_title, course_code) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            if (instructorUserId!=null) ps.setLong(2, instructorUserId); else ps.setNull(2, Types.BIGINT);
            ps.setString(3, dayOfWeek);
            if (startTime!=null) ps.setTime(4, startTime); else ps.setNull(4, Types.TIME);
            if (endTime!=null) ps.setTime(5, endTime); else ps.setNull(5, Types.TIME);
            ps.setString(6, room);
            ps.setInt(7, capacity);
            ps.setString(8, semester);
            ps.setInt(9, year);
            ps.setString(10, title);
            ps.setString(11, code);
            int aff=ps.executeUpdate();
            if (aff==0) return -1;
            try (ResultSet keys=ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
            return -1;
        }
    }
    public List<Map<String,Object>> listSections() throws Exception {
        List<Map<String,Object>> out=new ArrayList<>();
        String sql="SELECT section_id, course_id, course_code, course_title, instructor_user_id, day_of_week, start_time, end_time, room, capacity, semester, year FROM sections ORDER BY section_id";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                Map<String,Object> m = new LinkedHashMap<>();
                m.put("section_id", rs.getInt("section_id"));
                m.put("course_id", rs.getInt("course_id"));
                m.put("course_code", rs.getString("course_code"));
                m.put("course_title", rs.getString("course_title"));
                m.put("instructor_user_id", rs.getObject("instructor_user_id"));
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
    public boolean assignInstructorToSection(int sectionId, long instructorUserId) throws Exception {
        // check user exists and role is INSTRUCTOR
        String check="SELECT role FROM erp_auth.users_auth WHERE user_id = ? LIMIT 1";
        try (Connection auth=DBConnection.getAuthConnection();
             PreparedStatement ps=auth.prepareStatement(check)) {
            ps.setLong(1, instructorUserId);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) return false;
                String role=rs.getString("role");
                if (!"INSTRUCTOR".equalsIgnoreCase(role)) return false;
            }
        }
        String upd="UPDATE sections SET instructor_user_id = ? WHERE section_id = ?";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(upd)) {
            ps.setLong(1, instructorUserId);
            ps.setInt(2, sectionId);
            return ps.executeUpdate() > 0;
        }
    }
    //Students list & register 
    public List<Map<String,Object>> listStudents() throws Exception {
        List<Map<String,Object>> out = new ArrayList<>();
        // join students (main) with auth username
        String sql="SELECT s.user_id, s.student_id, s.roll_number, s.name, ua.username FROM students s JOIN erp_auth.users_auth ua ON ua.user_id = s.user_id ORDER BY s.user_id";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(sql);
             ResultSet rs=ps.executeQuery()) {
            while (rs.next()) {
                Map<String,Object> m=new LinkedHashMap<>();
                m.put("user_id", rs.getInt("user_id"));
                m.put("student_id", rs.getObject("student_id"));
                m.put("roll_number", rs.getString("roll_number"));
                m.put("name", rs.getString("name"));
                m.put("username", rs.getString("username"));
                out.add(m);
            }
        }
        return out;
    }
    public boolean registerStudentToSectionByUsername(int sectionId, String studentUsername) throws Exception {
        // find user_id
        Long authUserId=null;
        try (Connection auth=DBConnection.getAuthConnection();
             PreparedStatement ps=auth.prepareStatement("SELECT user_id FROM users_auth WHERE username = ? LIMIT 1")) {
            ps.setString(1, studentUsername);
            try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) authUserId=rs.getLong("user_id");
                else return false;
            }
        }
        if (authUserId==null) return false;
        // find student_id in students table
        Integer studentId=null;
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement("SELECT student_id FROM students WHERE user_id = ? LIMIT 1")) {
            ps.setLong(1, authUserId);
            try (ResultSet rs=ps.executeQuery()) {
                if (rs.next()) studentId=rs.getInt("student_id");
            }
        }
        // avoid duplicates
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement chk=c.prepareStatement("SELECT 1 FROM registrations WHERE section_id = ? AND student_user_id = ? LIMIT 1")) {
            chk.setInt(1, sectionId);
            chk.setLong(2, authUserId);
            try (ResultSet rs=chk.executeQuery()) {
                if (rs.next()) return false; // already registered
            }
        }
        // insert for registrations
        String ins="INSERT INTO registrations (section_id, student_user_id, student_id) VALUES (?, ?, ?)";
        try (Connection c=DBConnection.getMainConnection();
             PreparedStatement ps=c.prepareStatement(ins)) {
            ps.setInt(1, sectionId);
            ps.setLong(2, authUserId);
            if (studentId!=null) ps.setInt(3, studentId);
            else ps.setNull(3, Types.INTEGER);
            return ps.executeUpdate()>0;
        }
    }
}