package edu.univ.erp.ui;
import edu.univ.erp.auth.User;
import edu.univ.erp.service.AuthService;
import edu.univ.erp.service.InstructorService;
import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
//this is my instructor dashboard 
public class InstructorDashboard extends JFrame {
    public InstructorDashboard() {
        super("Instructor Dashboard");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        init();
    }
private void init() {
    User u=AuthService.getCurrentUser();
    String uname=(u==null) ? "unknown" : u.getUsername();
    JLabel header=new JLabel("Logged in as: " + uname + " (INSTRUCTOR)");
    header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
    header.setHorizontalAlignment(SwingConstants.RIGHT);
    // TOP PANEL (Title bar + Logged-in header)
    JPanel topPanel=new JPanel(new BorderLayout());
    topPanel.add(buildTitleBar(), BorderLayout.CENTER);
    topPanel.add(header, BorderLayout.SOUTH);
    // LEFT CONTROL PANEL
    JPanel controls=new JPanel(new GridLayout(0,1,8,8));
    controls.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
    JButton listAvailableBtn=new JButton("List All Sections");
    JButton mySectionsBtn=new JButton("My Sections");
    JButton viewEnrollmentBtn=new JButton("View Enrollments");
    JButton enterScoresBtn=new JButton("Enter Scores");
    JButton computeBtn=new JButton("Compute Final Grades");
    JButton statsBtn=new JButton("View Simple Stats");
    JButton logoutBtn=new JButton("Logout");
    controls.add(listAvailableBtn);
    controls.add(mySectionsBtn);
    controls.add(viewEnrollmentBtn);
    controls.add(enterScoresBtn);
    controls.add(computeBtn);
    controls.add(statsBtn);
    controls.add(logoutBtn);
    listAvailableBtn.addActionListener(e -> onListAvailable());
    mySectionsBtn.addActionListener(e -> onMySections());
    viewEnrollmentBtn.addActionListener(e -> onViewEnrollments());
    enterScoresBtn.addActionListener(e -> onEnterScores());
    computeBtn.addActionListener(e -> onComputeGrades());
    statsBtn.addActionListener(e -> onViewStats());
    logoutBtn.addActionListener(e -> {
        AuthService.logout();
        dispose();
        try { LoginFrame.showLogin(); } catch (Throwable t) { System.exit(0); }
    });
    // LAYOUT
    getContentPane().setLayout(new BorderLayout());
    getContentPane().add(topPanel, BorderLayout.NORTH);
    getContentPane().add(controls, BorderLayout.WEST);
    validate();
    revalidate();
    repaint();
}
private JPanel buildTitleBar() {
    JPanel p=new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
    p.setBackground(Color.WHITE);
    // LEFT: IIITD LOGO
    JLabel logoLabel=new JLabel();
    try {
        ImageIcon icon=new ImageIcon(getClass().getClassLoader().getResource("iiitd-logo.jpg"));
        Image img=icon.getImage();
        Image scaled=img.getScaledInstance(70, 70, Image.SCALE_SMOOTH);
        logoLabel.setIcon(new ImageIcon(scaled));
    } catch (Exception e) {
        logoLabel.setText("IIITD");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 20));
    }
    // RIGHT: TITLE + SUBTITLE
    JLabel title=new JLabel("ANIKET SADANAND & DIKSHANT — IIITD ERP SYSTEM", SwingConstants.CENTER);
    title.setFont(new Font("Arial", Font.BOLD, 20));
    JLabel subtitle=new JLabel("Instructor Dashboard", SwingConstants.CENTER);
    subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
    subtitle.setBorder(BorderFactory.createEmptyBorder(4,0,0,0));
    JPanel textPanel=new JPanel(new BorderLayout());
    textPanel.setOpaque(false);
    textPanel.add(title,BorderLayout.CENTER);
    textPanel.add(subtitle,BorderLayout.SOUTH);
    p.add(logoLabel,BorderLayout.WEST);
    p.add(textPanel,BorderLayout.CENTER);
    return p;
}
    // robust extraction from AuthService.getCurrentUser()
    private Integer getCurrentUserId() {
        Object u=AuthService.getCurrentUser();
        if (u==null) return null;
        // try common methods
        String[] candidates=new String[] {"getId","getUserId","getUser_id","getUID","getUid"};
        for (String name : candidates) {
            try {
                Method m=u.getClass().getMethod(name);
                Object val=m.invoke(u);
                if (val instanceof Number) return ((Number) val).intValue();
            } catch (Throwable ignored) {}
        }
        // fallback: any method with 'id' in name
        for (Method m:u.getClass().getMethods()) {
            try {
                if (m.getName().toLowerCase().contains("id") && m.getParameterCount()==0) {
                    Object val=m.invoke(u);
                    if (val instanceof Number) return ((Number) val).intValue();
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }
    private void onListAvailable() {
        try {
            List<Map<String,Object>> rows=InstructorService.listAvailableSections();
            showLargeText("Available Sections", rowsToText(rows));
        } catch (Exception ex) { showError(ex); }
    }
    private void onMySections() {
        Integer uid=getCurrentUserId();
        if (uid==null) { JOptionPane.showMessageDialog(this, "Not logged in or cannot resolve user id.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        try {
            List<Map<String,Object>> rows=InstructorService.listMySections(uid);
            showLargeText("My Sections", rowsToText(rows));
        } catch (Exception ex) { showError(ex); }
    }
    private void onViewEnrollments() {
        String sid=JOptionPane.showInputDialog(this, "Enter section_id:");
        if (sid==null || sid.trim().isEmpty()) return;
        try {
            int sectionId=Integer.parseInt(sid.trim());
            List<Map<String,Object>> rows=InstructorService.listEnrolledStudents(sectionId);
            showLargeText("Enrollments for section "+sectionId,rowsToText(rows));
        } catch (NumberFormatException nfe) { JOptionPane.showMessageDialog(this, "Invalid section id", "Input error", JOptionPane.ERROR_MESSAGE); }
        catch (Exception ex) { showError(ex); }
    }
 private void onEnterScores() {
    String sec = JOptionPane.showInputDialog(this, "Enter section_id to enter scores for:");
    if (sec == null || sec.trim().isEmpty()) return;
    int sectionId;
    try { sectionId = Integer.parseInt(sec.trim()); } catch (NumberFormatException nfe) {
        JOptionPane.showMessageDialog(this, "Invalid section id", "Error", JOptionPane.ERROR_MESSAGE); return;
    }

    String hint = "Enter scores comma-separated. Key may be username, user_id, roll_number or student_id.\nExamples:\nstu1:85, stu2:78\n2023CS001:92\n39:91";
    String input = JOptionPane.showInputDialog(this, hint);
    if (input == null || input.trim().isEmpty()) return;

    try {
        boolean ok = edu.univ.erp.service.InstructorService.enterScoresFlexible(sectionId, input.trim());
        if (ok) JOptionPane.showMessageDialog(this, "Scores saved (or updated).", "Success", JOptionPane.INFORMATION_MESSAGE);
        else JOptionPane.showMessageDialog(this, "No valid tokens resolved; check console for details.", "Partial", JOptionPane.WARNING_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error saving scores: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void onComputeGrades() {
    String sec=JOptionPane.showInputDialog(this, "Enter section_id to compute final grades for:");
    if (sec==null || sec.trim().isEmpty()) return;
    int sid;
    try { sid=Integer.parseInt(sec.trim()); } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid section id", "Error", JOptionPane.ERROR_MESSAGE); return; }
    // run compute in background so UI stays responsive
    SwingWorker<Integer, Void> worker = new SwingWorker<>() {
        @Override
        protected Integer doInBackground() throws Exception {
            // call service
            return edu.univ.erp.service.InstructorService.computeFinalGrades(sid);
        }
        @Override
        protected void done() {
            try {
                int processed=get(); // number of grades computed
                if (processed==0) {
                    // attractive "in progress" UI
                    // show an indeterminate progress dialog for short time
                    final JDialog dlg=new JDialog((Frame) SwingUtilities.getWindowAncestor(InstructorDashboard.this), "Publishing Grades", true);
                    JPanel p=new JPanel(new BorderLayout(10,10));
                    p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
                    JLabel lbl=new JLabel("<html><b>Grades are currently in progress.</b><br/>Instructors haven't entered numeric scores for this section yet.<br/>We'll notify students when final grades are available.</html>");
                    JProgressBar bar=new JProgressBar();
                    bar.setIndeterminate(true);
                    p.add(lbl, BorderLayout.NORTH);
                    p.add(bar, BorderLayout.CENTER);
                    dlg.getContentPane().add(p);
                    dlg.pack();
                    dlg.setLocationRelativeTo(InstructorDashboard.this);
                    // show dialog in a separate worker that closes after a short delay
                    new Thread(() -> {
                        try {
                            dlg.setVisible(true); // blocks until dispose()
                        } catch (Throwable ignored) {}
                    }).start();
                    // close after 1500ms and show final message
                    new Thread(() -> {
                        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                        SwingUtilities.invokeLater(() -> {
                            dlg.dispose();
                            JOptionPane.showMessageDialog(InstructorDashboard.this,
                                "Grades marked as IN_PROGRESS. Students will see a message that final grades are pending entry.",
                                "Grades In Progress", JOptionPane.INFORMATION_MESSAGE);
                        });
                    }).start();

                } else {
                    JOptionPane.showMessageDialog(InstructorDashboard.this, "Final grades computed for " + processed + " students.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(InstructorDashboard.this, "Error computing grades: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    };
    // show a brief "computing..." dialog while background worker runs
    final JDialog progress=new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Computing", true);
    JPanel panel=new JPanel(new BorderLayout(8,8));
    panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
    panel.add(new JLabel("Computing final grades..."), BorderLayout.NORTH);
    JProgressBar pb=new JProgressBar();
    pb.setIndeterminate(true);
    panel.add(pb, BorderLayout.CENTER);
    progress.getContentPane().add(panel);
    progress.pack();
    progress.setLocationRelativeTo(this);
    worker.execute();
    // show the progress dialog until the worker completes (non-blocking)
    new Thread(() -> {
        while (!worker.isDone()) {
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        }
        SwingUtilities.invokeLater(() -> {
            if (progress.isVisible()) progress.dispose();
        });
    }).start();
    progress.setVisible(true);
}
    private void onViewStats() {
        String s=JOptionPane.showInputDialog(this, "Enter section_id to view stats:");
        if (s==null || s.trim().isEmpty()) return;
        try {
            int sid=Integer.parseInt(s.trim());
            Map<String,Object> stats=InstructorService.viewSimpleStats(sid);
            showLargeText("Stats for " + sid,mapToText(stats));
        } catch (Exception ex) { showError(ex); }
    }
    private void showLargeText(String title, String text) {
        JTextArea ta=new JTextArea(text, 24, 80);
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta),title,JOptionPane.INFORMATION_MESSAGE);
    }
    private String rowsToText(List<Map<String,Object>> rows) {
        if (rows==null || rows.isEmpty()) return "No records.";
        StringBuilder sb=new StringBuilder();
        for (Map<String,Object>r : rows) {
            sb.append(r.toString()).append("\n");
        }
        return sb.toString();
    }
    private String mapToText(Map<String,Object>m) {
        if (m==null || m.isEmpty()) return "No data.";
        StringBuilder sb=new StringBuilder();
        for (Map.Entry<String,Object> e : m.entrySet()) sb.append(e.getKey()).append(" : ").append(e.getValue()).append("\n");
        return sb.toString();
    }
    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    public static void showForCurrentUser() {
        SwingUtilities.invokeLater(() -> {
            InstructorDashboard f=new InstructorDashboard();
            f.setVisible(true);
        });
    }
}
