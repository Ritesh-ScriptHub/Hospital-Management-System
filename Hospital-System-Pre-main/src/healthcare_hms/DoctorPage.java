package healthcare_hms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DoctorPage extends JFrame implements ActionListener {

    JTable doctorTable;
    DefaultTableModel tableModel;
    JButton dashboardBtn;

    public DoctorPage() {
        // ===== FRAME SETTINGS =====
        setTitle("Doctor Information - Reception Dashboard");
        setSize(1200, 700);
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
        doctorTable = new JTable(tableModel);

        // Set table properties
        doctorTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        doctorTable.setRowHeight(30);
        doctorTable.setGridColor(new Color(220, 220, 220));
        doctorTable.setSelectionBackground(new Color(255, 140, 0));
        doctorTable.setSelectionForeground(Color.WHITE);
        doctorTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Set header properties
        JTableHeader header = doctorTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(30, 30, 60));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));

        // Add table to scroll pane
        JScrollPane scrollPane = new JScrollPane(doctorTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Load data
        loadDoctorData();

        setVisible(true);
    }

    /**
     * Loads doctor data from the database and populates the table.
     */
    private void loadDoctorData() {
        try {
            conn c = new conn();
            
            // ================== UPDATED QUERY ==================
            // Added new columns for fee and structured availability
            String query = "SELECT " +
                           "    doctor_id as 'Doctor ID', " +
                           "    full_name as 'Full Name', " +
                           "    specialization as 'Specialization', " +
                           "    consultation_fee as 'Fee (Rs.)', " +
                           "    contact as 'Contact', " +
                           "    work_days as 'Work Days', " +
                           "    work_hours as 'Work Hours', " +
                           "    office_room as 'Office Room' " +
                           "FROM doctors " +
                           "ORDER BY full_name;";
            // ================== END OF QUERY ==================

            ResultSet rs = c.connection.createStatement().executeQuery(query);

            // Get metadata (column names)
            int columnCount = rs.getMetaData().getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                tableModel.addColumn(rs.getMetaData().getColumnLabel(i));
            }

            // Get data (rows)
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
            JOptionPane.showMessageDialog(this, "Error loading doctor data.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            dispose();
            new ReceptionPage();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DoctorPage::new);
    }
}