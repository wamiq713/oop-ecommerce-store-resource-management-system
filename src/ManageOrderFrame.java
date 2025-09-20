import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ManageOrderFrame extends JFrame {
    private JTable orderTable;
    private JButton updateStatusBtn, deleteOrderBtn, backBtn;
    private JButton viewDetailsBtn;

    public ManageOrderFrame() {
        setTitle("Manage Orders");
        setSize(900, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        orderTable = new JTable();
        orderTable.setBackground(Color.lightGray);
        orderTable.setForeground(Color.BLACK);
        orderTable.setSelectionBackground(new Color(173,216,230));
        orderTable.setSelectionForeground(Color.BLACK);
        JTableHeader header = orderTable.getTableHeader();
        header.setBackground(new Color(0, 150, 136));
        header.setForeground(Color.WHITE);
        loadOrders();

        updateStatusBtn = new JButton("Update Status");
        updateStatusBtn.setBackground(new Color(0, 150, 136));
        updateStatusBtn.setForeground(Color.white);
        deleteOrderBtn = new JButton("Delete Order");
        deleteOrderBtn.setBackground(new Color(0, 150, 136));
        deleteOrderBtn.setForeground(Color.white);
        backBtn = new JButton("Back");
        backBtn.setBackground(new Color(0, 150, 136));
        backBtn.setForeground(Color.white);
        viewDetailsBtn = new JButton("View Details");
        viewDetailsBtn.setBackground(new Color(0, 150, 136));
        viewDetailsBtn.setForeground(Color.white);

        updateStatusBtn.addActionListener(e -> updateStatus());
        deleteOrderBtn.addActionListener(e -> deleteOrder());
        backBtn.addActionListener(e -> closeFrame());
        viewDetailsBtn.addActionListener(e -> viewOrderDetails());

        JPanel btnPanel = new JPanel();
        btnPanel.add(updateStatusBtn);
        btnPanel.add(deleteOrderBtn);
        btnPanel.add(viewDetailsBtn);
        btnPanel.add(backBtn);

        add(new JScrollPane(orderTable), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
        btnPanel.setBackground(Color.lightGray);
    }

    private void loadOrders() {
        try (Connection conn = DatabaseConnector.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT o.id, c.name as customer, o.items, o.total, o.payment_method, o.status, o.created_at AS Order Date FROM orders o JOIN users c ON o.customer_id = c.id ORDER BY o.created_at DESC")) {
            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Customer", "Items", "Total", "Payment Method", "Status", "Order Date"}, 0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("customer"),
                        rs.getString("items"),
                        rs.getDouble("total"),
                        rs.getString("payment_method"),
                        rs.getString("status"),
                        rs.getTimestamp("order_date")
                });
            }
            orderTable.setModel(model);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void viewOrderDetails() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to view details.");
            return;
        }
        
        int orderId = (int) orderTable.getValueAt(row, 0);
        
        try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
            String query = "SELECT p.name, oi.quantity, oi.price, (oi.quantity * oi.price) as item_total " +
                          "FROM order_items oi JOIN products p ON oi.product_id = p.id " +
                          "WHERE oi.order_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, orderId);
            ResultSet rs = pst.executeQuery();
            
            DefaultTableModel model = new DefaultTableModel(new String[]{"Product", "Quantity", "Unit Price", "Total"}, 0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("name"),
                    rs.getInt("quantity"),
                    rs.getDouble("price"),
                    rs.getDouble("item_total")
                });
            }
            
            JTable detailsTable = new JTable(model);
            detailsTable.setFillsViewportHeight(true);
            
            JScrollPane scrollPane = new JScrollPane(detailsTable);
            JOptionPane.showMessageDialog(this, scrollPane, "Order Details for Order #" + orderId, JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading order details: " + e.getMessage());
        }
    }

    private void updateStatus() {
        int row = orderTable.getSelectedRow();
        if (row == -1) return;

        int id = (int) orderTable.getValueAt(row, 0);
        String[] options = {"Pending", "Shipped", "Delivered", "Cancelled"};
        String newStatus = (String) JOptionPane.showInputDialog(this, "Select new status:",
                "Update Status", JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

        if (newStatus != null) {
            try (Connection conn = DatabaseConnector.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
                ps.setString(1, newStatus);
                ps.setInt(2, id);
                ps.executeUpdate();
                loadOrders();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void deleteOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) return;
        int id = (int) orderTable.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this order? This action cannot be undone.", 
            "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = DatabaseConnector.getInstance().getConnection()) {
            // Start transaction
            conn.setAutoCommit(false);
            
            try {
                // First, get order items to restore product quantities
                String getItemsQuery = "SELECT product_id, quantity FROM order_items WHERE order_id = ?";
                PreparedStatement getItemsStmt = conn.prepareStatement(getItemsQuery);
                getItemsStmt.setInt(1, id);
                ResultSet rs = getItemsStmt.executeQuery();
                
                // Restore product quantities
                while (rs.next()) {
                    int productId = rs.getInt("product_id");
                    int quantity = rs.getInt("quantity");
                    
                    String restoreQuery = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
                    PreparedStatement restoreStmt = conn.prepareStatement(restoreQuery);
                    restoreStmt.setInt(1, quantity);
                    restoreStmt.setInt(2, productId);
                    restoreStmt.executeUpdate();
                }
                
                // Delete order items
                String deleteItemsQuery = "DELETE FROM order_items WHERE order_id = ?";
                PreparedStatement deleteItemsStmt = conn.prepareStatement(deleteItemsQuery);
                deleteItemsStmt.setInt(1, id);
                deleteItemsStmt.executeUpdate();
                
                // Delete order
                String deleteOrderQuery = "DELETE FROM orders WHERE id = ?";
                PreparedStatement deleteOrderStmt = conn.prepareStatement(deleteOrderQuery);
                deleteOrderStmt.setInt(1, id);
                deleteOrderStmt.executeUpdate();
                
                conn.commit();
                JOptionPane.showMessageDialog(this, "Order deleted successfully.");
                loadOrders();
            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Error deleting order: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
    }

    public void closeFrame() {
        this.dispose();
    }
}