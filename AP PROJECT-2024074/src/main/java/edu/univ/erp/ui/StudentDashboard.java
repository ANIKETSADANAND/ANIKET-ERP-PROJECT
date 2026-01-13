package edu.univ.erp.ui;

import edu.univ.erp.auth.User;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.service.AuthService; // <-- adjust import path if your AuthService is elsewhere

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
 // Student dashboard UI (improved).
//- Uses StudentService instance wrappers:
//register(int authUserId, int sectionId)
//drop(int authUserId, int sectionId)
//listAvailableSectionsInstance()
//listMyEnrollmentsByAuthUserInstance(long authUserId)
// listGradesByAuthUserInstance(long authUserId)
// generateTranscript(int authUserId)
//- Tries to obtain the auth user id robustly from User object (getId() or getUserId()).
public class StudentDashboard extends JFrame {
    private final StudentService studentService=new StudentService();
    private final JLabel header;
    private final long authUserId;
    private final String authUsername;
    public StudentDashboard() {
        super("Student Dashboard");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 540);
        setLocationRelativeTo(null);
        // get logged-in user safely
        User cur=AuthService.getCurrentUser();
        long uid=-1;
        String uname="unknown";
        if (cur!=null) {
            uname=safeGetUsername(cur);
            uid=safeGetUserId(cur);
        }
        this.authUserId=uid;
        this.authUsername=uname;
        header=new JLabel("Logged in as: " + authUsername + " (STUDENT)");
        header.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        initUI();
    }private void initUI() {
    setLayout(new BorderLayout());
    // Title Bar with logo
    add(buildTitleBar("STUDENT DASHBOARD"), BorderLayout.NORTH);
    // Logged in header
    JPanel headerPanel=new JPanel(new BorderLayout());
    headerPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
    headerPanel.add(header, BorderLayout.CENTER);
    add(headerPanel, BorderLayout.SOUTH);
    // Buttons
    JPanel controls=new JPanel(new GridLayout(0, 1, 10, 10));
    controls.setBorder(BorderFactory.createEmptyBorder(20, 80, 20, 80));
    JButton btnListSections=new JButton("List Available Sections (in-app)");
    JButton btnRegister=new JButton("Register to Section by ID");
    JButton btnDrop=new JButton("Drop Section by ID");
    JButton btnMyEnrollments=new JButton("View My Enrollments");
    JButton btnViewGrades=new JButton("View Grades");
    JButton btnDownloadTranscript=new JButton("Download Transcript (CSV)");
    JButton btnLogout=new JButton("Logout");
    controls.add(btnListSections);
    controls.add(btnRegister);
    controls.add(btnDrop);
    controls.add(btnMyEnrollments);
    controls.add(btnViewGrades);
    controls.add(btnDownloadTranscript);
    controls.add(btnLogout);
    // Action listeners
    btnListSections.addActionListener(this::onListSections);
    btnRegister.addActionListener(this::onRegister);
    btnDrop.addActionListener(this::onDrop);
    btnMyEnrollments.addActionListener(this::onMyEnrollments);
    btnViewGrades.addActionListener(this::onViewGrades);
    btnDownloadTranscript.addActionListener(this::onDownloadTranscript);
    btnLogout.addActionListener(e -> {
        AuthService.logout();
        dispose();
        try { LoginFrame.showLogin(); } catch (Throwable t) { System.exit(0); }
    });
    add(controls, BorderLayout.CENTER);
}
private JPanel buildTitleBar(String headline) {
    JPanel bar=new JPanel(new BorderLayout(10, 10));
    bar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    bar.setBackground(Color.WHITE);
    //this is for the logo and title 
    JLabel logo=new JLabel();
    try {
        java.net.URL imgURL=getClass().getResource("/images/iiitd_logo.png");
        if (imgURL!=null) {
            ImageIcon icon=new ImageIcon(imgURL);
            Image img=icon.getImage();
            Image scaled=img.getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(scaled));
        } else {
            // fallback text if file is missing
            logo.setText("IIITD");
            logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        }
    } catch (Exception e) {
        logo.setText("IIITD");
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
    }
    //Title text using simple HTML
    String html=
        "<html><center>"
        + "<div style='font-size:18px; font-weight:bold; color:#0B3D91;'>"
        + headline
        + "</div>"
        + "<div style='font-size:11px; color:#444;'>"
        + "Aniket Sadanand &amp; Dikshant — IIITD ERP System"
        + "</div>"
        + "</center></html>";
    JLabel title=new JLabel(html, SwingConstants.CENTER);
    title.setOpaque(false);
    bar.add(logo, BorderLayout.WEST);
    bar.add(title, BorderLayout.CENTER);
    return bar;
}
    // helpers to safely read User methods
    private static long safeGetUserId(User u) {
        try { return (long) invokeNoArgGetter(u, "getId"); }
        catch (Throwable ignored) {}
        try { return (long) invokeNoArgGetter(u, "getUserId"); }
        catch (Throwable ignored) {}
        // fallback try int return
        try { Object o=invokeNoArgGetterObject(u, "getId"); if (o instanceof Number) return ((Number)o).longValue(); }
        catch (Throwable ignored) {}
        try { Object o=invokeNoArgGetterObject(u, "getUserId"); if (o instanceof Number) return ((Number)o).longValue(); }
        catch (Throwable ignored) {}
        return -1;
    }
    private static String safeGetUsername(User u) {
        try { Object o=invokeNoArgGetterObject(u, "getUsername"); if (o != null) return o.toString(); }
        catch (Throwable ignored) {}
        try { Object o=invokeNoArgGetterObject(u, "getName"); if (o != null) return o.toString(); }
        catch (Throwable ignored) {}
        return "unknown";
    }
    private static Object invokeNoArgGetterObject(Object obj, String methodName) throws Exception {
        try {
            java.lang.reflect.Method m=obj.getClass().getMethod(methodName);
            return m.invoke(obj);
        } catch (NoSuchMethodException nm) {
            return null;
        }
    }
    private static long invokeNoArgGetter(Object obj, String methodName) throws Exception {
        Object res=invokeNoArgGetterObject(obj, methodName);
        if (res==null) throw new IllegalStateException("no method");
        if (res instanceof Number) return ((Number)res).longValue();
        return Long.parseLong(res.toString());
    }
    //action handlers 
    private void onListSections(ActionEvent ev) {
        try {
            List<Map<String,Object>> rows=studentService.listAvailableSectionsInstance();
            if (rows==null || rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No sections found.", "Available Sections", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // build table model
            String[] cols={"section_id","course_code","course_title","day_of_week","start_time","end_time","room","capacity","semester","year"};
            DefaultTableModel tm=new DefaultTableModel(cols, 0);
            for (Map<String,Object> r : rows) {
                Object[] row=new Object[cols.length];
                for (int i=0;i<cols.length;i++) row[i]=r.get(cols[i]);
                tm.addRow(row);
            }
            JTable table=new JTable(tm);
            table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
            JScrollPane sp=new JScrollPane(table);
            sp.setPreferredSize(new Dimension(800, 350));
            JOptionPane.showMessageDialog(this, sp, "Available Sections", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onRegister(ActionEvent ev) {
        if (authUserId<=0) { JOptionPane.showMessageDialog(this,"Not logged in","Error",JOptionPane.ERROR_MESSAGE); return; }
        String s=JOptionPane.showInputDialog(this, "Enter section_id to register:");
        if (s==null) return;
        try {
            int sectionId=Integer.parseInt(s.trim());
            boolean ok=studentService.register((int)authUserId, sectionId);
            JOptionPane.showMessageDialog(this, ok ? "Registered successfully" : "Registration failed (maybe already registered or DB missing).",
                    "Result", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this,"Invalid section id","Input error",JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onDrop(ActionEvent ev) {
        if (authUserId<=0) { JOptionPane.showMessageDialog(this,"Not logged in","Error",JOptionPane.ERROR_MESSAGE); return; }
        String s=JOptionPane.showInputDialog(this, "Enter section_id to drop:");
        if (s==null) return;
        try {
            int sectionId=Integer.parseInt(s.trim());
            boolean ok=studentService.drop((int)authUserId, sectionId);
            JOptionPane.showMessageDialog(this, ok ? "Dropped successfully" : "Drop failed (not registered or DB issue).",
                    "Result", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this,"Invalid section id","Input error",JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onMyEnrollments(ActionEvent ev) {
        if (authUserId<=0) { JOptionPane.showMessageDialog(this,"Not logged in","Error",JOptionPane.ERROR_MESSAGE); return; }
        try {
            List<Map<String,Object>> rows=studentService.listMyEnrollmentsByAuthUserInstance(authUserId);
            if (rows==null || rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "You have no enrollments (or the registrations table/columns may be missing).",
                        "My Enrollments", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String[] cols={"registration_id","section_id","course_code","course_title","day_of_week","start_time","registered_at"};
            DefaultTableModel tm=new DefaultTableModel(cols, 0);
            for (Map<String,Object>r : rows) {
                Object[] row=new Object[cols.length];
                for (int i=0;i<cols.length;i++) row[i] = r.get(cols[i]);
                tm.addRow(row);
            }
            JTable table=new JTable(tm);
            JScrollPane sp=new JScrollPane(table);
            sp.setPreferredSize(new Dimension(800, 350));
            JOptionPane.showMessageDialog(this, sp, "My Enrollments", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage() + "\nIf it says 'unknown column' check your DB schema (registrations columns).",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void onViewGrades(ActionEvent e) {
    String html=
        "<html><body style='font-family:sans-serif; font-size:12px;'>"
        + "<h3>Grade Mapping Table</h3>"
        + "<table border='1' cellpadding='6' cellspacing='0'>"
        + "<tr><th>Score Range</th><th>Grade</th></tr>"
        + "<tr><td>&gt;= 85</td><td>A</td></tr>"
        + "<tr><td>70 — 84.99</td><td>B</td></tr>"
        + "<tr><td>55 — 69.99</td><td>C</td></tr>"
        + "<tr><td>40 — 54.99</td><td>D</td></tr>"
        + "<tr><td>&lt; 40</td><td>F</td></tr>"
        + "</table>"
        + "<br><i>This table explains the final grade boundaries used by ANIKET SADANAND'S AND DIKSHANT'S IIITD ERP.</i>"
        + "</body></html>";
    JLabel label = new JLabel(html);
    label.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
    JOptionPane.showMessageDialog(
        this,
        label,
        "Grade Mapping",
        JOptionPane.INFORMATION_MESSAGE
    );
}
 private void onDownloadTranscript(ActionEvent ev) {
        if (authUserId<=0) { JOptionPane.showMessageDialog(this,"Not logged in","Error",JOptionPane.ERROR_MESSAGE); return; }
        try {
            String csv=studentService.generateTranscript((int)authUserId);
            if (csv==null || csv.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Transcript generation returned empty.", "Transcript", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if ("NO_GRADES_TABLE".equals(csv)) {
                JOptionPane.showMessageDialog(this, "Grades table not found in DB. Cannot generate transcript.", "Transcript", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if ("NO_GRADES_FOUND".equals(csv)) {
                JOptionPane.showMessageDialog(this, "No grades present for current user.", "Transcript", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // ask user where to save
            JFileChooser fc=new JFileChooser();
            fc.setDialogTitle("Save transcript as CSV");
            fc.setSelectedFile(new File("transcript_" + authUsername + ".csv"));
            int rv=fc.showSaveDialog(this);
            if (rv!=JFileChooser.APPROVE_OPTION) return;
            File out=fc.getSelectedFile();
            try (FileWriter fw=new FileWriter(out, StandardCharsets.UTF_8)) {
                fw.write(csv);
            }
            JOptionPane.showMessageDialog(this, "Transcript saved to: " + out.getAbsolutePath(), "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error writing transcript: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    //small helpers
    private static String escapeForHtml(String s) {
        if (s==null) return "";
        StringBuilder out=new StringBuilder(Math.max(16, s.length()));
        for (char c : s.toCharArray()) {
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }
    // truncate to length with ellipsis
    private static String truncate(String s, int max) {
        if (s==null) return "";
        if (s.length()<=max) return s;
        return s.substring(0,max-3) + "...";
    }
    //these are my helper to show this frame
    public static void showForCurrentUser() {
        SwingUtilities.invokeLater(() -> {
            StudentDashboard d=new StudentDashboard();
            d.setVisible(true);
        });
    }
}
