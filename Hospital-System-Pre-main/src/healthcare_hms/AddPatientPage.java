package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet; // Import ResultSet
import java.sql.Connection; // Import Connection
import java.text.SimpleDateFormat;
import java.util.Date;

public class AddPatientPage extends JFrame implements ActionListener {

    JComboBox<String> verificationIdDropdown, roomDropdown;
    JTextField idNumberField, nameField, dobField, contactField, depositField;
    JLabel dateTimeLabel;
    JRadioButton maleBtn, femaleBtn, otherBtn;
    JButton submitBtn, dashboardBtn;

    public AddPatientPage() {
        // ===== FRAME SETTINGS =====
        setTitle("Add Patient - Reception Dashboard");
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

        dashboardBtn = new JButton("Dashboard") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g);
                g2.dispose();
            }
        };
        dashboardBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dashboardBtn.setBackground(new Color(255, 140, 0));
        dashboardBtn.setForeground(Color.WHITE);
        dashboardBtn.setFocusPainted(false);
        dashboardBtn.setContentAreaFilled(false);
        dashboardBtn.setOpaque(false);
        dashboardBtn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        dashboardBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dashboardBtn.addActionListener(e -> {
            dispose();
            new ReceptionPage(); // Redirect to reception dashboard
        });

        navBar.add(dashboardBtn, BorderLayout.EAST);
        add(navBar, BorderLayout.NORTH);

        // ===== MAIN PANEL (Image section removed for brevity, assuming it's the same) =====
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // ... (Your image/text code for 'addpatient.jpg' goes here) ...

        // ===== FORM PANEL =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        int row = 0;

        // ... (All form fields from verificationIdDropdown to depositField are the same) ...
        // Verification ID Dropdown
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Verification ID:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        verificationIdDropdown = new JComboBox<>(new String[]{"Aadhar Card", "Voter ID", "Passport", "Driving License"});
        verificationIdDropdown.setFont(fieldFont);
        formPanel.add(verificationIdDropdown, gbc);
        row++;

        // ID Number
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("ID Number:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        idNumberField = new JTextField();
        idNumberField.setFont(fieldFont);
        formPanel.add(idNumberField, gbc);
        row++;

        // Full Name
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Full Name:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        nameField = new JTextField();
        nameField.setFont(fieldFont);
        formPanel.add(nameField, gbc);
        row++;

        // DOB
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Date of Birth:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        dobField = new JTextField("DD/MM/YYYY");
        dobField.setFont(fieldFont);
        formPanel.add(dobField, gbc);
        row++;

        // Gender
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Gender:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genderPanel.setBackground(Color.WHITE);
        maleBtn = new JRadioButton("Male");
        femaleBtn = new JRadioButton("Female");
        otherBtn = new JRadioButton("Other");
        maleBtn.setBackground(Color.WHITE);
        femaleBtn.setBackground(Color.WHITE);
        otherBtn.setBackground(Color.WHITE);
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleBtn); genderGroup.add(femaleBtn); genderGroup.add(otherBtn);
        genderPanel.add(maleBtn); genderPanel.add(femaleBtn); genderPanel.add(otherBtn);
        formPanel.add(genderPanel, gbc);
        row++;

        // Contact Number
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Contact Number:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        contactField = new JTextField();
        contactField.setFont(fieldFont);
        contactField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); }
        });
        formPanel.add(contactField, gbc);
        row++;

        // Date & Time (auto)
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Date & Time:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        dateTimeLabel = new JLabel();
        dateTimeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        dateTimeLabel.setForeground(new Color(0, 102, 51));
        formPanel.add(dateTimeLabel, gbc);
        startClock();
        row++;

        // Deposit
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Deposit:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        depositField = new JTextField();
        depositField.setFont(fieldFont);
        depositField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); }
        });
        formPanel.add(depositField, gbc);
        row++;

        // ===== MODIFIED Room Allotment Dropdown =====
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Available Rooms:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        roomDropdown = new JComboBox<>(); // Create empty dropdown
        roomDropdown.setFont(fieldFont);
        formPanel.add(roomDropdown, gbc);
        row++;

        // Submit Button
        gbc.gridx = 0; gbc.gridy = row + 1; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        submitBtn = new JButton("Submit");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        // ... (Same styling as before) ...
        submitBtn.setBackground(new Color(255, 180, 0));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        submitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        submitBtn.addActionListener(this);
        formPanel.add(submitBtn, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel, BorderLayout.CENTER);

        // Load available rooms from the database
        loadAvailableRooms();
        
        setVisible(true);
    }

    // Real-time clock
    private void startClock() {
        // ... (Same as before) ...
        Timer timer = new Timer(1000, e -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            dateTimeLabel.setText(sdf.format(new Date()));
        });
        timer.start();
    }

    /**
     * NEW METHOD
     * Fetches available room numbers from the 'rooms' table and populates the dropdown.
     */
    private void loadAvailableRooms() {
        try {
            conn c = new conn();
            String query = "SELECT room_number FROM rooms WHERE availability = 'Available' ORDER BY room_number";
            ResultSet rs = c.connection.createStatement().executeQuery(query);

            roomDropdown.addItem("--- Select an Available Room ---");
            while (rs.next()) {
                roomDropdown.addItem(rs.getString("room_number"));
            }
            c.connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading available rooms.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * MODIFIED ACTIONPERFORMED
     * This now uses a transaction to update both 'patients' and 'rooms' tables.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitBtn) {
            
            // 1. Get all values from the form
            String verificationId = (String) verificationIdDropdown.getSelectedItem();
            String idNumber = idNumberField.getText();
            String name = nameField.getText();
            String dob = dobField.getText();
            String gender = null;
            if (maleBtn.isSelected()) gender = "Male";
            else if (femaleBtn.isSelected()) gender = "Female";
            else if (otherBtn.isSelected()) gender = "Other";
            
            String contact = contactField.getText();
            String dateTime = dateTimeLabel.getText();
            String deposit = depositField.getText();
            String roomNumber = (String) roomDropdown.getSelectedItem(); // This is now a room number (e.g., "101")

            // Basic validation
            if (idNumber.isEmpty() || name.isEmpty() || dob.isEmpty() || gender == null || contact.isEmpty() || deposit.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (roomNumber.equals("--- Select an Available Room ---")) {
                JOptionPane.showMessageDialog(this, "Please select an available room for the patient.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = null;
            try {
                conn c = new conn();
                conn = c.connection;
                
                // Start a transaction
                conn.setAutoCommit(false);

                // Query 1: Insert the patient
                // Note: We are inserting into 'room_number', not 'room_type'
                String queryPatient = "INSERT INTO patients (verification_id, id_number, full_name, dob, gender, contact, check_in_time, deposit, room_number) " +
                                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                
                PreparedStatement pstmtPatient = conn.prepareStatement(queryPatient);
                pstmtPatient.setString(1, verificationId);
                pstmtPatient.setString(2, idNumber);
                pstmtPatient.setString(3, name);
                pstmtPatient.setString(4, dob);
                pstmtPatient.setString(5, gender);
                pstmtPatient.setString(6, contact);
                pstmtPatient.setString(7, dateTime);
                pstmtPatient.setInt(8, Integer.parseInt(deposit));
                pstmtPatient.setString(9, roomNumber); // Save the room number
                
                pstmtPatient.executeUpdate();

                // Query 2: Update the room status to 'Occupied'
                String queryRoom = "UPDATE rooms SET availability = 'Occupied' WHERE room_number = ?";
                PreparedStatement pstmtRoom = conn.prepareStatement(queryRoom);
                pstmtRoom.setString(1, roomNumber);
                
                pstmtRoom.executeUpdate();

                // If both queries succeed, commit the transaction
                conn.commit();
                
                JOptionPane.showMessageDialog(this, "Patient added successfully and Room " + roomNumber + " is now occupied!");
                
                // Refresh the page
                setVisible(false);
                new AddPatientPage();

            } catch (NumberFormatException nfe) {
                 JOptionPane.showMessageDialog(this, "Please enter a valid number for Deposit.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                ex.printStackTrace();
                try {
                    if (conn != null) {
                        conn.rollback(); // Rollback transaction if anything fails
                        JOptionPane.showMessageDialog(this, "Transaction failed. No data was saved.", "Database Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException se) {
                    se.printStackTrace();
                }
                JOptionPane.showMessageDialog(this, "Error saving patient: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                try {
                    if (conn != null) {
                        conn.setAutoCommit(true); // Reset auto-commit
                        conn.close(); // Close the connection
                    }
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AddPatientPage::new);
    }
}