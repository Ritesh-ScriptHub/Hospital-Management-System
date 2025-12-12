package healthcare_hms;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;

public class ReceptionPage extends JFrame implements ActionListener {

    JButton logoutBtn;
    Image backgroundImage;

    public ReceptionPage() {
        // ===== Frame settings =====
        setTitle("Health Care Hospital - Reception");
        setSize(2000, 1000);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocation(0, 0);
        setLayout(new BorderLayout());

        // ===== Load background image (robust) =====
        try {
            URL url = getClass().getResource("assets/icons/logo.png");
            if (url != null) {
                backgroundImage = new ImageIcon(url).getImage();
            } else {
                java.io.File f = new java.io.File("logo.png");
                if (f.exists()) {
                    backgroundImage = new ImageIcon(f.getAbsolutePath()).getImage();
                } else {
                    backgroundImage = null;
                    System.err.println("logo.png not found. Background disabled.");
                }
            }
        } catch (Exception ex) {
            backgroundImage = null;
            System.err.println("Failed to load logo.png: " + ex.getMessage());
        }

        // ===== NAV BAR =====
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBackground(new Color(30, 30, 60));
        navBar.setPreferredSize(new Dimension(getWidth(), 60));
        navBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel hospitalName = new JLabel("<html><span style='color:#F4D03F; font-size:22px; font-weight:bold;'>Health</span>"
                + "<span style='color:white; font-size:22px; font-weight:bold;'> Care Hospital</span></html>");
        navBar.add(hospitalName, BorderLayout.WEST);

        // ===== Logout Button =====
        logoutBtn = new JButton("Logout") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(217, 7, 7),
                        getWidth(), getHeight(), new Color(217, 7, 7));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g);
                g2.dispose();
            }

            @Override
            protected void paintBorder(Graphics g) {}
        };

        logoutBtn.setFont(new Font("SansSerif", Font.BOLD, 20));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setOpaque(false);
        logoutBtn.setPreferredSize(new Dimension(140, 45));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(this);
        navBar.add(logoutBtn, BorderLayout.EAST);
        add(navBar, BorderLayout.NORTH);

        // ===== MAIN CONTENT PANEL =====
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                    int panelW = getWidth();
                    int panelH = getHeight();

                    int imgW = backgroundImage.getWidth(this);
                    int imgH = backgroundImage.getHeight(this);
                    if (imgW <= 0 || imgH <= 0) {
                        g2.dispose();
                        return;
                    }

                    double scale = Math.min((panelW * 0.5) / imgW, (panelH * 0.5) / imgH);
                    int drawW = (int) Math.round(imgW * scale);
                    int drawH = (int) Math.round(imgH * scale);

                    int x = (panelW - drawW) / 2;
                    int y = (panelH - drawH) / 4;

                    Composite old = g2.getComposite();
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
                    g2.drawImage(backgroundImage, x, y, drawW, drawH, this);
                    g2.setComposite(old);
                    g2.dispose();
                }
            }
        };

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(245, 247, 255));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        JLabel heading = new JLabel("Reception Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(new Color(60, 60, 90));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subheading = new JLabel("Manage appointments, patients, rooms, and more from here.");
        subheading.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        subheading.setForeground(new Color(90, 90, 110));
        subheading.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(heading);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(subheading);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // ===== 9 Cards =====
        JPanel cardsPanel = new JPanel(new GridLayout(3, 3, 25, 25));
        cardsPanel.setOpaque(false);

        String[] cardTitles = {
                "Add New Patient", "Update Patient Details", "Room",
                "All Patient Info", "Doctors", "Appointments",
                "Patient Discharge", "Ambulance"
        };

        for (String title : cardTitles) {
            JPanel card = createServiceCard(title);
            cardsPanel.add(card);
        }

        contentPanel.add(cardsPanel);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    // ====== Only this method is modified ======
    private JPanel createServiceCard(String title) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        card.setLayout(new BorderLayout());
        card.setBackground(new Color(255, 140, 0));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setPreferredSize(new Dimension(180, 110));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JButton visitBtn = new JButton("Click to Visit");
        visitBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        visitBtn.setForeground(Color.WHITE);
        visitBtn.setBackground(new Color(190, 90, 0));
        visitBtn.setFocusPainted(false);
        visitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        visitBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        visitBtn.setBorderPainted(false);
        visitBtn.setOpaque(true);

        // opens the respective page
        visitBtn.addActionListener(e -> {
            dispose();
            switch (title) {
                case "Add New Patient":
                    new AddPatientPage();
                    break;
                case "Update Patient Details":
                    new UpdatePatientPage();
                    break;
                case "Room":
                    new RoomPage("staff");
                    break;
                case "All Patient Info":
                    new AllPatientInfo("staff");
                    break;
                case "Doctors":
                    new DoctorPage();
                    break;
                case "Patient Discharge":
                    new DischargePage();
                    break;
                case "Appointments":
                    new AppointmentPage();
                    break;
                // case "Ambulance":
                //     new AmbulancePage();
                //     break;
                default:
                    JOptionPane.showMessageDialog(this, "Comming Soon for: " + title);
            }
        });

        card.add(titleLabel, BorderLayout.CENTER);
        card.add(visitBtn, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(255, 160, 30));
            }

            public void mouseExited(MouseEvent e) {
                card.setBackground(new Color(255, 140, 0));
            }
        });

        return card;
    }
    // ==========================================

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutBtn) {
            dispose();
            new login();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ReceptionPage::new);
    }
}
