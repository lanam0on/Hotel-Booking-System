import java.sql.*;
import java.util.Scanner;

public class bookserv {
    Scanner input = new Scanner(System.in);

    public boolean isRoomAvailable(int roomId, String checkin, String checkout) {
        try {
            Connection conn = DBConnection.getConnection();

            String sql = "SELECT * FROM bookings WHERE room_id = ? AND (checkin_date < ? AND checkout_date > ?)";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, roomId);
            ps.setString(2, checkout);
            ps.setString(3, checkin);

            ResultSet rs = ps.executeQuery();

            return !rs.next();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void bookRoom() {
        try {
            Connection conn = DBConnection.getConnection();

            System.out.print("Customer ID: ");
            int customerId = input.nextInt();

            System.out.print("Room ID: ");
            int roomId = input.nextInt();
            input.nextLine();

            System.out.print("Check-in (YYYY-MM-DD): ");
            String checkin = input.nextLine();

            System.out.print("Check-out (YYYY-MM-DD): ");
            String checkout = input.nextLine();

            if (!isRoomAvailable(roomId, checkin, checkout)) {
                System.out.println("Room NOT available for those dates!");
                return;
            }

            String sql = "INSERT INTO bookings (customer_id, room_id, checkin_date, checkout_date, status) VALUES (?, ?, ?, ?, 'BOOKED')";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, customerId);
            ps.setInt(2, roomId);
            ps.setString(3, checkin);
            ps.setString(4, checkout);

            ps.executeUpdate();

            System.out.println("Room booked successfully!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void checkIn() {
        try {
            Connection conn = DBConnection.getConnection();

            System.out.print("Booking ID: ");
            int id = input.nextInt();

            String sql = "UPDATE bookings SET status='CHECKED_IN' WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();

            System.out.println("Checked in!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public void checkOut() {
        try {
            Connection conn = DBConnection.getConnection();

            System.out.print("Booking ID: ");
            int id = input.nextInt();

            String sql = "UPDATE bookings SET status='CHECKED_OUT' WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ps.executeUpdate();

            System.out.println("Checked out!");

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}