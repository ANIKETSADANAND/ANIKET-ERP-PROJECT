package edu.univ.erp.ui;
import edu.univ.erp.service.AuthService;
import edu.univ.erp.auth.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
//LoginFrame: shows a simple username/password dialog and routes to dashboards after successful login.
 //Usage: LoginFrame.showLogin();
public final class LoginFrame extends JDialog {
    private final JTextField usernameField=new JTextField(20);
    private final JPasswordField passwordField=new JPasswordField(20);
    private final JButton loginBtn=new JButton("Login");
    private final JButton cancelBtn=new JButton("Cancel");
    private LoginFrame(Window owner) {
        super(owner, "ERP - Login", ModalityType.APPLICATION_MODAL);
        initUI();
    }
    private void initUI() {
        JPanel p=new JPanel(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();
        c.insets=new Insets(6,6,6,6);
        c.anchor=GridBagConstraints.EAST;
        c.gridx=0;c.gridy=0;p.add(new JLabel("Username:"), c);
        c.gridx=1;c.anchor=GridBagConstraints.WEST; p.add(usernameField, c);
        c.gridx=0;c.gridy=1;c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Password:"), c);
        c.gridx=1;c.anchor=GridBagConstraints.WEST; p.add(passwordField, c);
        JPanel btns=new JPanel();
        btns.add(loginBtn);
        btns.add(cancelBtn);
        loginBtn.addActionListener(this::onLogin);
        cancelBtn.addActionListener(e -> {
            setVisible(false);
            dispose();
        });
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(btns, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }
    private void onLogin(ActionEvent e) {
        String u=usernameField.getText();
        String pw=new String(passwordField.getPassword());
        if (u==null || u.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username", "Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pw==null || pw.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter password", "Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        // disable UI while trying
        loginBtn.setEnabled(false);
        cancelBtn.setEnabled(false);
        // perform login on background thread to avoid UI freeze
        SwingWorker<Boolean, Void> worker=new SwingWorker<>() {
            Exception failure=null;
            @Override
            protected Boolean doInBackground() {
                try {
                    boolean ok=AuthService.login(u.trim(), pw);
                    System.out.println("AuthService.login returned: " + ok);
                    return ok;
                } catch (Exception ex) {
                    failure=ex;
                    ex.printStackTrace();
                    return false;
                }
            }
            @Override
            protected void done() {
                loginBtn.setEnabled(true);
                cancelBtn.setEnabled(true);
                try {
                    boolean ok=get();
                    if (!ok) {
                        String msg=(failure!=null) ? ("Login failed: " + failure.getMessage()) : "Login failed — check username/password";
                        JOptionPane.showMessageDialog(LoginFrame.this, msg, "Auth failed", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    // success: get role and open corresponding dashboard
                    String role=AuthService.getCurrentRole();
                    User current=AuthService.getCurrentUser();
                    System.out.println("Login success. user="+(current==null?"<null>":current.getUsername())+" role="+role);
                    // close the login dialog
                    setVisible(false);
                    dispose();
                    // Open dashboard on EDT
                    SwingUtilities.invokeLater(() -> openDashboardForRole(role));
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(LoginFrame.this,"Unexpected error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    private void openDashboardForRole(String role) {
        if (role==null) {
            JOptionPane.showMessageDialog(null, "Logged in but role is null. Contact admin.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String r=role.trim().toUpperCase();
        JFrame frame;
        switch (r) {
            case "ADMIN":
                frame=new AdminDashboard();
                break;
            case "INSTRUCTOR":
            case "TEACHER": // optional alias
                frame=new InstructorDashboard();
                break;
            case "STUDENT":
                frame=new StudentDashboard();
                break;
            default:
                JOptionPane.showMessageDialog(null,"Unrecognized role: " + role, "Error",JOptionPane.ERROR_MESSAGE);
                return;
        }
        frame.setVisible(true);
    }
    //Convenience static helper to show the login dialog on the EDT
    public static void showLogin() {
        SwingUtilities.invokeLater(() -> {
            LoginFrame lf=new LoginFrame(null);
            lf.setVisible(true);
        });
    }
}
