import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;

public class ParkingService {
    private static final double RATE_PER_HOUR = 20.0;

    public int park(Vehicle vehicle) throws SQLException {
        if (vehicle.getNumber().isBlank())
            throw new IllegalArgumentException("Please enter a vehicle number.");

        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);
            try {
                int slotId;
                try (PreparedStatement find = con.prepareStatement(
                        "SELECT slot_id FROM slots WHERE status='FREE' AND slot_type=? ORDER BY slot_id LIMIT 1 FOR UPDATE")) {
                    find.setString(1, vehicle.getType());
                    try (ResultSet rs = find.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("No free " + vehicle.getType() + " slot available.");
                        slotId = rs.getInt("slot_id");
                    }
                }

                try (PreparedStatement check = con.prepareStatement(
                        "SELECT ticket_id FROM tickets WHERE vehicle_no=? AND exit_time IS NULL")) {
                    check.setString(1, vehicle.getNumber());
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) throw new IllegalStateException("This vehicle is already parked.");
                    }
                }

                try (PreparedStatement update = con.prepareStatement(
                        "UPDATE slots SET status='OCCUPIED' WHERE slot_id=?");
                     PreparedStatement insert = con.prepareStatement(
                        "INSERT INTO tickets(vehicle_no, vehicle_type, slot_id, entry_time) VALUES(?,?,?,NOW())")) {
                    update.setInt(1, slotId);
                    update.executeUpdate();
                    insert.setString(1, vehicle.getNumber());
                    insert.setString(2, vehicle.getType());
                    insert.setInt(3, slotId);
                    insert.executeUpdate();
                }
                con.commit();
                return slotId;
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException(ex);
            }
        }
    }

    public double exit(String vehicleNumber) throws SQLException {
        if (vehicleNumber == null || vehicleNumber.isBlank())
            throw new IllegalArgumentException("Please enter a vehicle number.");

        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);
            try {
                int ticketId, slotId;
                LocalDateTime entryTime;
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT ticket_id, slot_id, entry_time FROM tickets WHERE vehicle_no=? AND exit_time IS NULL ORDER BY ticket_id DESC LIMIT 1 FOR UPDATE")) {
                    ps.setString(1, vehicleNumber.trim().toUpperCase());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalStateException("No active parking ticket found for this vehicle.");
                        ticketId = rs.getInt("ticket_id");
                        slotId = rs.getInt("slot_id");
                        entryTime = rs.getTimestamp("entry_time").toLocalDateTime();
                    }
                }

                long minutes = Math.max(1, Duration.between(entryTime, LocalDateTime.now()).toMinutes());
                double fee = Math.max(1, (long) Math.ceil(minutes / 60.0)) * RATE_PER_HOUR;

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE tickets SET exit_time=NOW(), fee=? WHERE ticket_id=?");
                     PreparedStatement free = con.prepareStatement(
                        "UPDATE slots SET status='FREE' WHERE slot_id=?")) {
                    ps.setDouble(1, fee);
                    ps.setInt(2, ticketId);
                    ps.executeUpdate();
                    free.setInt(1, slotId);
                    free.executeUpdate();
                }
                con.commit();
                return fee;
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException(ex);
            }
        }
    }
}
