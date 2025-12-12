package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class UpdatePatientPage extends JFrame implements ActionListener {

    JComboBox<String> patientIdDropdown, newRoomDropdown, verificationIdDropdown;
    JTextField idNumberField, nameField, dobField, contactField, depositField;
    JRadioButton maleBtn, femaleBtn, otherBtn;
    ButtonGroup genderGroup;
    JLabel currentRoomLabel, billLabel, paymentStatusLabel;
    JButton dashboardBtn, loadBtn, updateBtn;

    Map<String, Integer> patientMap = new HashMap<>();
    Map<String, String> availableRoomMap = new HashMap<>();
    String selectedPatientOldRoom = null;
    boolean isPatientDischarged = false;

    public UpdatePatientPage() {
        // ===== FRAME SETTINGS =====
        setTitle("Update Patient Details - Reception Dashboard");
        setSize(1000, 800);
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
        // ... (Dashboard button styling) ...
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
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        int row = 0;

        // --- Select Patient ID ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Select Patient ID:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        patientIdDropdown = new JComboBox<>();
        patientIdDropdown.setFont(fieldFont);
        formPanel.add(patientIdDropdown, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1;
        loadBtn = new JButton("Load Data");
        loadBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loadBtn.addActionListener(this);
        formPanel.add(loadBtn, gbc);
        row++;

        // --- Separator ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        formPanel.add(new JSeparator(), gbc);
        row++;

        // --- Left Column (Patient Info) ---
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Full Name:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        nameField = new JTextField();
        nameField.setFont(fieldFont);
        formPanel.add(nameField, gbc);
        
        // --- Right Column (Billing/Room Info) ---
        gbc.gridx = 2;
        formPanel.add(new JLabel("Current Room:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 3;
        currentRoomLabel = new JLabel("-");
        currentRoomLabel.setFont(fieldFont);
        formPanel.add(currentRoomLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Verification ID:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        verificationIdDropdown = new JComboBox<>(new String[]{"Aadhar Card", "Voter ID", "Passport", "Driving License"});
        verificationIdDropdown.setFont(fieldFont);
        formPanel.add(verificationIdDropdown, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Final Bill:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 3;
        billLabel = new JLabel("-");
        billLabel.setFont(fieldFont);
        formPanel.add(billLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("ID Number:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        idNumberField = new JTextField();
        idNumberField.setFont(fieldFont);
        formPanel.add(idNumberField, gbc);

        gbc.gridx = 2;
        formPanel.add(new JLabel("Payment Status:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 3;
        paymentStatusLabel = new JLabel("-");
        paymentStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formPanel.add(paymentStatusLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Date of Birth:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        dobField = new JTextField("DD/MM/YYYY");
        dobField.setFont(fieldFont);
        formPanel.add(dobField, gbc);
        
        gbc.gridx = 2;
        formPanel.add(new JLabel("Assign New Room:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 3;
        newRoomDropdown = new JComboBox<>();
        newRoomDropdown.setFont(fieldFont);
        formPanel.add(newRoomDropdown, gbc);
        row++;
        
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Contact Number:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        contactField = new JTextField();
        contactField.setFont(fieldFont);
        formPanel.add(contactField, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Gender:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.setBackground(Color.WHITE);
        maleBtn = new JRadioButton("Male");
        femaleBtn = new JRadioButton("Female");
        otherBtn = new JRadioButton("Other");
        genderGroup = new ButtonGroup();
        genderGroup.add(maleBtn); genderGroup.add(femaleBtn); genderGroup.add(otherBtn);
        genderPanel.add(maleBtn); genderPanel.add(femaleBtn); genderPanel.add(otherBtn);
        formPanel.add(genderPanel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Deposit:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        depositField = new JTextField();
        depositField.setFont(fieldFont);
        formPanel.add(depositField, gbc);
        row++;

        // --- Separator ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        formPanel.add(new JSeparator(), gbc);
        row++;

        // --- Update Button ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        updateBtn = new JButton("Update Patient Details");
        updateBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        updateBtn.setBackground(new Color(0, 100, 200));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setEnabled(false);
        updateBtn.addActionListener(this);
        formPanel.add(updateBtn, gbc);

        add(formPanel, BorderLayout.CENTER);

        loadPatientIds();
        loadAvailableRooms();
        enableForm(false);
        setVisible(true);
    }
    
    // Enable or disable all form fields
    private void enableForm(boolean enabled) {
        nameField.setEnabled(enabled);
        verificationIdDropdown.setEnabled(enabled);
        idNumberField.setEnabled(enabled);
        dobField.setEnabled(enabled);
        contactField.setEnabled(enabled);
        maleBtn.setEnabled(enabled);
        femaleBtn.setEnabled(enabled);
        otherBtn.setEnabled(enabled);
        depositField.setEnabled(enabled);
        newRoomDropdown.setEnabled(enabled);
        updateBtn.setEnabled(enabled);
    }

    // Load ALL patients (admitted and discharged)
    private void loadPatientIds() {
        try {
            conn c = new conn();
            String query = "SELECT patient_ID, full_name FROM patients ORDER BY patient_ID";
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
    
    // Load only AVAILABLE rooms
    private void loadAvailableRooms() {
        try {
            conn c = new conn();
            String query = "SELECT room_number, room_type, price FROM rooms WHERE availability = 'Available' ORDER BY room_number";
            ResultSet rs = c.connection.createStatement().executeQuery(query);
            
            newRoomDropdown.addItem("No Change");
            availableRoomMap.clear();

            while (rs.next()) {
                String roomNum = rs.getString("room_number");
                String roomType = rs.getString("room_type");
                int price = rs.getInt("price");
                String item = roomNum + " (" + roomType + " - Rs." + price + ")";
                
                newRoomDropdown.addItem(item);
                availableRoomMap.put(item, roomNum);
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
        
        isPatientDischarged = false; // Reset status
        String selectedItem = (String) patientIdDropdown.getSelectedItem();
        int patientId = patientMap.get(selectedItem);

        try {
            conn c = new conn();
            // ================== LOGIC CHANGE ==================
            // Query is now simpler, just joins for room type
            String query = "SELECT p.*, r.room_type " +
                           "FROM patients p " +
                           "LEFT JOIN rooms r ON p.room_number = r.room_number " +
                           "WHERE p.patient_ID = " + patientId;
            ResultSet rs = c.connection.createStatement().executeQuery(query);

            if (rs.next()) {
                // Fill basic info
                nameField.setText(rs.getString("full_name"));
                verificationIdDropdown.setSelectedItem(rs.getString("verification_id"));
                idNumberField.setText(rs.getString("id_number"));
                dobField.setText(rs.getString("dob"));
                contactField.setText(rs.getString("contact"));
                depositField.setText(String.valueOf(rs.getInt("deposit")));

                // Set gender
                String gender = rs.getString("gender");
                if (gender != null) {
                    if (gender.equals("Male")) maleBtn.setSelected(true);
                    else if (gender.equals("Female")) femaleBtn.setSelected(true);
                    else if (gender.equals("Other")) otherBtn.setSelected(true);
                    else genderGroup.clearSelection();
                } else {
                    genderGroup.clearSelection();
                }

                // Store old room
                selectedPatientOldRoom = rs.getString("room_number");
                if (selectedPatientOldRoom != null) {
                    currentRoomLabel.setText(selectedPatientOldRoom + " (" + rs.getString("room_type") + ")");
                } else {
                    currentRoomLabel.setText("N/A");
                }
                
                // Set billing info
                billLabel.setText("Rs. " + rs.getInt("total_bill"));
                String paymentStatus = rs.getString("payment_status");
                paymentStatusLabel.setText(paymentStatus);
                if ("Paid".equalsIgnoreCase(paymentStatus) || "Refunded".equalsIgnoreCase(paymentStatus)) {
                    paymentStatusLabel.setForeground(new Color(0, 100, 0));
                } else {
                    paymentStatusLabel.setForeground(Color.RED);
                }

                // ================== LOGIC CHANGE ==================
                // Check if patient is discharged
                if (rs.getString("check_out_time") != null) {
                    isPatientDischarged = true;
                    paymentStatusLabel.setText("Discharged");
                    paymentStatusLabel.setForeground(Color.GRAY);
                    enableForm(false); // Disable form for discharged patient
                    updateBtn.setText("Patient is Discharged (Read-Only)");
                } else {
                    isPatientDischarged = false;
                    enableForm(true); // Enable form for admitted patient
                    updateBtn.setText("Update Patient Details");
                }
                
                newRoomDropdown.setSelectedIndex(0); // Reset room selection
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading patient data.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Update patient details
    private void onUpdate() {
        if (patientIdDropdown.getSelectedIndex() <= 0 || isPatientDischarged) return;

        int patientId = patientMap.get((String) patientIdDropdown.getSelectedItem());

        // Get all form values
        String name = nameField.getText();
        String verId = (String) verificationIdDropdown.getSelectedItem();
        String idNum = idNumberField.getText();
        String dob = dobField.getText();
        String contact = contactField.getText();
        String deposit = depositField.getText();
        String gender = null;
        if (maleBtn.isSelected()) gender = "Male";
        else if (femaleBtn.isSelected()) gender = "Female";
        else if (otherBtn.isSelected()) gender = "Other";

        // Check new room selection
        String newRoomSelection = (String) newRoomDropdown.getSelectedItem();
        String newRoomNum = null;
        if (newRoomDropdown.getSelectedIndex() > 0) {
            newRoomNum = availableRoomMap.get(newRoomSelection);
        }

        Connection conn = null;
        try {
            conn = new conn().connection;
            // Start transaction
            conn.setAutoCommit(false);
            
            // 1. Update Patient Details
            String updatePatientQuery = "UPDATE patients SET " +
                                        "full_name = ?, verification_id = ?, id_number = ?, dob = ?, " +
                                        "gender = ?, contact = ?, deposit = ?, room_number = ? " +
                                        "WHERE patient_ID = ?";
            PreparedStatement pstmtPatient = conn.prepareStatement(updatePatientQuery);
            pstmtPatient.setString(1, name);
            pstmtPatient.setString(2, verId);
            pstmtPatient.setString(3, idNum);
            pstmtPatient.setString(4, dob);
            pstmtPatient.setString(5, gender);
            pstmtPatient.setString(6, contact);
            pstmtPatient.setInt(7, Integer.parseInt(deposit));
            // If new room is selected, use it. Otherwise, keep the old room.
            pstmtPatient.setString(8, (newRoomNum != null) ? newRoomNum : selectedPatientOldRoom);
            pstmtPatient.setInt(9, patientId);
            pstmtPatient.executeUpdate();

            // 2. Handle Room Transfer (if a new room was selected)
            if (newRoomNum != null) {
                // 2a. Set NEW room to Occupied
                String updateNewRoomQuery = "UPDATE rooms SET availability = 'Occupied' WHERE room_number = ?";
                PreparedStatement pstmtNewRoom = conn.prepareStatement(updateNewRoomQuery);
                pstmtNewRoom.setString(1, newRoomNum);
                pstmtNewRoom.executeUpdate();

                // 2b. Set OLD room (if one existed) to Available
                if (selectedPatientOldRoom != null) {
                    String updateOldRoomQuery = "UPDATE rooms SET availability = 'Available' WHERE room_number = ?";
                    PreparedStatement pstmtOldRoom = conn.prepareStatement(updateOldRoomQuery);
                    pstmtOldRoom.setString(1, selectedPatientOldRoom);
                    pstmtOldRoom.executeUpdate();
                }
            }

            // If all commands succeed, commit the transaction
            conn.commit();
            
            JOptionPane.showMessageDialog(this, "Patient details updated successfully!");
            
            // Reload data
            loadAvailableRooms(); // Refresh room list
            onPatientSelect(); // Refresh patient data in form

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Deposit.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            ex.printStackTrace();
            try {
                if (conn != null) conn.rollback(); // Rollback on error
            } catch (SQLException se) {
                se.printStackTrace();
            }
            JOptionPane.showMessageDialog(this, "Error updating patient. Transaction rolled back.", "Database Error", JOptionPane.ERROR_MESSAGE);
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
        nameField.setText("");
        verificationIdDropdown.setSelectedIndex(0);
        idNumberField.setText("");
        dobField.setText("DD/MM/YYYY");
        contactField.setText("");
        depositField.setText("");
        genderGroup.clearSelection();
        currentRoomLabel.setText("-");
        billLabel.setText("-");
        paymentStatusLabel.setText("-");
        newRoomDropdown.setSelectedIndex(0);
        selectedPatientOldRoom = null;
        isPatientDischarged = false;
        enableForm(false);
        updateBtn.setText("Update Patient Details");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            dispose();
            new ReceptionPage();
        } else if (e.getSource() == loadBtn) {
            onPatientSelect();
        } else if (e.getSource() == updateBtn) {
            onUpdate();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(UpdatePatientPage::new);
    }
}