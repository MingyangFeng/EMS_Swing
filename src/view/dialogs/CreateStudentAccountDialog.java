package view.dialogs;

import javax.swing.*;
import java.awt.*;

public class CreateStudentAccountDialog extends JDialog {
    private final JTextField tfName  = new JTextField(22);
    private final JTextField tfEmail = new JTextField(22);
    private final JPasswordField tfPass = new JPasswordField(22);
    private boolean ok;

    public CreateStudentAccountDialog(Frame owner, String title) {
        super(owner, title, true);
        setLayout(new BorderLayout(8,8));

        JPanel form = new JPanel(new GridLayout(3,2,8,8));
        form.add(new JLabel("Name:"));  form.add(tfName);
        form.add(new JLabel("Email:")); form.add(tfEmail);
        form.add(new JLabel("Init Password:")); form.add(tfPass);
        add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("Create");
        JButton btnCancel = new JButton("Cancel");
        south.add(btnOk); south.add(btnCancel);
        add(south, BorderLayout.SOUTH);

        btnOk.addActionListener(e -> { ok = true; dispose(); });
        btnCancel.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    public void presetName(String s){ tfName.setText(s); }
    public String getNameText(){ return tfName.getText().trim(); }
    public String getEmail(){ return tfEmail.getText().trim(); }
    public String getPassword(){ return new String(tfPass.getPassword()); }
    public boolean isOk(){ return ok; }
}
