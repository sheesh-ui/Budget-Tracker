package budgettrackingsystem;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginFrame() {
        setTitle("Budget Tracker - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 200);
        setLocationRelativeTo(null);
        initComponents();
        
        
    }

    private void initComponents() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; txtUser = new JTextField(15); p.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; p.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; txtPass = new JPasswordField(15); p.add(txtPass, gbc);

        JButton btnLogin = new JButton("Login");
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; p.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> doLogin());

        getContentPane().add(p);
    }

    private void doLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username & password", "Missing", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User u = UserDAO.authenticate(user, pass);
            if (u != null) {
                // open main window
                SwingUtilities.invokeLater(() -> {
                    MainFrame mf = new MainFrame(u);
                    mf.setVisible(true);
                });
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Login failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Entry point
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame lf = new LoginFrame();
            lf.setVisible(true);
        });
    }
}