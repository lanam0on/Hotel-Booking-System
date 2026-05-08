import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class UserBookingSystem extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTable roomTable;
    private int loggedInCustomerId = -1;

    // --- Modern Theme Colors ---
    Color backgroundDark = new Color(33, 37, 41);
    Color oasisBlue = new Color(13, 110, 253);
    Color promoGold = new Color(255, 193, 7);

    public UserBookingSystem() {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}

        setTitle("Grand Oasis | Guest Portal");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginView(), "LOGIN");
        mainPanel.add(createDashboardView(), "DASHBOARD");

        add(mainPanel);
    }

    private JPanel createLoginView() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(backgroundDark);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        JLabel title = new JLabel("GUEST LOGIN");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        panel.add(new JLabel("<html><font color='white'>Email:</font></html>"), gbc);
        JTextField txtEmail = new JTextField(20);
        gbc.gridx = 1; panel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("<html><font color='white'>Name:</font></html>"), gbc);
        JTextField txtName = new JTextField(20);
        gbc.gridx = 1; panel.add(txtName, gbc);

        JButton btnLogin = new JButton("LOGIN TO BOOK");
        btnLogin.setBackground(oasisBlue);
        btnLogin.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> {
            try (Connection conn = DBConnection.getConnection()) {
                // Matches your table: email and name columns
                String sql = "SELECT id FROM customers WHERE email=? AND name=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtEmail.getText().trim());
                ps.setString(2, txtName.getText().trim());
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    loggedInCustomerId = rs.getInt("id");
                    loadRooms();
                    cardLayout.show(mainPanel, "DASHBOARD");
                } else {
                    JOptionPane.showMessageDialog(this, "Login Failed! Try: abel@gmail.com / abel");
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });
        return panel;
    }

    private JPanel createDashboardView() {
        JPanel dashboard = new JPanel(new BorderLayout());

        JPanel promo = new JPanel(new BorderLayout());
        promo.setBackground(promoGold);
        promo.setBorder(new EmptyBorder(10, 20, 10, 20));
        promo.add(new JLabel("<html><b>SPECIAL:</b> 20% Discount for <b>Deluxe</b> rooms! Use code <b>OASIS2026</b></html>"), BorderLayout.CENTER);

        roomTable = new JTable();
        roomTable.setRowHeight(35);
        JScrollPane scroll = new JScrollPane(roomTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Available Accommodations"));

        JButton btnBook = new JButton("CONFIRM RESERVATION");
        btnBook.setPreferredSize(new Dimension(0, 70));
        btnBook.setBackground(new Color(25, 135, 84));
        btnBook.setForeground(Color.WHITE);
        btnBook.setFont(new Font("Segoe UI", Font.BOLD, 18));

        btnBook.addActionListener(e -> {
            int row = roomTable.getSelectedRow();
            if (row != -1) {
                performBooking((int) roomTable.getValueAt(row, 0));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a room first.");
            }
        });

        dashboard.add(promo, BorderLayout.NORTH);
        dashboard.add(scroll, BorderLayout.CENTER);
        dashboard.add(btnBook, BorderLayout.SOUTH);
        return dashboard;
    }

    private void loadRooms() {
        try (Connection conn = DBConnection.getConnection()) {
            // Matches your rooms table structure
            ResultSet rs = conn.createStatement().executeQuery("SELECT id, number, type FROM rooms WHERE availability = 1");
            Vector<String> cols = new Vector<>(); cols.add("ID"); cols.add("Room #"); cols.add("Category");
            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("id")); row.add(rs.getInt("number")); row.add(rs.getString("type"));
                data.add(row);
            }
            roomTable.setModel(new DefaultTableModel(data, cols));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void performBooking(int roomId) {
        try (Connection conn = DBConnection.getConnection()) {
            // Matches your bookings table status enum: 'BOOKED'
            String sql1 = "INSERT INTO bookings (customer_id, room_id, checkin_date, checkout_date, status) VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'BOOKED')";
            PreparedStatement ps1 = conn.prepareStatement(sql1);
            ps1.setInt(1, loggedInCustomerId);
            ps1.setInt(2, roomId);
            ps1.executeUpdate();

            // Updates your availability tinyint
            PreparedStatement ps2 = conn.prepareStatement("UPDATE rooms SET availability = 0 WHERE id = ?");
            ps2.setInt(1, roomId);
            ps2.executeUpdate();

            JOptionPane.showMessageDialog(this, "Success! Your stay is booked.");
            loadRooms();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new UserBookingSystem().setVisible(true));
    }
}