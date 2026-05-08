import java.sql.*;

public class roomserv {

    public void viewRooms() {
        try {
            Connection conn = DBConnection.getConnection();

            String sql =
                "SELECT r.id, r.number, r.type, " +
                "CASE " +
                "WHEN EXISTS ( " +
                "SELECT 1 FROM bookings b " +
                "WHERE b.room_id = r.id " +
                "AND CURDATE() BETWEEN b.checkin_date AND b.checkout_date " +
                ") THEN 'Occupied' " +
                "ELSE 'Available' " +
                "END AS status " +
                "FROM rooms r";

            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n=== ROOM LIST (LIVE STATUS) ===");

            while (rs.next()) {
                System.out.println(
                    rs.getInt("id") + " | Room " +
                    rs.getString("number") + " | " +
                    rs.getString("type") + " | Status: " +
                    rs.getString("status")
                );
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
