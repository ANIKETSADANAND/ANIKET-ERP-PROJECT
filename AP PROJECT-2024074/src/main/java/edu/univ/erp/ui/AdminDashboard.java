package edu.univ.erp.ui;
import edu.univ.erp.data.DBConnection;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.service.AuthService;
import edu.univ.erp.auth.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Time;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;
 //Admin dashboard (fully functional): create user, course, section; assign instructor; list things; register student.
 //The imports and JOptionPane overloads so that it compiles cleanly.
public class AdminDashboard extends JFrame {
    private final AdminService adminService = new AdminService();
    public AdminDashboard() {
        super("Admin Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        init();
    }
       private void init() {
        // Top area: title bar + small "logged in as" line
        User cur=AuthService.getCurrentUser();
        String uname=(cur==null) ? "unknown" : cur.getUsername();
        JLabel header=new JLabel("Logged in as: " + uname + " (ADMIN)");
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        header.setHorizontalAlignment(SwingConstants.RIGHT);
        // buildTitleBar returns a JPanel with the big centered title
        JPanel topPanel=new JPanel(new BorderLayout());
        topPanel.add(buildTitleBar(), BorderLayout.CENTER);
        topPanel.add(header, BorderLayout.SOUTH);
        // Left controls
        JPanel left=new JPanel(new GridLayout(0,1,8,8));
        left.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
JButton createUserBtn=new JButton("Create User");
        JButton createCourseBtn=new JButton("Create Course");
        JButton createSectionBtn=new JButton("Create Section");
        JButton assignInstrBtn=new JButton("Assign Instructor");
        JButton listCoursesBtn=new JButton("List Courses");
        JButton listSectionsBtn=new JButton("List Sections");
        JButton listStudentsBtn=new JButton("List Students");
        JButton registerStudentBtn=new JButton("Register Student to Section");
        JButton logoutBtn=new JButton("Logout");
 left.add(createUserBtn);
        left.add(createCourseBtn);
        left.add(createSectionBtn);
        left.add(assignInstrBtn);
        left.add(registerStudentBtn);
        left.add(listCoursesBtn);
        left.add(listSectionsBtn);
        left.add(listStudentsBtn);
        left.add(logoutBtn);
// Action listeners (placeholder handlers - keep your existing methods)
        createUserBtn.addActionListener(e -> onCreateUser());
        createCourseBtn.addActionListener(e -> onCreateCourse());
        createSectionBtn.addActionListener(e -> onCreateSection());
        assignInstrBtn.addActionListener(e -> onAssignInstructor());
        listCoursesBtn.addActionListener(e -> onListCourses());
        listSectionsBtn.addActionListener(e -> onListSections());
        listStudentsBtn.addActionListener(e -> onListStudents());
        registerStudentBtn.addActionListener(e -> onRegisterStudent());
        logoutBtn.addActionListener(e -> {
            AuthService.logout();
            dispose();
            try { LoginFrame.showLogin(); } catch (Throwable t) { System.exit(0); }
        });
        // Layout the main frame
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(left, BorderLayout.WEST);
        // ensure it's painted correctly if you're creating this frame while app is visible
        validate();
        revalidate();
        repaint();
    }
     private JPanel buildTitleBar() {
    JPanel p=new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
    p.setBackground(Color.WHITE);
    // LEFT: IIITD logo
    JLabel logoLabel=new JLabel();
    try {
        // load from classpath root: src/main/resources/iiitd-logo.jpg
        ImageIcon icon=new ImageIcon(getClass().getClassLoader().getResource("iiitd-logo.jpg"));
        Image img=icon.getImage();
        // scale nicely
        Image scaled=img.getScaledInstance(70, 70, Image.SCALE_SMOOTH);
        logoLabel.setIcon(new ImageIcon(scaled));
    } catch (Exception e) {
        // safe fallback if image missing
        logoLabel.setText("IIITD");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 20));
    }
    // RIGHT: Title + Subtitle
    JLabel title = new JLabel("ANIKET SADANAND & DIKSHANT — IIITD ERP SYSTEM", SwingConstants.CENTER);
    title.setFont(new Font("Arial", Font.BOLD, 20));
    JLabel subtitle=new JLabel("Admin Dashboard", SwingConstants.CENTER);
    subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
    subtitle.setBorder(BorderFactory.createEmptyBorder(4,0,0,0));
    JPanel textPanel=new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(title, BorderLayout.CENTER);
    textPanel.add(subtitle, BorderLayout.SOUTH);
    // add both to the title bar
    p.add(logoLabel, BorderLayout.WEST);
    p.add(textPanel, BorderLayout.CENTER);
    return p;
}
    private void onCreateUser() {
        JPanel p=new JPanel(new GridLayout(0,2,6,6));
        JTextField username=new JTextField();
        JPasswordField pwd=new JPasswordField();
        JComboBox<String> role=new JComboBox<>(new String[]{"ADMIN","INSTRUCTOR","STUDENT"});
        JCheckBox createMain=new JCheckBox("Also create main-db record (students/instructors)", true);
        JTextField name=new JTextField();
        JTextField roll=new JTextField();
        p.add(new JLabel("Username:")); p.add(username);
        p.add(new JLabel("Password:")); p.add(pwd);
        p.add(new JLabel("Role:")); p.add(role);
        p.add(new JLabel("Full name:")); p.add(name);
        p.add(new JLabel("Roll (for student) / Dept(for instructor):")); p.add(roll);
        p.add(new JLabel("")); p.add(createMain);
        int r=JOptionPane.showConfirmDialog(this, p, "Create User", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r!=JOptionPane.OK_OPTION) return;
        try {
            long id=adminService.createUser(username.getText().trim(), (String)role.getSelectedItem(), new String(pwd.getPassword()), createMain.isSelected(), name.getText().trim(), roll.getText().trim());
            if (id>0) JOptionPane.showMessageDialog(this, "Created user id=" + id, "Success", JOptionPane.INFORMATION_MESSAGE);
            else JOptionPane.showMessageDialog(this, "Create failed", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onCreateCourse() {
        JPanel p=new JPanel(new GridLayout(0,2,6,6));
        JTextField code=new JTextField();
        JTextField title=new JTextField();
        JTextField credits=new JTextField("3");
        p.add(new JLabel("Course code:")); p.add(code);
        p.add(new JLabel("Title:")); p.add(title);
        p.add(new JLabel("Credits:")); p.add(credits);
        int r=JOptionPane.showConfirmDialog(this, p, "Create Course", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r!=JOptionPane.OK_OPTION) return;
        try {
            int cr=Integer.parseInt(credits.getText().trim());
            long cid=adminService.createCourse(code.getText().trim(), title.getText().trim(), cr);
            if (cid>0) JOptionPane.showMessageDialog(this, "Course created id=" + cid, "Success", JOptionPane.INFORMATION_MESSAGE);
            else JOptionPane.showMessageDialog(this, "Create failed", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Invalid credits", "Input error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onCreateSection() {
        try {
            // load courses to choose
            List<Map<String,Object>> courses=adminService.listCourses();
            if (courses.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No courses found. Create course first.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JPanel p=new JPanel(new GridLayout(0,2,6,6));
            JComboBox<String> courseBox=new JComboBox<>();
            for (Map<String,Object> c : courses) {
                courseBox.addItem(c.get("course_id") + " : " + c.get("code") + " - " + c.get("title"));
            }
            JTextField day=new JTextField("Mon");
            JTextField start=new JTextField("10:30:00");
            JTextField end=new JTextField("12:00:00");
            JTextField room=new JTextField("R101");
            JTextField cap=new JTextField("40");
            JTextField sem=new JTextField("Autumn");
            JTextField year=new JTextField("2025");
            JTextField instrUserId=new JTextField(); // numeric or blank
            p.add(new JLabel("Course:")); p.add(courseBox);
            p.add(new JLabel("Day of week:")); p.add(day);
            p.add(new JLabel("Start (HH:MM:SS):")); p.add(start);
            p.add(new JLabel("End (HH:MM:SS):")); p.add(end);
            p.add(new JLabel("Room:")); p.add(room);
            p.add(new JLabel("Capacity:")); p.add(cap);
            p.add(new JLabel("Semester:")); p.add(sem);
            p.add(new JLabel("Year:")); p.add(year);
            p.add(new JLabel("Instructor user_id (optional):")); p.add(instrUserId);
            int r=JOptionPane.showConfirmDialog(this, p, "Create Section", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r!=JOptionPane.OK_OPTION) return;
            String sel=(String) courseBox.getSelectedItem();
            int courseId=Integer.parseInt(sel.split(":")[0].trim());
            Long instrId=null;
            String insText=instrUserId.getText().trim();
            if (!insText.isEmpty()) instrId=Long.parseLong(insText);
            java.sql.Time st=java.sql.Time.valueOf(start.getText().trim());
            java.sql.Time en=java.sql.Time.valueOf(end.getText().trim());
            int capacity=Integer.parseInt(cap.getText().trim());
            int y=Integer.parseInt(year.getText().trim());
            long sid=adminService.createSection(courseId,instrId,day.getText().trim(),st,en,room.getText().trim(), capacity, sem.getText().trim(), y);
            if (sid>0) JOptionPane.showMessageDialog(this, "Section created id="+sid, "Success", JOptionPane.INFORMATION_MESSAGE);
            else JOptionPane.showMessageDialog(this, "Create section failed", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onAssignInstructor() {
        try {
            List<Map<String,Object>> sections=adminService.listSections();
            if (sections.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No sections found", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] secArr=new String[sections.size()];
            for (int i=0;i<sections.size();i++) {
                Map<String,Object>s=sections.get(i);
                secArr[i]=s.get("section_id") + " : " + s.get("course_code") + " - " + s.get("course_title");
            }
            String secSel=(String) JOptionPane.showInputDialog(this, "Select section:", "Assign Instructor", JOptionPane.PLAIN_MESSAGE, null, secArr, secArr[0]);
            if (secSel==null) return;
            int sectionId=Integer.parseInt(secSel.split(":")[0].trim());
            String instrInput=JOptionPane.showInputDialog(this, "Enter instructor user_id (or username):");
            if (instrInput==null) return;
            instrInput=instrInput.trim();
            long instrUserId;
            // try numeric
            try {
                instrUserId=Long.parseLong(instrInput);
            } catch (NumberFormatException nfe) {
                // lookup username -> id
                instrUserId=lookupUserIdByUsername(instrInput);
                if (instrUserId<=0) {
                    JOptionPane.showMessageDialog(this, "Username not found: " + instrInput, "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            boolean ok=adminService.assignInstructorToSection(sectionId, instrUserId);
            JOptionPane.showMessageDialog(this, ok ? "Assigned" : "Assign failed", ok ? "Success" : "Error", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private long lookupUserIdByUsername(String username) {
        if (username==null || username.trim().isEmpty()) return -1;
        try {
            // Try main-db students first
            List<Map<String,Object>> students=adminService.listStudents();
            for (Map<String,Object>s : students) {
                Object un=s.get("username");
                if (un!=null && username.equalsIgnoreCase(String.valueOf(un))) {
                    Object uid=s.get("user_id");
                    if (uid instanceof Number) return ((Number) uid).longValue();
                    else return Long.parseLong(String.valueOf(uid));
                }
            }
            // fallback: query auth DB directly
            try (java.sql.Connection a=DBConnection.getAuthConnection();
                 PreparedStatement ps=a.prepareStatement("SELECT user_id FROM users_auth WHERE username = ? LIMIT 1")) {
                ps.setString(1, username);
                try (ResultSet rs=ps.executeQuery()) {
                    if (rs.next()) return rs.getLong("user_id");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }
    private void onListCourses() {
        try {
            List<Map<String,Object>> rows=adminService.listCourses();
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No courses", "Courses", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] cols={"course_id","code","title","credits"};
            DefaultTableModel tm=new DefaultTableModel(cols,0);
            for (Map<String,Object>r : rows) {
                Object[] row=new Object[cols.length];
                for (int i=0;i<cols.length;i++) row[i]=r.get(cols[i]);
                tm.addRow(row);
            }
            JTable table=new JTable(tm);
            JScrollPane sp=new JScrollPane(table);
            sp.setPreferredSize(new Dimension(800, 400));
            JOptionPane.showMessageDialog(this, sp, "Courses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onListSections() {
        try {
            List<Map<String,Object>> rows=adminService.listSections();
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No sections", "Sections", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] cols={"section_id","course_id","course_code","course_title","instructor_user_id","day_of_week","start_time","end_time","room","capacity","semester","year"};
            DefaultTableModel tm=new DefaultTableModel(cols,0);
            for (Map<String,Object> r : rows) {
                Object[] row=new Object[cols.length];
                for (int i=0;i<cols.length;i++) row[i]=r.get(cols[i]);
                tm.addRow(row);
            }
            JTable table=new JTable(tm);
            JScrollPane sp=new JScrollPane(table);
            sp.setPreferredSize(new Dimension(1000, 400));
            JOptionPane.showMessageDialog(this, sp, "Sections", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onListStudents() {
        try {
            List<Map<String,Object>> rows=adminService.listStudents();
            if (rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No students", "Students", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] cols={"user_id","student_id","username","roll_number","name"};
            DefaultTableModel tm =new DefaultTableModel(cols,0);
            for (Map<String,Object>r : rows) {
                Object[] row=new Object[cols.length];
                row[0]=r.get("user_id");
                row[1]=r.get("student_id");
                row[2]=r.get("username");
                row[3]=r.get("roll_number");
                row[4]=r.get("name");
                tm.addRow(row);
            }
            JTable table=new JTable(tm);
            JScrollPane sp=new JScrollPane(table);
            sp.setPreferredSize(new Dimension(900, 400));
            JOptionPane.showMessageDialog(this, sp, "Students", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onRegisterStudent() {
        try {
            List<Map<String,Object>> sections=adminService.listSections();
            if (sections.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No sections exist", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] secArr=new String[sections.size()];
            for (int i=0;i<sections.size();i++) {
                Map<String,Object> s=sections.get(i);
                secArr[i]=s.get("section_id") + " : " + s.get("course_code") + " - " + s.get("course_title");
            }
            String secSel=(String) JOptionPane.showInputDialog(this, "Select section:", "Register Student", JOptionPane.PLAIN_MESSAGE, null, secArr, secArr[0]);
            if (secSel==null) return;
            int sectionId=Integer.parseInt(secSel.split(":")[0].trim());
            String studentUsername=JOptionPane.showInputDialog(this, "Enter student username to register (e.g. stu1):");
            if (studentUsername==null || studentUsername.trim().isEmpty()) return;
            boolean ok=adminService.registerStudentToSectionByUsername(sectionId, studentUsername.trim());
            JOptionPane.showMessageDialog(this, ok ? "Registered" : "Register failed (maybe already registered)", ok ? "Success" : "Error", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    //these are my  helper to show this frame
    public static void showForCurrentUser() {
        SwingUtilities.invokeLater(() -> {
            AdminDashboard d=new AdminDashboard();
            d.setVisible(true);
        });
    }
}
