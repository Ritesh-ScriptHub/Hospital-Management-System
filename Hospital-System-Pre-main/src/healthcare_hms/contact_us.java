package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class contact_us extends JFrame {
    JButton staffLogin, adminLogin, loginBtn;

    public contact_us() {

        // Frame Settings
        setTitle("Health Care Hospital - Contact Us");
        setSize(2000, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(0,0);
        setLayout(new BorderLayout());

        // ========== TOP PANEL ==========
        JPanel topPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(3, 152, 252),
                        getWidth(), getHeight(), new Color(3, 36, 252)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        topPanel.setPreferredSize(new Dimension(950, 80));

        // ====== LEFT SIDE (Hospital Name) ======
        JLabel hospitalName = new JLabel("🏥 Health Care Hospital");
        hospitalName.setFont(new Font("SansSerif", Font.BOLD, 30));
        hospitalName.setForeground(new Color(255, 255, 153));
        hospitalName.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 10));
        topPanel.add(hospitalName, BorderLayout.WEST);

        // ====== CENTER NAVIGATION BUTTONS ======
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 20));
        navPanel.setOpaque(false);

        String[] navItems = {"Home", "About", "Services", "Doctors", "Contact Us"};
        for (String item : navItems) {
            JButton navButton = new JButton(item);
            navButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
            navButton.setForeground(Color.WHITE);
            navButton.setBackground(new Color(0, 102, 204));
            navButton.setFocusPainted(false);
            navButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            navButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            navButton.setContentAreaFilled(false);

            // Hover Effect
            navButton.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    navButton.setForeground(new Color(255, 255, 153)); // light yellow
                    navButton.setFont(navButton.getFont().deriveFont(Font.BOLD, 17f));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    navButton.setForeground(Color.WHITE);
                    navButton.setFont(navButton.getFont().deriveFont(Font.BOLD, 16f));
                }
            });

            // 👉 Page Switching Logic
            navButton.addActionListener(e -> {
                String text = navButton.getText();
                if (text.equals("Home")) {
                    new login();
                    dispose();
                } else if (text.equals("About")) {
                    new about();
                    dispose();
                } 
                // else if (text.equals("Services")) {
                //     new services();
                //     dispose();
                // } 
                //else if (text.equals("Doctors")) {
                //     new doctors();
                //     dispose();
                // }
                 else if (text.equals("Contact Us")) {
                    // Already on Contact Us page; do nothing
                }
            });

            navPanel.add(navButton);
        }

        topPanel.add(navPanel, BorderLayout.CENTER);

        // ====== RIGHT SIDE LOGIN BUTTONS ======
        loginBtn = new JButton("Login") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Create a gradient from blue to purple
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(104, 18, 196), // blue (#2196F3)
                    getWidth(), getHeight(), new Color(104, 18, 196) // purple (#5A3FFF)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); // rounded corners
                super.paintComponent(g);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {
                // No border for a clean look
            }
        };
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 20));
        loginBtn.setForeground(new Color(250, 252, 252));
        loginBtn.setContentAreaFilled(false); // Custom paint handles background
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setOpaque(false);
        loginBtn.setPreferredSize(new Dimension(140, 45)); // Adjust if needed
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        JPanel loginPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        loginPanel.setOpaque(false);
        loginPanel.add(loginBtn);

        // Hidden panel with Staff + Admin login
        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        optionsPanel.setOpaque(false);
        staffLogin = new JButton("Login as Staff");
        adminLogin = new JButton("Login as Admin");
        staffLogin.setVisible(false);
        adminLogin.setVisible(false);
        optionsPanel.add(staffLogin);
        optionsPanel.add(adminLogin);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(loginPanel, BorderLayout.NORTH);
        rightPanel.add(optionsPanel, BorderLayout.SOUTH);

        topPanel.add(rightPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ====== LOGIN ACTIONS ======
        loginBtn.addActionListener(e -> {
            boolean visible = !staffLogin.isVisible();
            staffLogin.setVisible(visible);
            adminLogin.setVisible(visible);
            optionsPanel.revalidate();
            optionsPanel.repaint();
        });

        staffLogin.addActionListener(e -> {
            new loginasStaff();
            dispose();
        });

        adminLogin.addActionListener(e -> {
            new loginasAdmin();
            dispose();
        });

        // ========== CENTER PANEL ==========
        JPanel centerPanel = new JPanel() {
            private Image backgroundImage = new ImageIcon(
                    ClassLoader.getSystemResource("assets/icons/contact.jpg")
            ).getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(17, 18, 18, 200));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        centerPanel.setLayout(null);

        JLabel heading = new JLabel("Contact Us");
        heading.setBounds(70, 80, 800, 80);
        heading.setFont(new Font("SansSerif", Font.BOLD, 60));
        heading.setForeground(new Color(245, 247, 247));
        centerPanel.add(heading);

        JLabel address = new JLabel("📍 Durgapur, Paschim Burdhaman, West Bengal, 713216");
        address.setBounds(90, 190, 800, 40);
        address.setFont(new Font("SansSerif", Font.PLAIN, 24));
        address.setForeground(new Color(245, 247, 247));
        centerPanel.add(address);

        JLabel helpline = new JLabel("☎ Helpline: 0345-XXXXX0");
        helpline.setBounds(90, 250, 400, 40);
        helpline.setFont(new Font("SansSerif", Font.PLAIN, 24));
        helpline.setForeground(new Color(245, 247, 247));
        centerPanel.add(helpline);

        JLabel emergency = new JLabel("🚑 Emergency: 98XXXX00");
        emergency.setBounds(90, 310, 400, 40);
        emergency.setFont(new Font("SansSerif", Font.PLAIN, 24));
        emergency.setForeground(new Color(245, 247, 247));
        centerPanel.add(emergency);

        JLabel mail = new JLabel("✉ Email: info@healthcarehospital.com");
        mail.setBounds(90, 370, 600, 40);
        mail.setFont(new Font("SansSerif", Font.PLAIN, 24));
        mail.setForeground(new Color(245, 247, 247));
        centerPanel.add(mail);

        // Contact Form Section
        JLabel formHeading = new JLabel("Send us a message");
        formHeading.setBounds(780, 150, 400, 35);
        formHeading.setFont(new Font("SansSerif", Font.BOLD, 32));
        formHeading.setForeground(new Color(245, 247, 247));
        centerPanel.add(formHeading);

        JLabel nameLabel = new JLabel("Your Name:");
        nameLabel.setBounds(780, 200, 140, 30);
        nameLabel.setForeground(new Color(245, 247, 247));
        centerPanel.add(nameLabel);

        JTextField nameField = new JTextField();
        nameField.setOpaque(false);
        nameField.setBackground(new Color(0, 0, 0, 0)); // fully transparent background
        nameField.setForeground(Color.WHITE); // Or any color that works on dark background
        nameField.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        nameField.setBounds(900, 200, 320, 30);
        centerPanel.add(nameField);

        JLabel emailLabel = new JLabel("Your Email:");
        emailLabel.setBounds(780, 240, 140, 30);
        emailLabel.setForeground(new Color(245, 247, 247));
        centerPanel.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(900, 240, 320, 30);
        emailField.setOpaque(false);
        emailField.setBackground(new Color(0, 0, 0, 0)); // fully transparent background
        emailField.setForeground(Color.WHITE); // Or any color that works on dark background
        emailField.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        centerPanel.add(emailField);

        JLabel msgLabel = new JLabel("Message:");
        msgLabel.setBounds(780, 280, 140, 30);
        msgLabel.setForeground(new Color(245, 247, 247));
        centerPanel.add(msgLabel);

        JTextArea msgArea = new JTextArea();
        msgArea.setBounds(900, 280, 320, 90);
        msgArea.setOpaque(false);
        msgArea.setBackground(new Color(0, 0, 0, 0)); // fully transparent background
        msgArea.setForeground(Color.WHITE); // Or any color that works on dark background
        msgArea.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        // msgArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        centerPanel.add(msgArea);

        JButton sendBtn = new JButton("Send");
        sendBtn.setBounds(1000, 390, 110, 35);
        sendBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sendBtn.setBackground(new Color(0, 102, 204));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFocusPainted(false);
        centerPanel.add(sendBtn);

        sendBtn.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String message = msgArea.getText();
            if(name.isEmpty() || email.isEmpty() || message.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                // Here, you can add code to actually send/store the message.
                JOptionPane.showMessageDialog(this, "Thank you for contacting us!\nWe will get back to you soon.", "Success", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                emailField.setText("");
                msgArea.setText("");
            }
        });

        add(centerPanel, BorderLayout.CENTER);

        // ========== FOOTER ==========
        JPanel footerPanel = new JPanel(new GridLayout(2, 1));
        footerPanel.setBackground(new Color(0, 51, 102));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel contact = new JLabel(
                "📍 Durgapur, Paschim Burdhaman, West Bengal | ☎ Helpline: 0345-XXXXX0 | 🚑 Emergency: 98XXXX00",
                JLabel.CENTER);
        contact.setForeground(Color.WHITE);
        contact.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JLabel copyright = new JLabel("© 2025 Health Care Hospital. All Rights Reserved.", JLabel.CENTER);
        copyright.setForeground(Color.LIGHT_GRAY);
        copyright.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        footerPanel.add(contact);
        footerPanel.add(copyright);
        add(footerPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(contact_us::new);
    }
}
