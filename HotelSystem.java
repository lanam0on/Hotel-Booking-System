import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Vector;

public class HotelSystem extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JTable roomTable;

    public HotelSystem() {
        setTitle("Grand Oasis Hotel System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Add views to the system
        mainPanel.add(createLoginView(), "LOGIN");
        mainPanel.add(createDashboardView(), "DASHBOARD");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // --- SCREEN 1: LOGIN PAGE ---
    private JPanel createLoginView() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(44, 62, 80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel lblTitle = new JLabel("HOTEL MANAGEMENT LOGIN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel lblUser = new JLabel("Email (from customers table):");
        lblUser.setForeground(Color.WHITE);
        panel.add(lblUser, gbc);
        
        JTextField txtUser = new JTextField(15);
        gbc.gridx = 1; panel.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPass = new JLabel("Name (from customers table):");
        lblPass.setForeground(Color.WHITE);
        panel.add(lblPass, gbc);
        
        JPasswordField txtPass = new JPasswordField(15);
        gbc.gridx = 1; panel.add(txtPass, gbc);

        JButton btnLogin = new JButton("SIGN IN");
        btnLogin.setBackground(new Color(46, 204, 113));
        btnLogin.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(btnLogin, gbc);

        btnLogin.addActionListener(e -> {
            String email = txtUser.getText();
            String name = new String(txtPass.getPassword());

            // USING YOUR DBConnection FILE
            try (Connection conn = DBConnection.getConnection()) {
                if (conn == null) {
                    JOptionPane.showMessageDialog(this, "Database connection failed!");
                    return;
                }
                
                // Matching your 'customers' table columns: email and name
                String sql = "SELECT * FROM customers WHERE email = ? AND name = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, email);
                ps.setString(2, name);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    loadRoomData(); // Fetch rooms from your DB
                    cardLayout.show(mainPanel, "DASHBOARD");
                } else {
                    JOptionPane.showMessageDialog(this, "Login Denied! Email/Name not found.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        return panel;
    }

    // --- SCREEN 2: DASHBOARD (PROMO & ROOMS) ---
    private JPanel createDashboardView() {
        JPanel dashboard = new JPanel(new BorderLayout());

        // Promo Banner
        JPanel promo = new JPanel();
        promo.setBackground(new Color(241, 196, 15));
        promo.add(new JLabel("<html><b>FLASH PROMO:</b> Book a <b>Deluxe</b> room today and get a free breakfast!</html>"));

        // Room Table
        roomTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Rooms (Live Database)"));

        // Sidebar
        JPanel sidebar = new JPanel(new GridLayout(6, 1, 5, 5));
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton btnRefresh = new JButton("Refresh Inventory");
        btnRefresh.addActionListener(e -> loadRoomData());
        sidebar.add(btnRefresh);
        
        sidebar.add(new JButton("Create Booking"));
        sidebar.add(new JButton("Customer Info"));
        sidebar.add(new JLabel("")); 
        
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));
        sidebar.add(btnLogout);

        dashboard.add(promo, BorderLayout.NORTH);
        dashboard.add(scrollPane, BorderLayout.CENTER);
        dashboard.add(sidebar, BorderLayout.WEST);

        return dashboard;
    }

    // --- LOAD DATA FROM YOUR 'rooms' TABLE ---
    private void loadRoomData() {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;

            // Matching your 'rooms' table columns: number, type, availability
            String sql = "SELECT number, type, availability FROM rooms";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            Vector<String> columns = new Vector<>();
            columns.add("Room Number");
            columns.add("Room Category");
            columns.add("Status");

            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("number"));
                row.add(rs.getString("type"));
                // In your SQL: 1 means available
                row.add(rs.getInt("availability") == 1 ? "AVAILABLE" : "OCCUPIED");
                data.add(row);
            }

            roomTable.setModel(new DefaultTableModel(data, columns));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } 
        catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new HotelSystem().setVisible(true));
    }
}