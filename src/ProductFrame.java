import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ProductFrame extends JFrame {
    private JTable productTable;
    private JButton addToCartBtn, exitBtn;
    private String userEmail;
    private JSpinner quantitySpinner;

    public ProductFrame(String userEmail) {
        this.userEmail = userEmail;
        setTitle("Product Catalog");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        productTable = new JTable();
        productTable.setBackground(Color.lightGray);
        productTable.setForeground(Color.BLACK);
        productTable.setSelectionBackground(new Color(173,216,230));
        productTable.setSelectionForeground(Color.BLACK);
        JTableHeader header = productTable.getTableHeader();
        header.setBackground(new Color(0, 150, 136));
        header.setForeground(Color.WHITE);
        loadProducts();

        addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setBackground(new Color(0, 150, 136));
        addToCartBtn.setForeground(Color.white);
        exitBtn = new JButton("Back");
        exitBtn.setBackground(new Color(0, 150, 136));
        exitBtn.setForeground(Color.white);

        // Create spinner for quantity selection
        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

        addToCartBtn.addActionListener(e -> addToCart());
        exitBtn.addActionListener(e -> closeFrame());

        JPanel btnPanel = new JPanel();
        btnPanel.add(new JLabel("Quantity:"));
        btnPanel.add(quantitySpinner);
        btnPanel.add(addToCartBtn);
        btnPanel.add(exitBtn);

        setLayout(new BorderLayout());
        add(new JScrollPane(productTable), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        btnPanel.setBackground(Color.lightGray);

        setVisible(true);
    }

    private void loadProducts() {
        try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
            String query = "SELECT * FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Quantity"}, 0);
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                model.addRow(new Object[]{id, name, price, quantity});
            }
            productTable.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage());
        }
    }

    private void addToCart() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to add.");
            return;
        }

        int productId = (int) productTable.getValueAt(selectedRow, 0);
        String productName = (String) productTable.getValueAt(selectedRow, 1);
        int availableQuantity = (int) productTable.getValueAt(selectedRow, 3);
        int requestedQuantity = (int) quantitySpinner.getValue();

        // if (requestedQuantity <= 0) {
        //     JOptionPane.showMessageDialog(this, "Quantity must be at least 1.");
        //     return;
        // }

        if (requestedQuantity > availableQuantity) {
            JOptionPane.showMessageDialog(this, "Not enough stock available. Only " + availableQuantity + " left.");
            return;
        }

        try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
            // Checking if product already exists in cart
            String checkQuery = "SELECT * FROM cart WHERE user_email = ? AND product_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, userEmail);
            checkStmt.setInt(2, productId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Product exists in cart,then updating quantity
                int currentQuantity = rs.getInt("quantity");
                int newQuantity = currentQuantity + requestedQuantity;
                
                if (newQuantity > availableQuantity) {
                    JOptionPane.showMessageDialog(this, "Adding this quantity would exceed available stock.");
                    return;
                }
                
                String updateQuery = "UPDATE cart SET quantity = ? WHERE user_email = ? AND product_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
                updateStmt.setInt(1, newQuantity);
                updateStmt.setString(2, userEmail);
                updateStmt.setInt(3, productId);
                updateStmt.executeUpdate();
            } else {
                // Product not in cart, add new entry
                String insertQuery = "INSERT INTO cart (user_email, product_id, quantity) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
                insertStmt.setString(1, userEmail);
                insertStmt.setInt(2, productId);
                insertStmt.setInt(3, requestedQuantity);
                insertStmt.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, requestedQuantity + " " + productName + "(s) added to cart.");
            quantitySpinner.setValue(1); // Reset spinner
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to add to cart: " + e.getMessage());
        }
    }

    public void closeFrame() {
        this.dispose();
    }
}