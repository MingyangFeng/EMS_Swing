package view.auth;

import dao.UsersDAO;
import model.User;
import service.SessionContext;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    private final JTextField tfEmail = new JTextField(22);
    private final JPasswordField tfPass = new JPasswordField(22);
    private final JButton btnLogin = new JButton("Login");
    private User result;

    public LoginDialog(Frame owner) {
        super(owner, "Login", true);
        setLayout(new BorderLayout(8,8));
        JPanel form = new JPanel(new GridLayout(2,2,8,8));
        form.add(new JLabel("Email:"));
        form.add(tfEmail);
        form.add(new JLabel("Password:"));
        form.add(tfPass);
        add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(btnLogin);
        add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> doLogin());

        pack();
        setLocationRelativeTo(owner);
    }

    private void doLogin() {
        try {
            UsersDAO dao = new UsersDAO();
            User u = dao.verify(tfEmail.getText().trim(), new String(tfPass.getPassword()));
            if (u == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
                return;
            }
            SessionContext.set(u);
            result = u;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Login error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public User showAndGet() {
        setVisible(true);
        return result;
    }
}
