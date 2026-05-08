import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class HotelLogin extends JFrame {

    public HotelLogin() {
        // Mengatur Judul Window
        setTitle("Grand Oasis Hotel - Staff Login");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Agar window muncul di tengah layar

        // Membuat Panel Utama dengan Padding
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Komponen UI
        JLabel labelUser = new JLabel("Username:");
        JTextField fieldUser = new JTextField();

        JLabel labelPass = new JLabel("Password:");
        JPasswordField fieldPass = new JPasswordField();

        JButton btnLogin = new JButton("Login");

        // Menambahkan Komponen ke Panel
        panel.add(labelUser);
        panel.add(fieldUser);
        panel.add(labelPass);
        panel.add(fieldPass);
        
        // Layout khusus untuk tombol agar tidak terlalu lebar
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnLogin);

        // Aksi Tombol Login
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = fieldUser.getText();
                String password = new String(fieldPass.getPassword());

                // Validasi sederhana (Contoh: admin/admin123)
                if (username.equals("admin") && password.equals("admin123")) {
                    JOptionPane.showMessageDialog(null, "Login Berhasil! Selamat datang di Sistem Reservasi.");
                    dispose(); // Menutup jendela login
                    // Di sini Anda bisa memanggil class Dashboard Hotel
                } else {
                    JOptionPane.showMessageDialog(null, "Username atau Password salah!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Menambahkan ke Frame
        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {
        // Menjalankan GUI di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new HotelLogin().setVisible(true);
        });
    }
}