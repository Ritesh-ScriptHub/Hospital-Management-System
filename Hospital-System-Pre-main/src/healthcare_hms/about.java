package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class about extends JFrame {

    JButton staffLogin, adminLogin, loginBtn;

    public about() {
        setTitle("Health Care Hospital - About");
        setSize(2000, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(0,0);
        setLayout(new BorderLayout());

        // ========== TOP PANEL (Exact same as in login.java) ==========
        JPanel topPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0, 102, 204),
                        getWidth(), getHeight(), new Color(0, 51, 102)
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

            // Hover effect
            navButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    navButton.setForeground(new Color(255, 255, 153));
                    navButton.setFont(navButton.getFont().deriveFont(Font.BOLD, 17f));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    navButton.setForeground(Color.WHITE);
                    navButton.setFont(navButton.getFont().deriveFont(Font.BOLD, 16f));
                }
            });

            // Page switching
            navButton.addActionListener(e -> {
                switch (item) {
                    case "Home" -> {
                        new login();
                        dispose();
                    }
                    // case "Services" -> {
                    //     new services();
                    //     dispose();
                    // }
                    // case "Doctors" -> {
                    //     new Doctors();
                    //     dispose();
                    // }
                    case "Contact Us" -> {
                        new contact_us();
                        dispose();
                    }
                }
            });

            // Highlight About button
            if (item.equals("About")) {
                navButton.setForeground(new Color(255, 255, 153));
            }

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

        // ====== LOGIN ACTIONS (same as in login.java) ======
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

        // ========== ABOUT PAGE CONTENT ==========
        // ========== UPDATED ABOUT PAGE CONTENT (Modern Style) ==========

        // Main content panel (vertical layout)
        JPanel aboutPanel = new JPanel();
        aboutPanel.setLayout(new BoxLayout(aboutPanel, BoxLayout.Y_AXIS));

        // ====== SECTION 1: About ======
        JPanel aboutSection = new JPanel();
        aboutSection.setBackground(new Color(25, 25, 70)); // deep navy
        aboutSection.setLayout(new BoxLayout(aboutSection, BoxLayout.Y_AXIS));
        aboutSection.setBorder(BorderFactory.createEmptyBorder(60, 20, 60, 20));

        JLabel aboutHeading = new JLabel(
            "<html><span style='color:white;'>About </span>"
            + "<span style='color:#FFCC33;'>Health Care Hospital</span></html>"
        );
        aboutHeading.setFont(new Font("SansSerif", Font.BOLD, 38));
        aboutHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel aboutText = new JLabel(
            "<html><div style='text-align:left; color:#E8EAF6; font-size:16px; width:900px; height:50px'>"
            + "Your trusted healthcare companion, connecting you with the finest medical professionals "
            + "for comprehensive, compassionate care."
            + "</div></html>"
        );
        aboutText.setAlignmentX(Component.CENTER_ALIGNMENT);
        aboutText.setBorder(BorderFactory.createEmptyBorder(20, 100, 0, 100));

        aboutSection.add(aboutHeading);
        aboutSection.add(Box.createRigidArea(new Dimension(0, 10)));
        aboutSection.add(aboutText);

        // ====== SECTION 2: Mission ======
        JPanel missionSection = new JPanel();
        missionSection.setBackground(new Color(247, 248, 250));
        missionSection.setLayout(new BoxLayout(missionSection, BoxLayout.Y_AXIS));
        missionSection.setBorder(BorderFactory.createEmptyBorder(60, 80, 60, 80));

        JLabel missionHeading = new JLabel(
            "<html><span style='color:#1A1A40;'>Our </span>"
            + "<span style='color:#FFCC33;'>Mission</span></html>"
        );
        missionHeading.setFont(new Font("SansSerif", Font.BOLD, 34));
        missionHeading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel missionText = new JLabel(
            "<html><div style='text-align:center; color:#333333; font-size:16px; line-height:1.8; width:800px; height:50px;'>"
            + "At Health Care Hospital, we’re dedicated to revolutionizing healthcare accessibility by "
            + "bridging the gap between patients and qualified medical professionals.<br><br>"
            + "Our mission is to make quality healthcare convenient, affordable, and accessible "
            + "to everyone, everywhere."
            + "</div></html>"
        );
        missionText.setAlignmentX(Component.CENTER_ALIGNMENT);
        missionText.setBorder(BorderFactory.createEmptyBorder(25, 50, 0, 50));

        missionSection.add(missionHeading);
        missionSection.add(Box.createRigidArea(new Dimension(0, 20)));
        missionSection.add(missionText);

        // Combine both sections
        aboutPanel.add(aboutSection);
        aboutPanel.add(missionSection);

        // Scroll pane (only vertical)
        JScrollPane scrollPane = new JScrollPane(aboutPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        //scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);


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
        SwingUtilities.invokeLater(about::new);
    }
}
