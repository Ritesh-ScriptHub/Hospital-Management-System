package healthcare_hms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RoomPage extends JFrame implements ActionListener {

    JTable roomTable;
    DefaultTableModel tableModel;
    JButton dashboardBtn;
    
    // NEW: Variable to store the user's role
    String userRole;

    // MODIFIED: Constructor now requires the role
    public RoomPage(String role) {
        this.userRole = role; // Save the role

        // ===== FRAME SETTINGS =====
        setTitle("Room Management - " + role.toUpperCase() + " View");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ===== NAV BAR =====
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(new Color(30, 30, 60));
        navBar.setPreferredSize(new Dimension(getWidth(), 60));
        navBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel hospitalName = new JLabel("<html><span style='color:#F4D03F; font-size:22px; font-weight:bold;'>Health</span>"
                + "<span style='color:white; font-size:22px; font-weight:bold;'> Care Hospital</span></html>");
        navBar.add(hospitalName, BorderLayout.WEST);

        dashboardBtn = new JButton("Dashboard");
        dashboardBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dashboardBtn.setBackground(new Color(255, 140, 0));
        dashboardBtn.setForeground(Color.WHITE);
        dashboardBtn.setFocusPainted(false);
        dashboardBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        dashboardBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dashboardBtn.addActionListener(this);
        navBar.add(dashboardBtn, BorderLayout.EAST);
        add(navBar, BorderLayout.NORTH);

        // ===== TABLE =====
        tableModel = new DefaultTableModel();
        roomTable = new JTable(tableModel);
        roomTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roomTable.setRowHeight(30);
        roomTable.setGridColor(new Color(220, 220, 220));
        roomTable.setSelectionBackground(new Color(255, 140, 0));
        roomTable.setSelectionForeground(Color.WHITE);

        JTableHeader header = roomTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(30, 30, 60));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));

        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(scrollPane, BorderLayout.CENTER);

        loadRoomData();
        setVisible(true);
    }

    private void loadRoomData() {
        try {
            conn c = new conn();
            
            // Your existing logic for room availability + patient ID
            String query = "SELECT " +
                           "    r.room_number as 'Room Number', " +
                           "    CASE " +
                           "        WHEN p.patient_ID IS NOT NULL THEN CONCAT('Occupied (Patient ID: ', p.patient_ID, ')') " +
                           "        ELSE r.availability " +
                           "    END as 'Availability', " +
                           "    r.room_type as 'Room Type', " +
                           "    r.price as 'Price (per day)', " +
                           "    r.bed_type as 'Bed Type' " +
                           "FROM rooms r " +
                           "LEFT JOIN patients p ON r.room_number = p.room_number AND p.check_out_time IS NULL " +
                           "ORDER BY r.room_number;";

            ResultSet rs = c.connection.createStatement().executeQuery(query);

            int columnCount = rs.getMetaData().getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                tableModel.addColumn(rs.getMetaData().getColumnLabel(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                tableModel.addRow(row);
            }
            c.connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading room data.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            dispose();
            // MODIFIED: Check role to decide destination
            if ("admin".equals(userRole)) {
                new AdminPage();
            } else {
                new ReceptionPage();
            }
        }
    }

    public static void main(String[] args) {
        // Default for testing
        SwingUtilities.invokeLater(() -> new RoomPage("staff"));
    }
}