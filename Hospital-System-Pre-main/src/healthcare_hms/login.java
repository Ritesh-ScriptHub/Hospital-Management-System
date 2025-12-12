package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class login extends JFrame {
    JButton staffLogin, adminLogin, loginBtn;

    public login() {

        // Frame Settings
        setTitle("Health Care Hospital - Home");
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
            navButton.setBackground(new Color(30, 30, 60));
            navButton.setFocusPainted(false);
            navButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
            navButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            navButton.setContentAreaFilled(false);

            // Hover Effect
            navButton.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    navButton.setForeground(new Color(25, 242, 5)); // light yellow
                    navButton.setFont(navButton.getFont().deriveFont(Font.BOLD, 17f));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    navButton.setForeground(Color.WHITE);
                    navButton.setFont(navButton.getFont().deriveFont(Font.BOLD, 16f));
                }
            });

            //  Page Switching Logic
            navButton.addActionListener(e -> {
                String text = navButton.getText();
                if (text.equals("About")) {
                    new about(); // Open your About page
                    dispose();       // Close current login/home page
                } 
                if (text.equals("Contact Us")) {
                    new contact_us(); // Open your About page
                    dispose();       // Close current login/home page
                }
                // if(text.equals("Services")){
                //     new services(); // Open your About page
                //     dispose();
                // }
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
        loginBtn.setPreferredSize(new Dimension(120, 40)); // Adjust if needed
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
                    ClassLoader.getSystemResource("assets/icons/hos.jpg")
            ).getImage();

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setColor(new Color(255, 255, 255, 70));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        centerPanel.setLayout(null);

        JLabel heading = new JLabel("Top-notch Medical Care");
        heading.setBounds(360, 100, 1000, 80);
        heading.setFont(new Font("SansSerif", Font.BOLD, 60));
        heading.setForeground(new Color(0, 38, 77));
        centerPanel.add(heading);

        JLabel heading2 = new JLabel("When You Need It");
        heading2.setBounds(500, 190, 1000, 70);
        heading2.setFont(new Font("SansSerif", Font.BOLD, 50));
        heading2.setForeground(new Color(0, 38, 77));
        centerPanel.add(heading2);

        JLabel subText = new JLabel("Our experienced doctors and modern facilities ensure you");
        subText.setBounds(345, 290, 1000, 40);
        subText.setFont(new Font("SansSerif", Font.BOLD, 26));
        subText.setForeground(new Color(5, 105, 130));
        centerPanel.add(subText);

        JLabel subText1 = new JLabel("receive the best treatment, anytime you need it.");
        subText1.setBounds(410, 340, 1000, 40);
        subText1.setFont(new Font("SansSerif", Font.BOLD, 26));
        subText1.setForeground(new Color(5, 105, 130));
        centerPanel.add(subText1);

        add(centerPanel, BorderLayout.CENTER);

        // ========== FOOTER ==========
        JPanel footerPanel = new JPanel(new GridLayout(2, 1));
        footerPanel.setBackground(new Color(30, 30, 60));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel contact = new JLabel(
                "Bidhannagar, Durgapur, Paschim Bardhaman, West Bengal | Helpline: 0345-199199 | Emergency: 91225-91225",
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
        SwingUtilities.invokeLater(login::new);
    }
}
