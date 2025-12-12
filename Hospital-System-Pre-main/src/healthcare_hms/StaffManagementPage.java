package healthcare_hms;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class StaffManagementPage extends JFrame {

    // Table
    private JTable staffTable;
    private DefaultTableModel tableModel;

    // Form Fields
    private JTextField nameField, jobField, deptField, contactField, emailField, salaryField, hireDateField, userField;
    private JPasswordField passField;
    private JButton addBtn, updateBtn, clearBtn, dashboardBtn;
    private JLabel staffIdLabel; // To hold the ID of the selected staff member

    public StaffManagementPage() {
        // ===== FRAME SETTINGS =====
        setTitle("Staff Management - Admin Dashboard");
        setSize(1600, 800);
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
        dashboardBtn.addActionListener(e -> {
            dispose();
            new AdminPage();
        });
        navBar.add(dashboardBtn, BorderLayout.EAST);
        add(navBar, BorderLayout.NORTH);

        // ===== MAIN CONTENT (Split: Form on Left, Table on Right) =====
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(450); // Width of the form panel
        splitPane.setOneTouchExpandable(true);
        splitPane.setBorder(null);

        // ===== LEFT PANEL: FORM =====
        JPanel formPanel = createFormPanel();
        splitPane.setLeftComponent(formPanel);

        // ===== RIGHT PANEL: TABLE =====
        JPanel tablePanel = createTablePanel();
        splitPane.setRightComponent(tablePanel);

        add(splitPane, BorderLayout.CENTER);

        // Load data into table
        loadStaffData();
        setVisible(true);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20),
                "Staff Details",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 20),
                new Color(30, 30, 60)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        int row = 0;

        // Staff ID (Hidden)
        staffIdLabel = new JLabel("ID: <New Staff>");
        staffIdLabel.setFont(labelFont);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(staffIdLabel, gbc);
        row++;

        // Full Name
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(new JLabel("Full Name:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        nameField = new JTextField(20); nameField.setFont(fieldFont);
        panel.add(nameField, gbc);
        row++;

        // Job Title
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Job Title:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        jobField = new JTextField(); jobField.setFont(fieldFont);
        panel.add(jobField, gbc);
        row++;

        // Department
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Department:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        deptField = new JTextField(); deptField.setFont(fieldFont);
        panel.add(deptField, gbc);
        row++;

        // Contact
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Contact:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        contactField = new JTextField(); contactField.setFont(fieldFont);
        panel.add(contactField, gbc);
        row++;

        // Email
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Email:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        emailField = new JTextField(); emailField.setFont(fieldFont);
        panel.add(emailField, gbc);
        row++;

        // Salary
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Salary (Rs.):") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        salaryField = new JTextField(); salaryField.setFont(fieldFont);
        panel.add(salaryField, gbc);
        row++;

        // Hire Date
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Hire Date (YYYY-MM-DD):") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        hireDateField = new JTextField(); hireDateField.setFont(fieldFont);
        hireDateField.setText(LocalDate.now().toString());
        panel.add(hireDateField, gbc);
        row++;

        // Username
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Username:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        userField = new JTextField(); userField.setFont(fieldFont);
        panel.add(userField, gbc);
        row++;

        // Password
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Password:") {{ setFont(labelFont); }}, gbc);
        gbc.gridx = 1; gbc.gridy = row;
        passField = new JPasswordField(); passField.setFont(fieldFont);
        panel.add(passField, gbc);
        row++;

        // --- Buttons ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);

        addBtn = new JButton("Add Staff");
        addBtn.setBackground(new Color(0, 150, 0));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(labelFont);
        addBtn.addActionListener(e -> onAddStaff());
        buttonPanel.add(addBtn);

        updateBtn = new JButton("Update Staff");
        updateBtn.setBackground(new Color(0, 100, 200));
        updateBtn.setForeground(Color.WHITE);
        updateBtn.setFont(labelFont);
        updateBtn.setEnabled(false); // Enable only when a row is selected
        updateBtn.addActionListener(e -> onUpdateStaff());
        buttonPanel.add(updateBtn);

        clearBtn = new JButton("Clear");
        clearBtn.setBackground(new Color(200, 200, 200));
        clearBtn.setFont(labelFont);
        clearBtn.addActionListener(e -> clearForm());
        buttonPanel.add(clearBtn);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tableModel = new DefaultTableModel();
        staffTable = new JTable(tableModel);

        staffTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        staffTable.setRowHeight(30);
        staffTable.setGridColor(new Color(220, 220, 220));
        staffTable.setSelectionBackground(new Color(255, 140, 0));
        staffTable.setSelectionForeground(Color.WHITE);
        staffTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JTableHeader header = staffTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setBackground(new Color(30, 30, 60));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(100, 40));

        // --- Row Click Listener ---
        staffTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = staffTable.getSelectedRow();
                if (selectedRow != -1) { // -1 means no row is selected
                    onRowSelect(selectedRow);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(staffTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadStaffData() {
        // Clear existing table data
        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);

        try {
            conn c = new conn();
            String query = "SELECT staff_id, full_name, job_title, department, contact, email, salary, hire_date, username FROM staff";
            ResultSet rs = c.connection.createStatement().executeQuery(query);

            // Get metadata
            int columnCount = rs.getMetaData().getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                tableModel.addColumn(rs.getMetaData().getColumnLabel(i));
            }

            // Get data
            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                tableModel.addRow(row);
            }
            
            // Set preferred column widths
            staffTable.getColumnModel().getColumn(0).setPreferredWidth(60);  // ID
            staffTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Name
            staffTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Job
            staffTable.getColumnModel().getColumn(3).setPreferredWidth(120); // Dept
            staffTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Contact
            staffTable.getColumnModel().getColumn(5).setPreferredWidth(180); // Email
            staffTable.getColumnModel().getColumn(6).setPreferredWidth(80);  // Salary
            staffTable.getColumnModel().getColumn(7).setPreferredWidth(100); // Hire Date
            staffTable.getColumnModel().getColumn(8).setPreferredWidth(100); // Username

            c.connection.close();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading staff data.", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRowSelect(int row) {
        staffIdLabel.setText("ID: " + tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        jobField.setText(tableModel.getValueAt(row, 2).toString());
        deptField.setText(tableModel.getValueAt(row, 3).toString());
        contactField.setText(tableModel.getValueAt(row, 4).toString());
        emailField.setText(tableModel.getValueAt(row, 5).toString());
        salaryField.setText(tableModel.getValueAt(row, 6).toString());
        hireDateField.setText(tableModel.getValueAt(row, 7).toString());
        userField.setText(tableModel.getValueAt(row, 8).toString());
        
        passField.setText(""); // Don't show password. Only set if new.
        
        addBtn.setEnabled(false);
        updateBtn.setEnabled(true);
    }

    private void clearForm() {
        staffIdLabel.setText("ID: <New Staff>");
        nameField.setText("");
        jobField.setText("");
        deptField.setText("");
        contactField.setText("");
        emailField.setText("");
        salaryField.setText("");
        hireDateField.setText(LocalDate.now().toString());
        userField.setText("");
        passField.setText("");
        
        addBtn.setEnabled(true);
        updateBtn.setEnabled(false);
        staffTable.clearSelection();
    }

    private void onAddStaff() {
        try {
            // Validate and parse data
            String name = nameField.getText();
            String job = jobField.getText();
            String dept = deptField.getText();
            String contact = contactField.getText();
            String email = emailField.getText();
            int salary = Integer.parseInt(salaryField.getText());
            Date hireDate = Date.valueOf(hireDateField.getText());
            String username = userField.getText();
            String password = new String(passField.getPassword());
            
            if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Full Name, Username, and Password are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            conn c = new conn();
            String query = "INSERT INTO staff (full_name, job_title, department, contact, email, salary, hire_date, username, password) " +
                           "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setString(1, name);
            pstmt.setString(2, job);
            pstmt.setString(3, dept);
            pstmt.setString(4, contact);
            pstmt.setString(5, email);
            pstmt.setInt(6, salary);
            pstmt.setDate(7, hireDate);
            pstmt.setString(8, username);
            pstmt.setString(9, password); // Store plain text (as designed)

            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Staff Added Successfully!");
            c.connection.close();
            
            loadStaffData(); // Refresh table
            clearForm();     // Clear form
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Salary.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Please use YYYY-MM-DD format for Hire Date.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // MySQL error code for duplicate entry
                JOptionPane.showMessageDialog(this, "Username or Email already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onUpdateStaff() {
        String staffId = staffIdLabel.getText().replace("ID: ", "");

        try {
            // Validate and parse data
            String name = nameField.getText();
            String job = jobField.getText();
            String dept = deptField.getText();
            String contact = contactField.getText();
            String email = emailField.getText();
            int salary = Integer.parseInt(salaryField.getText());
            Date hireDate = Date.valueOf(hireDateField.getText());
            String username = userField.getText();
            String password = new String(passField.getPassword());
            
            if (name.isEmpty() || username.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Full Name and Username are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            conn c = new conn();
            
            // If password field is empty, don't update it. If it's filled, update it.
            String query;
            if (password.isEmpty()) {
                query = "UPDATE staff SET full_name=?, job_title=?, department=?, contact=?, email=?, salary=?, hire_date=?, username=? WHERE staff_id=?";
            } else {
                query = "UPDATE staff SET full_name=?, job_title=?, department=?, contact=?, email=?, salary=?, hire_date=?, username=?, password=? WHERE staff_id=?";
            }
            
            PreparedStatement pstmt = c.connection.prepareStatement(query);
            pstmt.setString(1, name);
            pstmt.setString(2, job);
            pstmt.setString(3, dept);
            pstmt.setString(4, contact);
            pstmt.setString(5, email);
            pstmt.setInt(6, salary);
            pstmt.setDate(7, hireDate);
            pstmt.setString(8, username);
            
            if (password.isEmpty()) {
                pstmt.setInt(9, Integer.parseInt(staffId));
            } else {
                pstmt.setString(9, password);
                pstmt.setInt(10, Integer.parseInt(staffId));
            }

            pstmt.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Staff Updated Successfully!");
            c.connection.close();
            
            loadStaffData(); // Refresh table
            clearForm();     // Clear form
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Salary.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Please use YYYY-MM-DD format for Hire Date.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // MySQL error code for duplicate entry
                JOptionPane.showMessageDialog(this, "Username or Email already exists.", "Input Error", JOptionPane.ERROR_MESSAGE);
            } else {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StaffManagementPage::new);
    }
}