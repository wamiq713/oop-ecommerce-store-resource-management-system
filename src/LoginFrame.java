import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.LineBorder;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginBtn, registerBtn, exitBtn;
    private RegisterFrame rf;

    public LoginFrame() {    
        setTitle("Login");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        emailField = new JTextField(15);
        emailField.setBackground(Color.white);
        emailField.setBorder(new LineBorder(Color.gray,3));
        passwordField = new JPasswordField(15);
        passwordField.setBackground(Color.white);
        passwordField.setBorder(new LineBorder(Color.gray,3));

        loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(0, 150, 136));
        loginBtn.setForeground(Color.white);
        registerBtn = new JButton("Register");
        registerBtn.setBackground(new Color(0, 150, 136));
        registerBtn.setForeground(Color.white);
        exitBtn = new JButton("Exit");
        exitBtn.setBackground(new Color(0, 150, 136));
        exitBtn.setForeground(Color.white);

        panel.add(new JLabel("Email:")).setBackground(Color.darkGray);
        panel.add(emailField);
        panel.add(new JLabel("Password:")).setBackground(Color.darkGray);
        panel.add(passwordField);
        panel.add(loginBtn);
        panel.add(new JLabel());
        panel.add(registerBtn);
        panel.add(new JLabel());
        panel.add(exitBtn);
        add(panel);

        panel.setBackground(Color.lightGray);
        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> rf=new RegisterFrame());
        exitBtn.addActionListener(e -> closeFrame());
        setVisible(true);
    }

    private void login() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        if(emailField!=null&&passwordField!=null){
        try (Connection conn =  DatabaseConnector.getInstance().getConnection()) {
            String query = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, email);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String role = rs.getString("role");
                JOptionPane.showMessageDialog(this, "Login successful as " + role);
                if (role.equals("admin")) {
                    new AdminFrame(email).setVisible(true);
                }else {
                    new CustomerFrame(email);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error:Enter values in the required fields  " + e.getMessage());
        }
    }
    }
     public static void main(String[] args) {
        new LoginFrame();
    }

    public void closeFrame() {
        this.dispose(); } // Releases all resources and closes the window
    }