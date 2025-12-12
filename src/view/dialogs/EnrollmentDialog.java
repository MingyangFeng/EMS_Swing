package view.dialogs;

import model.Section;
import model.Student;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EnrollmentDialog extends JDialog {
    private final JComboBox<Student> cbStudent = new JComboBox<>();
    private final JComboBox<Section> cbClass   = new JComboBox<>();
    private boolean enroll;   // true = Enroll, false = Unenroll
    private boolean ok;

    public EnrollmentDialog(Frame owner, List<Student> students, List<Section> classes) {
        super(owner, "Manage Enrollment", true);
        setLayout(new BorderLayout(8,8));

        students.forEach(cbStudent::addItem);
        classes.forEach(cbClass::addItem);

        JPanel form = new JPanel(new GridLayout(2,2,8,8));
        form.add(new JLabel("Student:")); form.add(cbStudent);
        form.add(new JLabel("Class:"));   form.add(cbClass);
        add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEnroll = new JButton("Enroll");
        JButton btnUnenroll = new JButton("Unenroll");
        JButton btnCancel = new JButton("Cancel");
        south.add(btnEnroll); south.add(btnUnenroll); south.add(btnCancel);
        add(south, BorderLayout.SOUTH);

        btnEnroll.addActionListener(e -> { enroll = true; ok = true; dispose(); });
        btnUnenroll.addActionListener(e -> { enroll = false; ok = true; dispose(); });
        btnCancel.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isOk(){ return ok; }
    public boolean isEnroll(){ return enroll; }
    public Student getStudent(){ return (Student) cbStudent.getSelectedItem(); }
    public Section getClazz(){ return (Section) cbClass.getSelectedItem(); }
}
