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
        // Basic Window Setup
        setTitle("Grand Oasis Hotel - Booking System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Adding Screens to CardLayout
        mainPanel.add(createLoginView(), "LOGIN");
        mainPanel.add(createDashboardView(), "DASHBOARD");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
    }

    // --- SCREEN 1: LOGIN PAGE ---
    private JPanel createLoginView() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(44, 62, 80)); // Dark Theme
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel lblTitle = new JLabel("HOTEL STAFF LOGIN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        JLabel lblUser = new JLabel("Email (Username):");
        lblUser.setForeground(Color.WHITE);
        panel.add(lblUser, gbc);
        
        JTextField txtUser = new JTextField(15);
        gbc.gridx = 1; panel.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblPass = new JLabel("Name (Password):");
        lblPass.setForeground(Color.WHITE);
        panel.add(lblPass, gbc);
        
        JPasswordField txtPass = new JPasswordField(15);
        gbc.gridx = 1; panel.add(txtPass, gbc);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBackground(new Color(39, 174, 96));
        btnLogin.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(btnLogin, gbc);

        // Login Action
        btnLogin.addActionListener(e -> {
            String emailInput = txtUser.getText();
            String nameInput = new String(txtPass.getPassword());

            try (Connection conn = DBConnection.getConnection()) {
                // Query based on your customers table
                String sql = "SELECT * FROM customers WHERE email = ? AND name = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, emailInput);
                ps.setString(2, nameInput);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    loadRoomData(); // Load room data before switching
                    cardLayout.show(mainPanel, "DASHBOARD");
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials! Use data from customers table.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        return panel;
    }

    // --- SCREEN 2: DASHBOARD (PROMO & ROOM LIST) ---
    private JPanel createDashboardView() {
        JPanel dashboard = new JPanel(new BorderLayout());

        // Promotional Banner
        JPanel promoPanel = new JPanel();
        promoPanel.setBackground(new Color(241, 196, 15)); // Golden Yellow
        JLabel promoLabel = new JLabel("<html><b>SPECIAL PROMO:</b> Stay 3 nights, pay for 2! Use Code: <b>OASIS2026</b></html>");
        promoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        promoPanel.add(promoLabel);

        // Room Table
        roomTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Rooms (Real-time Data)"));

        // Sidebar Actions
        JPanel sidebar = new JPanel(new GridLayout(6, 1, 10, 10));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sidebar.setPreferredSize(new Dimension(180, 0));
        
        JButton btnRefresh = new JButton("Refresh Rooms");
        btnRefresh.addActionListener(e -> loadRoomData());
        
        sidebar.add(btnRefresh);
        sidebar.add(new JButton("New Booking"));
        sidebar.add(new JButton("Guest Records"));
        sidebar.add(new JLabel("")); // Spacer
        
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));
        sidebar.add(btnLogout);

        dashboard.add(promoPanel, BorderLayout.NORTH);
        dashboard.add(scrollPane, BorderLayout.CENTER);
        dashboard.add(sidebar, BorderLayout.WEST);

        return dashboard;
    }

    // --- FETCH ROOMS FROM DATABASE ---
    private void loadRoomData() {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT number, type, availability FROM rooms";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            // Setup Table Model
            Vector<String> columns = new Vector<>();
            columns.add("Room Number");
            columns.add("Room Type");
            columns.add("Status");

            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("number"));
                row.add(rs.getString("type"));
                row.add(rs.getInt("availability") == 1 ? "AVAILABLE" : "OCCUPIED");
                data.add(row);
            }

            roomTable.setModel(new DefaultTableModel(data, columns));
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Set Look and Feel to System Default
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } 
        catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new HotelSystem().setVisible(true));
    }
}