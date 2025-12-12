package healthcare_hms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AllPatientInfo extends JFrame implements ActionListener {

    JTable patientTable;
    DefaultTableModel tableModel;
    JButton dashboardBtn;

    String userRole; // "admin" or "staff"
    public AllPatientInfo(String userRole) {
        this.userRole = userRole;
        // ===== FRAME SETTINGS =====
        setTitle("All Patient Information - Reception Dashboard");
        setSize(1400, 700); // Increased width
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
        patientTable = new JTable(tableModel);
        patientTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        patientTable.setRowHeight(30);
        patientTable.setGridColor(new Color(220, 220, 220));
        patientTable.setSelectionBackground(new Color(255, 140, 0));
        patientTable.setSelectionForeground(Color.WHITE);
        patientTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Set header properties
        JTableHeader header = patientTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(30, 30, 60));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));

        JScrollPane scrollPane = new JScrollPane(patientTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(scrollPane, BorderLayout.CENTER);

        loadPatientData();
        setVisible(true);
    }

    /**
     * Loads patient data from the database and populates the table.
     */
    private void loadPatientData() {
        try {
            conn c = new conn();
            
            String query = "SELECT " +
                           "    p.patient_ID as 'Patient ID', " +
                           "    p.full_name as 'Full Name', " +
                           "    p.verification_id as 'Verification ID', " +
                           "    p.id_number as 'ID Number', " +
                           "    p.dob as 'DOB', " +
                           "    p.gender as 'Gender', " +
                           "    p.contact as 'Contact', " +
                           "    p.deposit as 'Deposit', " +
                           "    p.check_in_time as 'Check-in Time', " +
                           "    IF(p.room_number IS NULL, 'N/A', p.room_number) as 'Room No.', " +
                           "    r.room_type as 'Room Type'," +
                           "    IF(p.check_out_time IS NULL, 'Admitted', 'Discharged') as 'Status'," +
                           "    IF(p.check_out_time IS NULL, 'N/A', p.check_out_time) as 'Check-out Time' " +
                           "FROM patients p " +
                           "LEFT JOIN rooms r ON p.room_number = r.room_number " +
                           "ORDER BY p.patient_ID;";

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
            
            // --- Set preferred column widths ---
            patientTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // Patient ID
            patientTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Full Name
            patientTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Verification ID
            patientTable.getColumnModel().getColumn(3).setPreferredWidth(120); // ID Number
            patientTable.getColumnModel().getColumn(4).setPreferredWidth(100); // DOB
            patientTable.getColumnModel().getColumn(5).setPreferredWidth(70);   // Gender
            patientTable.getColumnModel().getColumn(6).setPreferredWidth(100); // Contact
            patientTable.getColumnModel().getColumn(7).setPreferredWidth(70);  // Deposit
            patientTable.getColumnModel().getColumn(8).setPreferredWidth(150); // Check-in Time
            patientTable.getColumnModel().getColumn(9).setPreferredWidth(60);  // Room No.
            patientTable.getColumnModel().getColumn(10).setPreferredWidth(100); // Room Type
            patientTable.getColumnModel().getColumn(11).setPreferredWidth(90); // Status
            patientTable.getColumnModel().getColumn(12).setPreferredWidth(150); // Check-out Time

            c.connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patient data.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            dispose();
            if ("admin".equals(userRole)) {
                new AdminPage();
            } else {
                new ReceptionPage();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AllPatientInfo("staff"));
    }
}