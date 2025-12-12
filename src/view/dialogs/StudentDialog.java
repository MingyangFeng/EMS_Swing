package view.dialogs;

import javax.swing.*;
import java.awt.*;

public class StudentDialog extends JDialog {
    private final JTextField tfFirst = new JTextField(18);
    private final JTextField tfLast  = new JTextField(18);
    private boolean ok;

    public StudentDialog(Frame owner, String title) {
        super(owner, title, true);
        setLayout(new BorderLayout(8,8));

        JPanel form = new JPanel(new GridLayout(2,2,8,8));
        form.add(new JLabel("First name:")); form.add(tfFirst);
        form.add(new JLabel("Last name:"));  form.add(tfLast);
        add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("OK");
        JButton btnCancel = new JButton("Cancel");
        south.add(btnOk); south.add(btnCancel);
        add(south, BorderLayout.SOUTH);

        btnOk.addActionListener(e -> { ok = true; dispose(); });
        btnCancel.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    public void setFirst(String s) { tfFirst.setText(s); }
    public void setLast(String s)  { tfLast.setText(s); }
    public String getFirst() { return tfFirst.getText().trim(); }
    public String getLast()  { return tfLast.getText().trim(); }
    public boolean isOk()    { return ok; }
}
