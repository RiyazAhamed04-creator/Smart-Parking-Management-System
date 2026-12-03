import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ParkingUI extends JFrame {
    private final JTextField vehicleNo = new JTextField(12);
    private final JComboBox<String> vehicleType = new JComboBox<>(new String[]{"Car", "Bike"});
    private final JLabel status = new JLabel("Enter a vehicle number to begin.");
    private final DefaultTableModel slotModel = new DefaultTableModel(
            new String[]{"Slot ID", "Type", "Status"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DefaultTableModel ticketModel = new DefaultTableModel(
            new String[]{"Ticket", "Vehicle No", "Type", "Slot", "Entry", "Exit", "Fee (Rs.)"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final ParkingService service = new ParkingService();

    public ParkingUI() {
        setTitle("Parking Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        top.add(new JLabel("Vehicle No:"));
        top.add(vehicleNo);
        top.add(new JLabel("Type:"));
        top.add(vehicleType);

        JButton park = new JButton("Park Vehicle");
        JButton exit = new JButton("Exit & Pay");
        JButton refresh = new JButton("Refresh Dashboard");
        top.add(park);
        top.add(exit);
        top.add(refresh);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Slot Dashboard", new JScrollPane(new JTable(slotModel)));
        tabs.addTab("Today's Tickets", new JScrollPane(new JTable(ticketModel)));
        add(tabs, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        add(status, BorderLayout.SOUTH);

        park.addActionListener(e -> {
            try {
                Vehicle v = new Vehicle(vehicleNo.getText(), (String) vehicleType.getSelectedItem());
                int slot = service.park(v);
                status.setText("Success! Slot " + slot + " assigned to " + v.getNumber() + ".");
                refreshData();
            } catch (Exception ex) {
                showError(ex);
            }
        });

        exit.addActionListener(e -> {
            try {
                double fee = service.exit(vehicleNo.getText());
                status.setText("Payment completed. Parking fee: Rs. " + String.format("%.2f", fee));
                JOptionPane.showMessageDialog(this, "Total parking fee: Rs. " + String.format("%.2f", fee));
                refreshData();
            } catch (Exception ex) {
                showError(ex);
            }
        });

        refresh.addActionListener(e -> refreshData());
        refreshData();
        setVisible(true);
    }

    private void refreshData() {
        slotModel.setRowCount(0);
        ticketModel.setRowCount(0);
        try (Connection con = DB.getConnection()) {
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT slot_id, slot_type, status FROM slots ORDER BY slot_id")) {
                while (rs.next())
                    slotModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)});
            }
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(
                    "SELECT ticket_id, vehicle_no, vehicle_type, slot_id, entry_time, exit_time, fee " +
                    "FROM tickets WHERE DATE(entry_time)=CURDATE() ORDER BY ticket_id DESC")) {
                while (rs.next())
                    ticketModel.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getInt(4), rs.getTimestamp(5), rs.getTimestamp(6),
                        rs.getObject(7) == null ? "Pending" : String.format("%.2f", rs.getDouble(7))});
            }
        } catch (SQLException ex) {
            status.setText("Database error: " + ex.getMessage() +
                    " | Check MySQL, setup.sql and DB.java credentials.");
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Parking System", JOptionPane.WARNING_MESSAGE);
        status.setText(ex.getMessage());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ParkingUI::new);
    }
}
