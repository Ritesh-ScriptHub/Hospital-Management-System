package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class DischargePage extends JFrame implements ActionListener {

    JComboBox<String> patientIdDropdown;
    JButton dashboardBtn, loadBtn, dischargeBtn, paymentBtn;
    JLabel nameField, contactField, roomField, checkInField, roomPriceField, depositField, daysField, billLabel, paymentStatusLabel;
    Map<String, Integer> patientMap = new HashMap<>();
    String selectedPatientRoom = null;
    int finalBillAmount = 0;

    public DischargePage() {
        // ===== FRAME SETTINGS =====
        setTitle("Patient Discharge & Billing - Reception Dashboard");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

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

        // ===== MAIN FORM PANEL =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        int row = 0;

        // --- Select Patient ID ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Select Patient ID:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        patientIdDropdown = new JComboBox<>();
        patientIdDropdown.setFont(fieldFont);
        formPanel.add(patientIdDropdown, gbc);

        gbc.gridx = 2;
        loadBtn = new JButton("Load Data");
        loadBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loadBtn.addActionListener(this);
        formPanel.add(loadBtn, gbc);
        row++;

        // --- Separator ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        formPanel.add(new JSeparator(), gbc);
        row++;

        // --- Patient Details (Read-only) ---
        nameField = addReadOnlyField("Full Name:", labelFont, fieldFont, formPanel, gbc, row++);
        contactField = addReadOnlyField("Contact:", labelFont, fieldFont, formPanel, gbc, row++);
        roomField = addReadOnlyField("Room No:", labelFont, fieldFont, formPanel, gbc, row++);
        checkInField = addReadOnlyField("Check-in Time:", labelFont, fieldFont, formPanel, gbc, row++);
        depositField = addReadOnlyField("Deposit Paid:", labelFont, fieldFont, formPanel, gbc, row++);
        
        // --- Billing Details (Read-only) ---
        roomPriceField = addReadOnlyField("Room Price (per day):", labelFont, fieldFont, formPanel, gbc, row++);
        daysField = addReadOnlyField("Days Stayed:", labelFont, fieldFont, formPanel, gbc, row++);

        // --- Final Bill Calculation ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Final Bill:") {{ setFont(labelFont); setForeground(new Color(0, 100, 0)); }}, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        billLabel = new JLabel("Rs. 0");
        billLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        billLabel.setForeground(new Color(0, 100, 0));
        formPanel.add(billLabel, gbc);
        row++;

        // --- Payment Status ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Payment Status:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        paymentStatusLabel = new JLabel("Pending");
        paymentStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        paymentStatusLabel.setForeground(Color.RED);
        formPanel.add(paymentStatusLabel, gbc);
        
        gbc.gridx = 2;
        paymentBtn = new JButton("Mark as Paid");
        paymentBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        paymentBtn.setBackground(new Color(0, 150, 0));
        paymentBtn.setForeground(Color.WHITE);
        paymentBtn.setEnabled(false);
        paymentBtn.addActionListener(this);
        formPanel.add(paymentBtn, gbc);
        row++;

        // --- Separator ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        formPanel.add(new JSeparator(), gbc);
        row++;

        // --- Discharge Button ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        gbc.anchor = GridBagConstraints.CENTER;
        dischargeBtn = new JButton("Discharge Patient");
        dischargeBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dischargeBtn.setBackground(new Color(200, 0, 0));
        dischargeBtn.setForeground(Color.WHITE);
        dischargeBtn.setEnabled(false);
        dischargeBtn.addActionListener(this);
        formPanel.add(dischargeBtn, gbc);

        add(formPanel, BorderLayout.CENTER);

        loadPatientIds();
        setVisible(true);
    }

    // Helper to add read-only fields
    private JLabel addReadOnlyField(String label, Font labelFont, Font fieldFont, JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel(label) {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JLabel field = new JLabel("-");
        field.setFont(fieldFont);
        panel.add(field, gbc);
        return field;
    }

    // Load all ADMITTED patients (who don't have a checkout time)
    private void loadPatientIds() {
        try {
            conn c = new conn();
            // ================== LOGIC CHANGE ==================
            // Only select patients who are currently admitted (check_out_time IS NULL)
            String query = "SELECT patient_ID, full_name FROM patients WHERE check_out_time IS NULL AND room_number IS NOT NULL";
            ResultSet rs = c.connection.createStatement().executeQuery(query);
            
            patientIdDropdown.addItem("Select a patient...");
            patientMap.clear();

            while (rs.next()) {
                int id = rs.getInt("patient_ID");
                String name = rs.getString("full_name");
                String item = "ID: " + id + " - " + name;
                
                patientIdDropdown.addItem(item);
                patientMap.put(item, id);
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Fetch data when a patient is selected
    private void onPatientSelect() {
        if (patientIdDropdown.getSelectedIndex() <= 0) {
            clearFields();
            return;
        }

        String selectedItem = (String) patientIdDropdown.getSelectedItem();
        int patientId = patientMap.get(selectedItem);

        try {
            conn c = new conn();
            String query = "SELECT p.*, r.price, r.room_type " +
                           "FROM patients p " +
                           "JOIN rooms r ON p.room_number = r.room_number " +
                           "WHERE p.patient_ID = " + patientId;
            ResultSet rs = c.connection.createStatement().executeQuery(query);

            if (rs.next()) {
                String checkInTimeStr = rs.getString("check_in_time");
                selectedPatientRoom = rs.getString("room_number");
                int roomPrice = rs.getInt("price");
                int deposit = rs.getInt("deposit");
                String paymentStatus = rs.getString("payment_status");

                // Fill patient info
                nameField.setText(rs.getString("full_name"));
                contactField.setText(rs.getString("contact"));
                roomField.setText(selectedPatientRoom + " (" + rs.getString("room_type") + ")");
                checkInField.setText(checkInTimeStr);
                depositField.setText("Rs. " + deposit);
                roomPriceField.setText("Rs. " + roomPrice);

                // --- Calculate Bill ---
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                LocalDateTime checkInTime = LocalDateTime.parse(checkInTimeStr, formatter);
                LocalDateTime now = LocalDateTime.now();

                // Calculate days stayed. Even 1 minute counts as 1 day.
                long daysStayed = ChronoUnit.DAYS.between(checkInTime.toLocalDate(), now.toLocalDate()) + 1;
                daysField.setText(String.valueOf(daysStayed));

                int totalRoomCharge = (int) daysStayed * roomPrice;
                finalBillAmount = totalRoomCharge - deposit;

                // Update bill label based on final amount
                if (finalBillAmount > 0) {
                    billLabel.setText("Rs. " + finalBillAmount + "  (Room: " + totalRoomCharge + " - Deposit: " + deposit + ")");
                    paymentBtn.setText("Mark as Paid");
                    paymentBtn.setBackground(new Color(0, 150, 0)); // Green
                } else if (finalBillAmount < 0) {
                    billLabel.setText("Rs. " + finalBillAmount + " (Refund Due) (Room: " + totalRoomCharge + " - Deposit: " + deposit + ")");
                    paymentBtn.setText("Mark as Refunded");
                    paymentBtn.setBackground(new Color(0, 100, 200)); // Blue
                } else {
                    billLabel.setText("Rs. 0 (Settled) (Room: " + totalRoomCharge + " - Deposit: " + deposit + ")");
                    paymentBtn.setText("Settled");
                }
                
                // --- Handle Payment Status ---
                updatePaymentStatus(paymentStatus);
                
                // Handle case where bill is exactly 0
                if(finalBillAmount == 0) {
                    updatePaymentStatus("Paid"); // Automatically settled
                }

            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patient data.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper to update UI based on payment status
    private void updatePaymentStatus(String status) {
         if ("Paid".equalsIgnoreCase(status) || "Refunded".equalsIgnoreCase(status)) {
            paymentStatusLabel.setText(status);
            paymentStatusLabel.setForeground(new Color(0, 100, 0)); // Green
            paymentBtn.setEnabled(false);
            dischargeBtn.setEnabled(true);
            if(status.equalsIgnoreCase("Refunded")) {
                 paymentBtn.setText("Refunded");
                 paymentBtn.setBackground(new Color(0, 100, 200));
            } else {
                 paymentBtn.setText("Paid");
                 paymentBtn.setBackground(new Color(0, 150, 0));
            }
        } else {
            paymentStatusLabel.setText("Pending");
            paymentStatusLabel.setForeground(Color.RED);
            paymentBtn.setEnabled(true);
            dischargeBtn.setEnabled(false);
        }
    }

    // Set payment status in DB
    private void onPayment() {
        if (patientIdDropdown.getSelectedIndex() <= 0) return;
        
        String newStatus = (finalBillAmount < 0) ? "Refunded" : "Paid";
        int patientId = patientMap.get((String) patientIdDropdown.getSelectedItem());

        try {
            conn c = new conn();
            String query = "UPDATE patients SET payment_status = ?, total_bill = ? WHERE patient_ID = ?";
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, finalBillAmount);
            pstmt.setInt(3, patientId);
            
            pstmt.executeUpdate();
            c.connection.close();
            
            updatePaymentStatus(newStatus); // Update UI
            JOptionPane.showMessageDialog(this, "Payment status updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating payment status.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Discharge the patient
    private void onDischarge() {
        if (patientIdDropdown.getSelectedIndex() <= 0 || selectedPatientRoom == null) return;

        int patientId = patientMap.get((String) patientIdDropdown.getSelectedItem());
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to discharge this patient?\nThis will free up their room.",
            "Confirm Discharge", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Connection conn = null;
        try {
            conn = new conn().connection;
            // Start transaction
            conn.setAutoCommit(false);

            // ================== LOGIC CHANGE ==================
            // We NO LONGER set patients.room_number to NULL.
            // We ONLY set the check_out_time. This preserves the history.
            // 1. Update Patient: Set check_out_time
            String updatePatientQuery = "UPDATE patients SET check_out_time = ? WHERE patient_ID = ?";
            PreparedStatement pstmtPatient = conn.prepareStatement(updatePatientQuery);
            
            // Get current timestamp
            String checkOutTimestamp = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            pstmtPatient.setString(1, checkOutTimestamp);
            pstmtPatient.setInt(2, patientId);
            pstmtPatient.executeUpdate();

            // 2. Update Room: Set availability to "Available"
            String updateRoomQuery = "UPDATE rooms SET availability = 'Available' WHERE room_number = ?";
            PreparedStatement pstmtRoom = conn.prepareStatement(updateRoomQuery);
            pstmtRoom.setString(1, selectedPatientRoom);
            pstmtRoom.executeUpdate();

            // If both commands succeed, commit the transaction
            conn.commit();
            
            JOptionPane.showMessageDialog(this, "Patient discharged successfully!");
            
            // Reload the form
            clearFields();
            loadPatientIds();

        } catch (SQLException ex) {
            ex.printStackTrace();
            try {
                if (conn != null) conn.rollback(); // Rollback on error
            } catch (SQLException se) {
                se.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Error discharging patient. Transaction rolled back.", "Database Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
    }

    // Clear all fields
    private void clearFields() {
        patientIdDropdown.setSelectedIndex(0);
        nameField.setText("-");
        contactField.setText("-");
        roomField.setText("-");
        checkInField.setText("-");
        roomPriceField.setText("-");
        depositField.setText("-");
        daysField.setText("-");
        billLabel.setText("Rs. 0");
        paymentStatusLabel.setText("Pending");
        paymentStatusLabel.setForeground(Color.RED);
        paymentBtn.setText("Mark as Paid");
        paymentBtn.setBackground(new Color(0, 150, 0));
        paymentBtn.setEnabled(false);
        dischargeBtn.setEnabled(false);
        selectedPatientRoom = null;
        finalBillAmount = 0;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            dispose();
            new ReceptionPage();
        } else if (e.getSource() == loadBtn) {
            onPatientSelect();
        } else if (e.getSource() == paymentBtn) {
            onPayment();
        } else if (e.getSource() == dischargeBtn) {
            onDischarge();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DischargePage::new);
    }
}