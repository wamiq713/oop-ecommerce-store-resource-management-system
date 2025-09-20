import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CartFrame extends JFrame {
    private JRadioButton codRadioButton, cardRadioButton;
    private ButtonGroup paymentGroup;
    private JButton placeOrderButton;
    public static JTable cartTable;
    private JButton refreshBtn;
    public static String userEmail;
    JPanel btnPanel = new JPanel();
    private JButton removeBtn;

    public CartFrame(String userEmail) {
        this.userEmail = userEmail;
        setTitle("Your Shopping Cart");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        cartTable = new JTable();
        cartTable.setBackground(Color.lightGray);
        cartTable.setForeground(Color.BLACK);
        cartTable.setSelectionBackground(new Color(173,216,230));
        cartTable.setSelectionForeground(Color.BLACK);
        JTableHeader header = cartTable.getTableHeader();
        header.setBackground(new Color(0, 150, 136));
        header.setForeground(Color.WHITE);
        loadCart();

        codRadioButton = new JRadioButton("Cash on Delivery");
        cardRadioButton = new JRadioButton("Credit Card");
        
        paymentGroup = new ButtonGroup();
        paymentGroup.add(codRadioButton);
        paymentGroup.add(cardRadioButton);
        placeOrderButton = new JButton("Place Order");
        placeOrderButton.setBackground(new Color(0, 150, 136));
        placeOrderButton.setForeground(Color.white);
        
        refreshBtn = new JButton("Refresh");
        refreshBtn.setBackground(new Color(0, 150, 136));
        refreshBtn.setForeground(Color.white);
        
        removeBtn = new JButton("Remove Item");
        removeBtn.setBackground(new Color(0, 150, 136));
        removeBtn.setForeground(Color.white);

        refreshBtn.addActionListener(e -> loadCart());
        removeBtn.addActionListener(e -> removeSelectedItem());
        
        placeOrderButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedMethod = "";
                if (codRadioButton.isSelected()) {
                    selectedMethod = "Cash on Delivery";
                } else if (cardRadioButton.isSelected()) {
                    selectedMethod = "Credit Card";
                } else {
                    JOptionPane.showMessageDialog(null, "Please select a payment method.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                checkout(selectedMethod);
            }
        });

        btnPanel.add(refreshBtn);
        btnPanel.add(removeBtn);
        btnPanel.add(codRadioButton);
        btnPanel.add(cardRadioButton);
        btnPanel.add(placeOrderButton);

        setLayout(new BorderLayout());
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        btnPanel.setBackground(Color.lightGray);
        setVisible(true);
    }

    private void loadCart() {
        try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
            String query = "SELECT c.id, p.name, p.price, c.quantity, (p.price * c.quantity) as total FROM cart c " +
                    "JOIN products p ON c.product_id = p.id WHERE c.user_email = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, userEmail);
            ResultSet rs = pst.executeQuery();

            DefaultTableModel model = new DefaultTableModel(new String[]{"Cart ID", "Product Name", "Price", "Quantity", "Total"}, 0);
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                double total = rs.getDouble("total");
                model.addRow(new Object[]{id, name, price, quantity, total});
            }
            cartTable.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading cart: " + e.getMessage());
        }
    }

    private void removeSelectedItem() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.");
            return;
        }
        
        int cartId = (int) cartTable.getValueAt(row, 0);
        
        try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
            String deleteQuery = "DELETE FROM cart WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(deleteQuery);
            pst.setInt(1, cartId);
            pst.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Item removed from cart.");
            loadCart();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error removing item: " + e.getMessage());
        }
    }

    public void checkout(String paymentMethod) {
        int confirm = JOptionPane.showConfirmDialog(this, "Proceed to checkout?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
             try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
                // Start transaction
                conn.setAutoCommit(false);
                
                try {
                    // Get cart items and calculate total
                    String cartQuery = "SELECT c.product_id, p.name, p.price, c.quantity, p.quantity as available_qty " +
                                      "FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_email = ?";
                   PreparedStatement cartStmt = conn.prepareStatement(cartQuery, 
                    ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);

                    cartStmt.setString(1, userEmail);
                    ResultSet rs = cartStmt.executeQuery();

                    StringBuilder itemsBuilder = new StringBuilder();
                    double orderTotal = 0;
                    boolean hasItems = false;

                    // First pass: verify quantities and build items string
                    while (rs.next()) {
                        int productId = rs.getInt("product_id");
                        String name = rs.getString("name");
                        double price = rs.getDouble("price");
                        int quantity = rs.getInt("quantity");
                        int availableQty = rs.getInt("available_qty");
                        
                        if (quantity > availableQty) {
                            JOptionPane.showMessageDialog(this, 
                                "Not enough stock for " + name + ". Available: " + availableQty + ", Requested: " + quantity);
                            conn.rollback();
                            return;
                        }
                        
                        itemsBuilder.append(name).append(" (x").append(quantity).append(" @ $").append(price).append("), ");
                        orderTotal += price * quantity;
                        hasItems = true;
                    }

                    if (!hasItems) {
                        JOptionPane.showMessageDialog(this, "Your cart is empty. Cannot place order.");
                        return;
                    }

                    String items = itemsBuilder.toString();
                    if (items.endsWith(", ")) {
                        items = items.substring(0, items.length() - 2);  // remove trailing comma
                    }

                    // Get customer ID
                    String findUser = "SELECT id FROM users WHERE email = ? AND role = 'customer'";
                    PreparedStatement findStmt = conn.prepareStatement(findUser);
                    findStmt.setString(1, userEmail);
                    ResultSet userRs = findStmt.executeQuery();

                    int customerId = -1;
                    if (userRs.next()) {
                        customerId = userRs.getInt("id");
                    } else {
                        JOptionPane.showMessageDialog(this, "User not found in users table.");
                        conn.rollback();
                        return;
                    }

                    // Create order
                    String orderInsert = "INSERT INTO orders (customer_id, items, total, payment_method, status) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement orderStmt = conn.prepareStatement(orderInsert, Statement.RETURN_GENERATED_KEYS);
                    orderStmt.setInt(1, customerId);
                    orderStmt.setString(2, items);
                    orderStmt.setDouble(3, orderTotal);
                    orderStmt.setString(4, paymentMethod);
                    orderStmt.setString(5, "Pending");
                    orderStmt.executeUpdate();

                    // Get order ID for order items
                    int orderId = -1;
                    ResultSet orderKeys = orderStmt.getGeneratedKeys();
                    if (orderKeys.next()) {
                        orderId = orderKeys.getInt(1);
                    }

                    // Second pass: update product quantities and create order items
                    rs.beforeFirst(); // Reset result set for second pass
                    while (rs.next()) {
                        int productId = rs.getInt("product_id");
                        int quantity = rs.getInt("quantity");
                        
                        // Update product quantity
                        String updateProductQty = "UPDATE products SET quantity = quantity - ? WHERE id = ?";
                        PreparedStatement updateStmt = conn.prepareStatement(updateProductQty);
                        updateStmt.setInt(1, quantity);
                        updateStmt.setInt(2, productId);
                        updateStmt.executeUpdate();
                        
                        // Add order item (optional, if you want to track individual items in orders)
                        String orderItemInsert = "INSERT INTO order_items (order_id, product_id, quantity, price) " +
                                               "SELECT ?, p.id, c.quantity, p.price " +
                                               "FROM cart c JOIN products p ON c.product_id = p.id " +
                                               "WHERE c.user_email = ? AND c.product_id = ?";
                        PreparedStatement itemStmt = conn.prepareStatement(orderItemInsert);
                        itemStmt.setInt(1, orderId);
                        itemStmt.setString(2, userEmail);
                        itemStmt.setInt(3, productId);
                        itemStmt.executeUpdate();
                    }

                    // Clear cart
                    String deleteQuery = "DELETE FROM cart WHERE user_email = ?";
                    PreparedStatement pst = conn.prepareStatement(deleteQuery);
                    pst.setString(1, userEmail);
                    pst.executeUpdate();

                    conn.commit();
                    JOptionPane.showMessageDialog(this, "Checkout successful! Order placed and cart cleared.");
                    loadCart();

                } catch (SQLException e) {
                    conn.rollback();
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Checkout failed: " + e.getMessage());
                } finally {
                    conn.setAutoCommit(true);
                }

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
            }
        }
    }
}