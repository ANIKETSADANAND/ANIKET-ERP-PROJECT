package edu.univ.erp.ui;
import javax.swing.*;
import java.awt.*;
//so the course dialog fike is used for: 
// A pop-up form that lets the Admin create or edit a course.
//Collects course code, title, and credits → calls AdminService.createCourse().
//Helps maintain the course catalog without writing SQL manually.
public class CreateCourseDialog extends JDialog {
    private boolean ok=false;
    private final JTextField code=new JTextField(10);
    private final JTextField title=new JTextField(30);
    private final JSpinner credits=new JSpinner(new SpinnerNumberModel(4, 1, 10, 1));
    public CreateCourseDialog(Window owner) {
        super(owner, "Create Course", ModalityType.APPLICATION_MODAL);
        init();
    }
    private void init() {
        JPanel p=new JPanel(new GridBagLayout());
        GridBagConstraints c=new GridBagConstraints();
        c.insets=new Insets(8,8,8,8);
        c.anchor=GridBagConstraints.EAST;
        c.gridx=0; c.gridy=0; p.add(new JLabel("Code:"), c);
        c.gridx=1; c.anchor=GridBagConstraints.WEST; p.add(code, c);
        c.gridx=0; c.gridy=1; c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Title:"), c);
        c.gridx=1; c.anchor=GridBagConstraints.WEST; p.add(title, c);
        c.gridx=0; c.gridy=2; c.anchor=GridBagConstraints.EAST; p.add(new JLabel("Credits:"), c);
        c.gridx=1; c.anchor=GridBagConstraints.WEST; p.add(credits, c);
        JPanel buttons=new JPanel();
        JButton okBtn=new JButton("Create");
        JButton cancelBtn=new JButton("Cancel");
        buttons.add(okBtn); buttons.add(cancelBtn);
        okBtn.addActionListener(e -> {
            if (code.getText().trim().isEmpty() || title.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter code and title", "Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ok=true;
            setVisible(false);
            dispose();
        });
        cancelBtn.addActionListener(e -> {
            ok=false; setVisible(false); dispose();
        });
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }
    public boolean isOk() { return ok; }
    public String getCode() { return code.getText().trim(); }
    public String getTitle() { return title.getText().trim(); }
    public int getCredits() { return (Integer) credits.getValue(); }
}
