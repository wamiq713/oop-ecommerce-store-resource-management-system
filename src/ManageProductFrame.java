import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ManageProductFrame extends JFrame {
    private JTable productTable;
    private JButton addBtn, deleteBtn, backBtn;
    private JTextField nameField, priceField, quantityField;

    public ManageProductFrame(String adminEmail) {
        setTitle("Manage Products");
        setSize(900, 400);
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

        nameField = new JTextField(10);
        nameField.setBackground(Color.white);
        nameField.setBorder(new LineBorder(Color.gray,3));
        priceField = new JTextField(5);
        priceField.setBackground(Color.white);
        priceField.setBorder(new LineBorder(Color.gray,3));
        quantityField = new JTextField(5);
        quantityField.setBackground(Color.white);
        quantityField.setBorder(new LineBorder(Color.gray,3));
        addBtn = new JButton("Add Product");
        addBtn.setBackground(new Color(0, 150, 136));
        addBtn.setForeground(Color.white);
        deleteBtn = new JButton("Delete Selected");
        deleteBtn.setBackground(new Color(0, 150, 136));
        deleteBtn.setForeground(Color.white);
        backBtn = new JButton("Back");
        backBtn.setBackground(new Color(0, 150, 136));
        backBtn.setForeground(Color.white);

        addBtn.addActionListener(e -> addProduct());
        deleteBtn.addActionListener(e -> deleteProduct());
        backBtn.addActionListener(e -> closeFrame());

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Name:")).setForeground(Color.darkGray);
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Price:")).setForeground(Color.darkGray);
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("Qty:")).setForeground(Color.darkGray);
        inputPanel.add(quantityField);
        inputPanel.add(addBtn);
        inputPanel.add(deleteBtn);
        inputPanel.add(backBtn);

        add(new JScrollPane(productTable), BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
        inputPanel.setBackground(Color.lightGray);
    }

    private void loadProducts() {
        try (Connection conn =  DatabaseConnector.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products")) {

            DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Quantity"}, 0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"), rs.getString("name"), rs.getDouble("price"), rs.getInt("quantity")
                });
            }
            productTable.setModel(model);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addProduct() {
        String name = nameField.getText();
        double price = Double.parseDouble(priceField.getText());
        int qty = Integer.parseInt(quantityField.getText());

        try (Connection conn =  DatabaseConnector.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO products (name, price, quantity) VALUES (?, ?, ?)")) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, qty);
            ps.executeUpdate();
            loadProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row == -1) return;
        int id = (int) productTable.getValueAt(row, 0);

        try (Connection conn =  DatabaseConnector.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadProducts();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void closeFrame() {
        this.dispose();  // Releases all resources and closes the window
    }
}
