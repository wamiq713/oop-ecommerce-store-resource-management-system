import javax.swing.*;
import java.awt.*;

public class CustomerFrame extends JFrame implements UserOperations{
    private String userEmail;
     public CartFrame cf;

    public CustomerFrame(String userEmail) {
        this.userEmail = userEmail;
        showDashboard();
    }
        //public CustomerFrame(String userEmail) {
        //this.userEmail = userEmail;
        public void showDashboard() {
        setTitle("Customer Panel");
        setSize(400, 300);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));

        JButton viewProducts = new JButton("View Products");
        viewProducts.setBackground(new Color(0, 150, 136));
        viewProducts.setForeground(Color.white);
        JButton viewCart = new JButton("View Cart");
        viewCart.setBackground(new Color(0, 150, 136));
        viewCart.setForeground(Color.white);
        JButton exit = new JButton("Exit");
        exit.setBackground(new Color(0, 150, 136));
        exit.setForeground(Color.white);

        panel.add(viewProducts);
        panel.add(viewCart);
        panel.add(exit);
        add(panel);
        panel.setBackground(Color.lightGray);

        viewProducts.addActionListener(e -> {
            new ProductFrame(userEmail);  // Uses existing file
        });

        viewCart.addActionListener(e -> {
             cf= new CartFrame(userEmail);     // Uses existing file
        });

        exit.addActionListener(e -> dispose());

        setVisible(true);
    }


}