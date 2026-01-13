package edu.univ.erp.ui;
import javax.swing.*;
import java.awt.*;
//so the course used dialogue file is used for:
//A pop-up window used by the Admin to create new users (Admin, Instructor, Student).
//It collects username, role, and initial password → sends them to AuthService + ERP DB.
//Ensures new users are added to both Auth DB and ERP DB correctly.
public class CreateUserDialog extends JDialog {
    private boolean ok=false;
    private final JTextField username=new JTextField(20);
    private final JPasswordField password=new JPasswordField(20);
    private final JComboBox<String> roleBox=new JComboBox<>(new String[] {"ADMIN", "INSTRUCTOR", "STUDENT"});
    public CreateUserDialog(Window owner) {
        super(owner, "Create User", ModalityType.APPLICATION_MODAL);
        init();
    }
    private void init() {
        JPanel p=new JPanel(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();
        c.insets=new Insets(8,8,8,8);
        c.anchor=GridBagConstraints.EAST;
        c.gridx=0;c.gridy=0; p.add(new JLabel("Username:"), c);
        c.gridx=1;c.anchor=GridBagConstraints.WEST; p.add(username, c);
        c.gridx=0;c.gridy=1;c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Password:"), c);
        c.gridx=1;c.anchor=GridBagConstraints.WEST; p.add(password, c);
        c.gridx=0;c.gridy=2;c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Role:"), c);
        c.gridx=1;c.anchor=GridBagConstraints.WEST; p.add(roleBox, c);
        JPanel buttons=new JPanel();
        JButton okBtn=new JButton("Create");
        JButton cancelBtn=new JButton("Cancel");
        buttons.add(okBtn); buttons.add(cancelBtn);
        okBtn.addActionListener(e -> {
            if (username.getText().trim().isEmpty() || password.getPassword().length==0) {
                JOptionPane.showMessageDialog(this, "Enter username and password", "Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ok=true;
            setVisible(false);
            dispose();
        });
        cancelBtn.addActionListener(e -> {
            ok=false;
            setVisible(false);
            dispose();
        });
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }
    public boolean isOk() { return ok; }
    public String getUsername() { return username.getText().trim(); }
    public String getPassword() { return new String(password.getPassword()); }
    public String getRole() { return (String) roleBox.getSelectedItem(); }
}
