package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

public class AppointmentPage extends JFrame implements ActionListener {

    private static final int MAX_APPOINTMENTS_PER_DAY = 8; // Business rule

    JComboBox<String> patientDropdown, specializationDropdown, doctorDropdown;
    JTextField dateField;
    JButton dashboardBtn, checkBtn, bookBtn;
    JLabel statusLabel, doctorFeeLabel, workDaysLabel;

    Map<String, Integer> patientMap = new HashMap<>();
    Map<String, Integer> doctorMap = new HashMap<>();
    Map<String, String> doctorWorkDays = new HashMap<>();

    public AppointmentPage() {
        // ===== FRAME SETTINGS =====
        setTitle("Book Appointment - Reception Dashboard");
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

        // --- Patient Selection ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Select Patient:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        patientDropdown = new JComboBox<>();
        patientDropdown.setFont(fieldFont);
        formPanel.add(patientDropdown, gbc);
        row++;

        // --- Specialization Selection ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Specialization:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        specializationDropdown = new JComboBox<>();
        specializationDropdown.setFont(fieldFont);
        specializationDropdown.addActionListener(this); // To update doctors
        formPanel.add(specializationDropdown, gbc);
        row++;

        // --- Doctor Selection ---
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Select Doctor:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        doctorDropdown = new JComboBox<>();
        doctorDropdown.setFont(fieldFont);
        doctorDropdown.addActionListener(this); // To show doctor details
        formPanel.add(doctorDropdown, gbc);
        row++;
        
        // --- Doctor Details (Read-only) ---
        gbc.gridx = 1; gbc.gridy = row; gbc.gridwidth = 1;
        doctorFeeLabel = new JLabel("Fee: -");
        doctorFeeLabel.setFont(fieldFont);
        formPanel.add(doctorFeeLabel, gbc);
        
        gbc.gridx = 2; gbc.gridy = row;
        workDaysLabel = new JLabel("Works: -");
        workDaysLabel.setFont(fieldFont);
        formPanel.add(workDaysLabel, gbc);
        row++;

        // --- Appointment Date ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Appointment Date:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1;
        dateField = new JTextField();
        dateField.setFont(fieldFont);
        formPanel.add(dateField, gbc);
        gbc.gridx = 2;
        // ================== UPDATED HELPER TEXT ==================
        formPanel.add(new JLabel("YYYY-MM-DD (Today or future)") {{ setFont(new Font("Segoe UI", Font.ITALIC, 14)); }}, gbc);
        // =======================================================
        row++;

        // --- Separator & Buttons ---
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        formPanel.add(new JSeparator(), gbc);
        row++;
        
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 3;
        statusLabel = new JLabel("Please enter all details to check availability.");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusLabel.setForeground(Color.BLUE);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        formPanel.add(statusLabel, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        checkBtn = new JButton("Check Availability");
        checkBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        checkBtn.setBackground(new Color(0, 100, 200));
        checkBtn.setForeground(Color.WHITE);
        checkBtn.addActionListener(this);
        formPanel.add(checkBtn, gbc);

        gbc.gridx = 1; gbc.gridy = row; gbc.gridwidth = 2;
        bookBtn = new JButton("Book Appointment");
        bookBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        bookBtn.setBackground(new Color(0, 150, 0));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setEnabled(false); // Disabled until checked
        bookBtn.addActionListener(this);
        formPanel.add(bookBtn, gbc);
        
        add(formPanel, BorderLayout.CENTER);

        loadPatients();
        loadSpecializations();
        setVisible(true);
    }

    private void loadPatients() {
        try {
            conn c = new conn();
            String query = "SELECT patient_ID, full_name FROM patients WHERE check_out_time IS NULL ORDER BY full_name";
            ResultSet rs = c.connection.createStatement().executeQuery(query);
            
            patientDropdown.addItem("Select a patient...");
            patientMap.clear();

            while (rs.next()) {
                int id = rs.getInt("patient_ID");
                String name = rs.getString("full_name");
                String item = "ID: " + id + " - " + name;
                
                patientDropdown.addItem(item);
                patientMap.put(item, id);
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadSpecializations() {
        try {
            conn c = new conn();
            String query = "SELECT DISTINCT specialization FROM doctors ORDER BY specialization";
            ResultSet rs = c.connection.createStatement().executeQuery(query);
            
            specializationDropdown.addItem("Select specialization...");
            while (rs.next()) {
                specializationDropdown.addItem(rs.getString("specialization"));
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onSpecializationSelect() {
        if (specializationDropdown.getSelectedIndex() <= 0) {
            doctorDropdown.removeAllItems();
            doctorFeeLabel.setText("Fee: -");
            workDaysLabel.setText("Works: -");
            return;
        }

        String specialization = (String) specializationDropdown.getSelectedItem();
        
        try {
            conn c = new conn();
            String query = "SELECT doctor_id, full_name, consultation_fee, work_days FROM doctors WHERE specialization = ?";
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setString(1, specialization);
            
            ResultSet rs = pstmt.executeQuery();
            
            doctorDropdown.removeAllItems();
            doctorMap.clear();
            doctorWorkDays.clear();
            doctorDropdown.addItem("Select a doctor...");

            while (rs.next()) {
                int id = rs.getInt("doctor_id");
                String name = rs.getString("full_name");
                int fee = rs.getInt("consultation_fee");
                String days = rs.getString("work_days");
                
                String item = name + " (Fee: " + fee + ")";
                
                doctorDropdown.addItem(item);
                doctorMap.put(item, id);
                doctorWorkDays.put(item, days);
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onDoctorSelect() {
        if (doctorDropdown.getSelectedIndex() <= 0) {
            doctorFeeLabel.setText("Fee: -");
            workDaysLabel.setText("Works: -");
            return;
        }
        
        String selectedDoctor = (String) doctorDropdown.getSelectedItem();
        int doctorId = doctorMap.get(selectedDoctor);

        try {
            conn c = new conn();
            String query = "SELECT consultation_fee, work_days FROM doctors WHERE doctor_id = ?";
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                doctorFeeLabel.setText("Fee: Rs. " + rs.getInt("consultation_fee"));
                workDaysLabel.setText("Works: " + rs.getString("work_days"));
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onCheckAvailability() {
        bookBtn.setEnabled(false); // Disable by default
        
        // 1. Validate all fields
        if (patientDropdown.getSelectedIndex() <= 0 || doctorDropdown.getSelectedIndex() <= 0) {
            statusLabel.setText("Please select a patient and a doctor.");
            statusLabel.setForeground(Color.RED);
            return;
        }
        
        String dateString = dateField.getText();
        LocalDate appDate;
        try {
            appDate = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            statusLabel.setText("Invalid date format. Use YYYY-MM-DD.");
            statusLabel.setForeground(Color.RED);
            return;
        }
        
        // ================== NEW VALIDATION ==================
        // Check if the date is in the past.
        LocalDate today = LocalDate.now();
        if (appDate.isBefore(today)) {
            statusLabel.setText("Cannot book appointments in the past. Select today or a future date.");
            statusLabel.setForeground(Color.RED);
            return;
        }
        // ================== END VALIDATION ==================
        
        // 2. Get data
        int doctorId = doctorMap.get((String) doctorDropdown.getSelectedItem());
        String workDays = doctorWorkDays.get((String) doctorDropdown.getSelectedItem());
        
        // 3. Check Day of Week
        String dayOfWeek = appDate.getDayOfWeek().toString(); // e.g., MONDAY
        String shortDay = dayOfWeek.substring(0, 1) + dayOfWeek.substring(1, 3).toLowerCase(); // Converts to "Mon", "Tue" etc.
        
        if (!workDays.contains(shortDay)) {
            statusLabel.setText("Doctor is not available on this day. Works on: " + workDays);
            statusLabel.setForeground(Color.RED);
            return;
        }

        // 4. Check if fully booked
        try {
            conn c = new conn();
            String query = "SELECT COUNT(*) as count FROM appointments WHERE doctor_id = ? AND appointment_date = ?";
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setInt(1, doctorId);
            pstmt.setString(2, dateString);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                if (count >= MAX_APPOINTMENTS_PER_DAY) {
                    statusLabel.setText("Doctor is fully booked on this date.");
                    statusLabel.setForeground(Color.RED);
                } else {
                    statusLabel.setText("Available! (" + (MAX_APPOINTMENTS_PER_DAY - count) + " slots left). Click 'Book'.");
                    statusLabel.setForeground(new Color(0, 150, 0));
                    bookBtn.setEnabled(true); // Enable booking!
                }
            }
            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error checking database.");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void onBookAppointment() {
        // Get all data again for safety
        int patientId = patientMap.get((String) patientDropdown.getSelectedItem());
        int doctorId = doctorMap.get((String) doctorDropdown.getSelectedItem());
        String dateString = dateField.getText();

        try {
            conn c = new conn();
            String query = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, status) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);
            pstmt.setString(3, dateString);
            pstmt.setString(4, "Scheduled");
            
            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Appointment booked successfully!");
            
            // Reset form
            statusLabel.setText("Appointment Confirmed.");
            statusLabel.setForeground(Color.BLUE);
            bookBtn.setEnabled(false);
            dateField.setText("");
            
            c.connection.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error booking appointment.", "Database Error", JOptionPane.ERROR_MESSAGE);
            statusLabel.setText("Booking failed. Please try again.");
            statusLabel.setForeground(Color.RED);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == dashboardBtn) {
            dispose();
            new ReceptionPage();
        } else if (e.getSource() == specializationDropdown) {
            onSpecializationSelect();
        } else if (e.getSource() == doctorDropdown) {
            onDoctorSelect();
        } else if (e.getSource() == checkBtn) {
            onCheckAvailability();
        } else if (e.getSource() == bookBtn) {
            onBookAppointment();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AppointmentPage::new);
    }
}