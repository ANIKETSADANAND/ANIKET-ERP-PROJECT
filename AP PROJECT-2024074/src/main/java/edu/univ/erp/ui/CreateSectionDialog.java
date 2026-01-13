package edu.univ.erp.ui;
import javax.swing.*;
import java.awt.*;
import java.sql.Time;
//so the couse section dialogue file id used for:
//A form used by the Admin or Instructor to create/edit class sections.
//Takes course ID, instructor ID, timings, room, and capacity → calls createSection().
//Ensures each section is linked to a course and instructor with validation.
//Minimal dialog for creating a section. Expects user to fill courseId and optionally instructor user id.
 //Times are entered as HH:MM (24-hour).
public class CreateSectionDialog extends JDialog {
    private boolean ok=false;
    private final JSpinner courseIdSpinner=new JSpinner(new SpinnerNumberModel(1, 1, Integer.MAX_VALUE, 1));
    private final JTextField instructorIdField =new JTextField(6);
    private final JTextField dayOfWeekField=new JTextField(12);
    private final JTextField startTimeField=new JTextField("09:00", 6);
    private final JTextField endTimeField=new JTextField("10:30", 6);
    private final JTextField roomField=new JTextField(8);
    private final JSpinner capacitySpinner=new JSpinner(new SpinnerNumberModel(30, 1, 1000, 1));
    private final JTextField semesterField=new JTextField("Fall", 8);
    private final JSpinner yearSpinner=new JSpinner(new SpinnerNumberModel(2025, 2000, 2100, 1));
    public CreateSectionDialog(Window owner) {
        super(owner, "Create Section", ModalityType.APPLICATION_MODAL);
        init();
    }
    private void init() {
        JPanel p=new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets=new Insets(6,6,6,6);
        c.anchor=GridBagConstraints.EAST;
        int row=0;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Course ID:"), c);
        c.gridx=1;p.add(courseIdSpinner, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Instructor user_id (optional):"), c);
        c.gridx=1;p.add(instructorIdField, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Day (e.g. Mon/Wed):"), c);
        c.gridx=1;p.add(dayOfWeekField, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Start (HH:MM):"), c);
        c.gridx=1;p.add(startTimeField, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("End (HH:MM):"), c);
        c.gridx=1;p.add(endTimeField, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Room:"), c);
        c.gridx=1;p.add(roomField, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Capacity:"), c);
        c.gridx=1;p.add(capacitySpinner, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Semester:"), c);
        c.gridx=1;p.add(semesterField, c); row++;
        c.gridx=0;c.gridy=row; p.add(new JLabel("Year:"), c);
        c.gridx=1;p.add(yearSpinner, c); row++;
        JPanel buttons=new JPanel();
        JButton okBtn=new JButton("Create");
        JButton cancelBtn=new JButton("Cancel");
        buttons.add(okBtn); buttons.add(cancelBtn);
        okBtn.addActionListener(e -> {
            // basic validation for times
            if (startTimeField.getText().trim().isEmpty() || endTimeField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter start and end times", "Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            ok=true; setVisible(false); dispose();
        });
        cancelBtn.addActionListener(e -> { ok=false; setVisible(false); dispose(); });
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(new JScrollPane(p), BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(getOwner());
    }
    public boolean isOk() { return ok; }
    public int getCourseId() { return (Integer) courseIdSpinner.getValue(); }
    public Integer getInstructorIdOrNull() {
        String t=instructorIdField.getText().trim();
        if (t.isEmpty()) return null;
        try { return Integer.parseInt(t); } catch (NumberFormatException n) { return null; }
    }
    public String getDayOfWeek() { return dayOfWeekField.getText().trim(); }
    public Time getStartTime() { return parseTime(startTimeField.getText().trim()); }
    public Time getEndTime() { return parseTime(endTimeField.getText().trim()); }
    public String getRoom() { return roomField.getText().trim(); }
    public int getCapacity() { return (Integer) capacitySpinner.getValue(); }
    public String getSemester() { return semesterField.getText().trim(); }
    public int getYear() { return (Integer) yearSpinner.getValue(); }
    private Time parseTime(String s) {
        try {
            String[] parts=s.split(":");
            int hh=Integer.parseInt(parts[0]);
            int mm=Integer.parseInt(parts[1]);
            return new Time(hh, mm, 0);
        } catch (Exception e) {
            // fallback
            return new Time(9,0,0);
        }
    }
}
