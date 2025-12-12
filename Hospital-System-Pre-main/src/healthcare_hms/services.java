package healthcare_hms;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class services extends JFrame {

    private final JButton staffLoginBtn = new JButton("Login as Staff");
    private final JButton adminLoginBtn = new JButton("Login as Admin");
    private final AnimatedGradientButton mainLoginBtn = new AnimatedGradientButton("Login");

    private Timer headerTimer;

    public services() {
        setTitle("Health Care Hospital - Services");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(true);

        // Build the full page as a single panel, then put it in a JScrollPane
        JPanel fullPage = createFullPagePanel();
        JScrollPane scrollPane = new JScrollPane(fullPage,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Style the vertical scrollbar to match the theme (slim & blue)
        JScrollBar vsb = scrollPane.getVerticalScrollBar();
        vsb.setUnitIncrement(18);
        vsb.setPreferredSize(new Dimension(12, Integer.MAX_VALUE));
        vsb.setUI(new BasicScrollBarUI() {
            private final Color THUMB = new Color(12, 115, 212);
            private final Color TRACK = new Color(230, 235, 245);

            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = THUMB;
                this.trackColor = TRACK;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                btn.setMinimumSize(new Dimension(0, 0));
                btn.setMaximumSize(new Dimension(0, 0));
                return btn;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(TRACK);
                g2.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(THUMB);
                g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 10, 10);
                g2.dispose();
            }
        });

        add(scrollPane, BorderLayout.CENTER);

        // Start animations
        startHeaderAnimation(fullPage);
        mainLoginBtn.startPulse();

        setVisible(true);
    }

    // Compose the entire page (top header, main content, footer)
    private JPanel createFullPagePanel() {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(new Color(247, 248, 250));

        // Top panel (animated gradient) is separate so it can animate independently
        JPanel topPanel = createTopPanel();
        page.add(topPanel, BorderLayout.NORTH);

        // Main content stacked vertically (intro + grid + extras if any)
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        content.add(createIntroSection());
        content.add(createServicesGrid());
        // You can add more sections (testimonials, team, etc.) below if needed:
        // content.add(createExtraSection());

        page.add(content, BorderLayout.CENTER);
        page.add(createFooterPanel(), BorderLayout.SOUTH);

        return page;
    }

    // Top header panel with nav & login
    private JPanel createTopPanel() {
        // Custom panel with internal phase property for animated gradient
        AnimatedHeader topPanel = new AnimatedHeader();
        topPanel.setLayout(new BorderLayout());
        topPanel.setPreferredSize(new Dimension(1400, 96));

        JLabel hospitalLabel = new JLabel("🏥 Health Care Hospital");
        hospitalLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        hospitalLabel.setForeground(new Color(255, 250, 220));
        hospitalLabel.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 12));
        topPanel.add(hospitalLabel, BorderLayout.WEST);

        topPanel.add(createNavBar(), BorderLayout.CENTER);
        topPanel.add(createLoginSection(), BorderLayout.EAST);

        // headerTimer updates the animation phase
        headerTimer = new Timer(35, e -> {
            topPanel.stepPhase();
        });

        headerTimer.start();
        return topPanel;
    }

    // Center nav bar
    private JPanel createNavBar() {
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 32, 28));
        navPanel.setOpaque(false);

        String[] items = {"Home", "About", "Services", "Doctors", "Contact Us"};
        for (String item : items) {
            JButton btn = new JButton(item);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
            btn.setForeground(item.equals("Services") ? new Color(255, 245, 180) : Color.WHITE);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.setForeground(new Color(255, 245, 180));
                    btn.setFont(btn.getFont().deriveFont(Font.BOLD, 16f));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!item.equals("Services")) btn.setForeground(Color.WHITE);
                    btn.setFont(btn.getFont().deriveFont(Font.BOLD, 15f));
                }
            });

            btn.addActionListener(ae -> {
                switch (item) {
                    case "Home":
                        try { new login(); } catch (Exception ignored) {}
                        break;
                    case "About":
                        try { new about(); } catch (Exception ignored) {}
                        break;
                    case "Contact Us":
                        try { new contact_us(); } catch (Exception ignored) {}
                        break;
                }
            });

            navPanel.add(btn);
        }
        return navPanel;
    }

    // Login section on header (animated login + hidden staff/admin)
    private JPanel createLoginSection() {
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);

        mainLoginBtn.setPreferredSize(new Dimension(130, 44));
        mainLoginBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        mainLoginBtn.setForeground(Color.WHITE);
        mainLoginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mainLoginBtn.setFocusPainted(false);
        mainLoginBtn.setBorderPainted(false);

        JPanel loginTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 18));
        loginTop.setOpaque(false);
        loginTop.add(mainLoginBtn);

        styleSmallButton(staffLoginBtn);
        styleSmallButton(adminLoginBtn);
        staffLoginBtn.setVisible(false);
        adminLoginBtn.setVisible(false);

        JPanel loginOptions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        loginOptions.setOpaque(false);
        loginOptions.add(staffLoginBtn);
        loginOptions.add(adminLoginBtn);

        mainLoginBtn.addActionListener(e -> {
            boolean visible = !staffLoginBtn.isVisible();
            staffLoginBtn.setVisible(visible);
            adminLoginBtn.setVisible(visible);
            loginOptions.revalidate();
            loginOptions.repaint();
        });

        staffLoginBtn.addActionListener(e -> {
            try { new loginasStaff(); } catch (Exception ignored) {}
        });

        adminLoginBtn.addActionListener(e -> {
            try { new loginasAdmin(); } catch (Exception ignored) {}
        });

        rightPanel.add(loginTop, BorderLayout.NORTH);
        rightPanel.add(loginOptions, BorderLayout.SOUTH);
        return rightPanel;
    }

    private void styleSmallButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(12, 115, 212));
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(new LineBorder(new Color(255, 255, 255, 40), 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // Intro section below header
    private JPanel createIntroSection() {
        JPanel header = new JPanel();
        header.setBackground(new Color(30, 30, 100));
        header.setPreferredSize(new Dimension(1400, 170));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(24, 60, 24, 60));

        JLabel title = new JLabel("<html><span style='color:#FFFFFF;'>Our </span>"
                + "<span style='color:#FFDD55;'>Services</span></html>");
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("<html><div style='text-align:center; color:#E7E7F3; font-size:14px;'>"
                + "We provide comprehensive healthcare — from preventive checkups to advanced specialized treatments."
                + "</div></html>");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitle.setBorder(BorderFactory.createEmptyBorder(10, 160, 0, 160));

        header.add(Box.createVerticalGlue());
        header.add(title);
        header.add(Box.createRigidArea(new Dimension(0, 8)));
        header.add(subtitle);
        header.add(Box.createVerticalGlue());

        return header;
    }

    // Services grid
    private JPanel createServicesGrid() {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        container.setBorder(BorderFactory.createEmptyBorder(26, 60, 26, 60));

        JLabel exploreTitle = new JLabel("<html><span style='color:#1A1A40;'>Explore Our </span>"
                + "<span style='color:#FFDD55;'>Healthcare Specialties</span></html>");
        exploreTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        exploreTitle.setHorizontalAlignment(SwingConstants.CENTER);
        exploreTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        JPanel grid = new JPanel(new GridLayout(2, 3, 26, 26));
        grid.setOpaque(false);

        String[][] services = {
                {"🫀", "Cardiology", "Heart & vascular care from experienced specialists."},
                {"🧠", "Neurology", "Advanced diagnostics & management of neurological disorders."},
                {"🦴", "Orthopedics", "Joint and bone care with modern surgical & rehab options."},
                {"👶", "Pediatrics", "Gentle, expert care for infants, children & adolescents."},
                {"🩺", "General Medicine", "Primary care, wellness checks & chronic disease management."},
                {"⚕", "Emergency Care", "24/7 emergency, trauma & critical care services."}
        };

        for (String[] s : services) {
            grid.add(createServiceCard(s[0], s[1], s[2]));
        }

        container.add(exploreTitle, BorderLayout.NORTH);
        container.add(grid, BorderLayout.CENTER);
        return container;
    }

    private JPanel createServiceCard(String iconText, String titleText, String descText) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(220, 220, 220), 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        card.setMaximumSize(new Dimension(360, 260));

        JLabel icon = new JLabel(iconText);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(new Color(30, 30, 100));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(8, 0, 6, 0));

        JLabel desc = new JLabel("<html><div style='text-align:center; color:#555555; font-size:13px; width:200px;'>" + descText + "</div></html>");
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(icon);
        card.add(title);
        card.add(desc);

        // Hover: highlight + shadow border
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(255, 250, 230));
                card.setBorder(new CompoundBorder(new DropShadowBorder(), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
                card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
                card.setBorder(new CompoundBorder(new LineBorder(new Color(220, 220, 220), 1, true),
                        BorderFactory.createEmptyBorder(18, 18, 18, 18)));
                card.setCursor(Cursor.getDefaultCursor());
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(card, titleText + " — More details coming soon.", "Service", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        return card;
    }

    // Footer at bottom of page
    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new GridLayout(2, 1));
        footer.setBackground(new Color(8, 50, 102));
        footer.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        footer.setPreferredSize(new Dimension(1400, 78));

        JLabel contact = new JLabel("📍 Durgapur, Paschim Burdhaman, West Bengal | ☎ Helpline: 0345-XXXXX0 | 🚑 Emergency: 98XXXX00", SwingConstants.CENTER);
        contact.setForeground(Color.WHITE);
        contact.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel copy = new JLabel("© 2025 Health Care Hospital. All Rights Reserved.", SwingConstants.CENTER);
        copy.setForeground(new Color(220, 220, 220));
        copy.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        footer.add(contact);
        footer.add(copy);
        return footer;
    }

    // Header animation: step the phase on the AnimatedHeader inside full page
    private void startHeaderAnimation(JPanel fullPage) {
        // We already started headerTimer when creating the top panel.
        // Nothing else needed here.
    }

    // ---- Animated header panel (internal) ----
    private static class AnimatedHeader extends JPanel {
        private float phase = 0f;

        AnimatedHeader() {
            setOpaque(false);
        }

        void stepPhase() {
            phase += 0.008f;
            if (phase > 1f) phase = 0f;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // create a moving gradient by varying start/end positions with phase
            Color left = new Color(12, 115, 212);
            Color right = new Color(88, 24, 164);

            float shift = (float) Math.sin(phase * Math.PI * 2) * 0.4f; // -0.4 .. 0.4
            int x1 = (int) (-w * 0.3 + w * shift);
            int x2 = (int) (w * 0.7 + w * shift);

            GradientPaint gp = new GradientPaint(x1, 0, left, x2, h, right);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    // ---- Animated gradient (pulsing) login button ----
    private static class AnimatedGradientButton extends JButton {
        private float pulse = 0f;
        private final Timer pulseTimer;

        AnimatedGradientButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.CENTER);

            pulseTimer = new Timer(50, e -> {
                pulse += 0.06f;
                if (pulse > (float) (2 * Math.PI)) pulse = 0f;
                repaint();
            });
        }

        void startPulse() {
            pulseTimer.start();
        }

        void stopPulse() {
            pulseTimer.stop();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth();
            int h = getHeight();

            Color c1 = new Color(104, 18, 196);
            Color c2 = new Color(43, 11, 136);

            float p = (float) ((Math.sin(pulse) + 1) / 2 * 0.12 + 0.88); // slightly vary brightness
            Color a = blend(c1, Color.WHITE, (1 - p) * 0.08f);
            Color b = blend(c2, Color.WHITE, (1 - p) * 0.06f);

            GradientPaint gp = new GradientPaint(0, 0, a, w, h, b);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, 22, 22);

            // gloss
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
            g2.setPaint(new GradientPaint(0, 0, Color.WHITE, 0, h / 2, new Color(255, 255, 255, 0)));
            g2.fillRoundRect(2, 2, w - 4, h / 2, 22, 22);
            g2.setComposite(AlphaComposite.SrcOver);

            super.paintComponent(g2);
            g2.dispose();
        }

        private static Color blend(Color c1, Color c2, float factor) {
            float r = c1.getRed() * (1 - factor) + c2.getRed() * factor;
            float g = c1.getGreen() * (1 - factor) + c2.getGreen() * factor;
            float b = c1.getBlue() * (1 - factor) + c2.getBlue() * factor;
            return new Color(clamp(r / 255f), clamp(g / 255f), clamp(b / 255f));
        }

        private static float clamp(float v) {
            return Math.max(0f, Math.min(1f, v));
        }

        @Override
        public void paintBorder(Graphics g) {}
    }

    // ---- Drop shadow border for hover elevation ----
    private static class DropShadowBorder extends AbstractBorder {
        private final int size = 6;

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int sx = x + 4;
            int sy = y + height - size + 2;
            for (int i = 0; i < size; i++) {
                float alpha = (float) (0.07 * (1.0 - (i / (float) size)));
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(sx - i, sy - i, width - (sx - x) + i * 2, size, 12, 12);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(size, size, size, size);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.top = insets.right = insets.bottom = size;
            return insets;
        }
    }

    // ---------------- Main ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(services::new);
    }
}