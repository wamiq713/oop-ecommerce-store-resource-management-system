import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class RegisterFrame extends JFrame {
    private JTextField nameField, emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;
    private JButton registerButton, backButton;
    public RegisterFrame() {
        setTitle("E-Commerce Register");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Name:")).setBackground(Color.darkGray);
        nameField = new JTextField();
        nameField.setBackground(Color.white);
        nameField.setBorder(new LineBorder(Color.gray,3));
        panel.add(nameField);

        panel.add(new JLabel("Email:")).setBackground(Color.darkGray);
        emailField = new JTextField();
        emailField.setBackground(Color.white);
        emailField.setBorder(new LineBorder(Color.gray,3));
        panel.add(emailField);

        panel.add(new JLabel("Password:")).setBackground(Color.darkGray);
        passwordField = new JPasswordField();
        passwordField.setBackground(Color.white);
        passwordField.setBorder(new LineBorder(Color.gray,3));
        panel.add(passwordField);

        panel.add(new JLabel("Role:")).setBackground(Color.darkGray);
        roleBox = new JComboBox<>(new String[]{"customer", "admin"});
        roleBox.setBackground(Color.white);
        roleBox.setBorder(new LineBorder(Color.gray,3));
        panel.add(roleBox);

        registerButton = new JButton("Register");
        backButton = new JButton("Login");
        registerButton.setBackground(new Color(0, 150, 136));
        registerButton.setForeground(Color.white);
        backButton.setBackground(new Color(0, 150, 136));
        backButton.setForeground(Color.white);
        panel.add(registerButton);
        panel.add(backButton);

        add(panel);
        panel.setBackground(Color.lightGray);

        registerButton.addActionListener(e -> register());
         backButton.addActionListener(e -> {dispose();
        });

        setVisible(true);
    }

    private void register() {
        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String role = (String) roleBox.getSelectedItem();

        try{
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Connection conn =  DatabaseConnector.getInstance().getConnection();
            String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, password);
            stmt.setString(4, role);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Registration successful!");
               
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
   
}

