import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

public class cutserv {
    Scanner input = new Scanner(System.in);

    public void registerCustomer() {
        try {
            Connection conn = DBConnection.getConnection();

            System.out.print("Name: ");
            String name = input.nextLine();

            System.out.print("Phone: ");
            String phone = input.nextLine();

            System.out.print("Email: ");
            String email = input.nextLine();

            String sql = "INSERT INTO customers (name, phone, email) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);

            ps.executeUpdate();

            System.out.println("Customer registered!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}