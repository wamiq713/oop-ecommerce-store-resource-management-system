import java.awt.*;
import javax.swing.*;


public class AdminFrame extends JFrame implements UserOperations {
 private String adminEmail;

    public AdminFrame(String userEmail) {
        this.adminEmail = userEmail;
        showDashboard();
    }
    
       public void showDashboard() {
        setTitle("Admin Dashboard");
        setSize(300, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton productButton = new JButton("Manage Products");
        productButton.setBackground(new Color(0, 150, 136));
        productButton.setForeground(Color.white);
        JButton orderButton = new JButton("Manage Orders");
        orderButton.setBackground(new Color(0, 150, 136));
        orderButton.setForeground(Color.white);
        JButton logoutButton=new JButton("Logout");
        logoutButton.setBackground(new Color(0, 150, 136));
        logoutButton.setForeground(Color.white);

        productButton.addActionListener(e -> new ManageProductFrame(adminEmail).setVisible(true));
        orderButton.addActionListener(e -> new ManageOrderFrame().setVisible(true));
        logoutButton.addActionListener(e ->closeFrame());

        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.add(productButton);
        panel.add(orderButton);
        panel.add(logoutButton);

        add(panel);
        panel.setBackground(Color.lightGray);
    }
    public void closeFrame() {
        this.dispose();
    }
}