
package dashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class WhatsNewFrame extends JFrame {

    private static final Color NAVY = new Color(0, 78, 116);
    private static final Color BLUE = new Color(0, 102, 153);
    private static final Color LIGHT_BLUE = new Color(235, 245, 250);
    private static final Color CARD_BG = new Color(248, 251, 253);
    private static final Color BORDER = new Color(214, 226, 234);
    private static final Color TEXT = new Color(42, 52, 60);
    private static final Color MUTED = new Color(105, 115, 123);

    private JPanel page;
    private JPanel drawer;
    private JPanel servicesSubmenu;

    private MenuOverlay menuOverlay;

    private Timer slideTimer;
    private int drawerX;
    private boolean menuOpen;

    public WhatsNewFrame() {

        setTitle("UbianHub - What's New");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setSize(
                AppNavigator.WINDOW_WIDTH,
                AppNavigator.WINDOW_HEIGHT
        );

        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        page = buildPage();
        setContentPane(page);

        menuOverlay = new MenuOverlay();
        setGlassPane(menuOverlay);
        getGlassPane().setVisible(false);
    }

    private JPanel buildPage() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 24, 15, 24));

        JButton menuButton = new JButton("☰");
        styleIconButton(menuButton);
        menuButton.addActionListener(e -> openMenu());

        JButton backButton = new JButton("← Back");

        backButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        backButton.setForeground(NAVY);
        backButton.setBackground(Color.WHITE);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        backButton.addActionListener(e -> {
            AppNavigator.home(this);
        });

        JPanel leftPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 0)
        );

        leftPanel.setOpaque(false);
        leftPanel.add(menuButton);
        leftPanel.add(backButton);

        JLabel brand = new JLabel("UbianHub");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brand.setForeground(NAVY);

        header.add(leftPanel, BorderLayout.WEST);
        header.add(brand, BorderLayout.EAST);

        JPanel content = new JPanel();

        content.setBackground(Color.WHITE);
        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBorder(
                new EmptyBorder(15, 55, 40, 55)
        );

        JLabel title = new JLabel("What's New?");

        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel(
                "Stay updated with the latest news and announcements from UbianHub."
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(subtitle);
        content.add(Box.createVerticalStrut(28));

        content.add(sectionTitle("Featured Announcement"));
        content.add(Box.createVerticalStrut(12));

        content.add(featuredCard(
                "WELCOME TO UBIANHUB!",
                "Your convenient online library system is here. "
                + "Explore available books, reserve study rooms, "
                + "and access library services in one place.",
                "SYSTEM ANNOUNCEMENT"
        ));

        content.add(Box.createVerticalStrut(30));

        content.add(sectionTitle("Recent Updates"));
        content.add(Box.createVerticalStrut(15));

        content.add(updateCard(
                "▣",
                "Book Catalog",
                "Browse available books and explore different "
                + "subject categories in the library catalog.",
                "Library Feature"
        ));

        content.add(Box.createVerticalStrut(12));

        content.add(updateCard(
                "↗",
                "Book Borrowing",
                "Students can browse books and submit "
                + "borrowing requests through UbianHub.",
                "Library Service"
        ));

        content.add(Box.createVerticalStrut(12));

        content.add(updateCard(
                "▦",
                "Room Scheduling",
                "Reserve a study room for individual or "
                + "group study sessions.",
                "Library Service"
        ));

        content.add(Box.createVerticalStrut(12));

        content.add(updateCard(
                "▶",
                "E-learning Materials",
                "Access digital learning materials and "
                + "other academic resources.",
                "Learning Resources"
        ));

        content.add(Box.createVerticalStrut(30));

        // LIBRARY REMINDERS
        content.add(sectionTitle("Library Reminders"));
        content.add(Box.createVerticalStrut(12));

        content.add(updateCard(
                "!",
                "Check Your Borrowing Requests",
                "Remember to check the status of your "
                + "submitted book borrowing requests.",
                "Reminder"
        ));

        content.add(Box.createVerticalStrut(12));

        content.add(updateCard(
                "✓",
                "Plan Your Study Sessions",
                "Use the room scheduling feature to "
                + "organize your upcoming study sessions.",
                "Reminder"
        ));

        content.add(Box.createVerticalStrut(30));

        JLabel footer = new JLabel(
                "UbianHub | Your Library, Within Reach."
        );

        footer.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        footer.setForeground(MUTED);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(footer);

        JScrollPane scrollPane = new JScrollPane(content);

        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(header, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);

        return root;
    }

    private JLabel sectionTitle(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Segoe UI", Font.BOLD, 21));
        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JPanel featuredCard(
            String heading,
            String description,
            String category) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(LIGHT_BLUE);
        card.setBorder(
                new EmptyBorder(22, 24, 22, 24)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 190)
        );

        JLabel tag = new JLabel(category);

        tag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        tag.setForeground(BLUE);
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(heading);

        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea details = createDescription(description);

        details.setBackground(LIGHT_BLUE);
        details.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(tag);
        card.add(Box.createVerticalStrut(10));
        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(details);

        return card;
    }

    private JPanel updateCard(
            String symbol,
            String heading,
            String description,
            String category) {

        JPanel card = new JPanel(
                new BorderLayout(18, 0)
        );

        card.setBackground(CARD_BG);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(17, 20, 17, 20)
                )
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 125)
        );

        card.setPreferredSize(
                new Dimension(700, 115)
        );

        JLabel icon = new JLabel(
                symbol, SwingConstants.CENTER
        );

        icon.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 27)
        );

        icon.setForeground(BLUE);
        icon.setOpaque(true);
        icon.setBackground(LIGHT_BLUE);
        icon.setPreferredSize(new Dimension(60, 60));

        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        details.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel(heading);

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 16)
        );

        title.setForeground(TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descriptionArea =
                createDescription(description);

        descriptionArea.setBackground(CARD_BG);
        descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel categoryLabel = new JLabel(category);

        categoryLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        categoryLabel.setForeground(BLUE);
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(title);
        details.add(Box.createVerticalStrut(5));
        details.add(descriptionArea);
        details.add(Box.createVerticalStrut(5));
        details.add(categoryLabel);

        card.add(icon, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    private JTextArea createDescription(String description) {

        JTextArea area = new JTextArea(description);

        area.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        area.setForeground(MUTED);

        area.setLineWrap(true);
        area.setWrapStyleWord(true);

        area.setEditable(false);
        area.setFocusable(false);
        area.setBorder(null);

        area.setMargin(new Insets(0, 0, 0, 0));
        area.setAlignmentX(Component.LEFT_ALIGNMENT);

        return area;
    }

    private void styleIconButton(JButton button) {

        button.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 25)
        );

        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);

        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    private void openMenu() {

        if (menuOpen) return;

        menuOpen = true;

        menuOverlay.captureBackground();
        menuOverlay.setVisible(true);

        drawerX = -260;
        menuOverlay.setDrawerX(drawerX);

        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }

        slideTimer = new Timer(8, e -> {

            drawerX += 26;

            if (drawerX >= 0) {

                drawerX = 0;
                slideTimer.stop();
            }

            menuOverlay.setDrawerX(drawerX);
        });

        slideTimer.start();
    }

    private void closeMenu() {

        if (!menuOpen) return;

        if (slideTimer != null && slideTimer.isRunning()) {
            slideTimer.stop();
        }

        slideTimer = new Timer(8, e -> {

            drawerX -= 26;

            if (drawerX <= -260) {

                drawerX = -260;

                slideTimer.stop();

                menuOpen = false;

                menuOverlay.setVisible(false);
            }

            menuOverlay.setDrawerX(drawerX);
        });

        slideTimer.start();
    }

    private JButton menuItem(String text) {

        JButton button = new JButton(text);

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setFont(
                new Font("Segoe UI", Font.PLAIN, 17)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);

        button.setBorder(
                new EmptyBorder(13, 24, 13, 12)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }

    private JButton submenuItem(String text) {

        JButton button = new JButton(
                "       •  " + text
        );

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
        );

        button.setForeground(
                new Color(235, 244, 249)
        );

        button.setBackground(
                new Color(0, 62, 94)
        );

        button.setBorder(
                new EmptyBorder(11, 10, 11, 5)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 43)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        return button;
    }

    private void buildDrawer() {

        drawer = new JPanel();

        drawer.setLayout(
                new BoxLayout(drawer, BoxLayout.Y_AXIS)
        );

        drawer.setBackground(NAVY);

        drawer.setBorder(
                new EmptyBorder(25, 0, 20, 0)
        );

        JLabel menuTitle = new JLabel("  UbianHub");

        menuTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 20)
        );

        menuTitle.setForeground(Color.WHITE);

        menuTitle.setBorder(
                new EmptyBorder(5, 18, 25, 10)
        );

        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton home = menuItem("Home");
        JButton whatsNew = menuItem("What's New");
        JButton services = menuItem("Services");
        JButton books = menuItem("Books");
        JButton logout = menuItem("Logout");

        servicesSubmenu = new JPanel();

        servicesSubmenu.setLayout(
                new BoxLayout(
                        servicesSubmenu,
                        BoxLayout.Y_AXIS
                )
        );

        servicesSubmenu.setBackground(
                new Color(0, 62, 94)
        );

        servicesSubmenu.setVisible(false);
        servicesSubmenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton borrow = submenuItem("Borrow a Book");
        JButton reserve = submenuItem("Reserve a Study Room");
        JButton customer = submenuItem("Customer Service");

        borrow.addActionListener(e -> {
            closeMenu();
            AppNavigator.borrow(this);
        });

        reserve.addActionListener(e -> {
            closeMenu();
            AppNavigator.rooms(this);
        });

        customer.addActionListener(e -> {
            closeMenu();
            AppNavigator.information(
                    this, "Customer Service"
            );
        });

        servicesSubmenu.add(borrow);
        servicesSubmenu.add(reserve);
        servicesSubmenu.add(customer);

        home.addActionListener(e -> {
            closeMenu();
            AppNavigator.home(this);
        });

        whatsNew.addActionListener(e -> closeMenu());

        services.addActionListener(e -> {

            servicesSubmenu.setVisible(
                    !servicesSubmenu.isVisible()
            );

            drawer.revalidate();
            drawer.repaint();
        });

        books.addActionListener(e -> {
            closeMenu();
            AppNavigator.books(this);
        });

        logout.addActionListener(e -> {
            closeMenu();
            AppNavigator.logout(this);
        });

        drawer.add(menuTitle);
        drawer.add(home);
        drawer.add(whatsNew);
        drawer.add(services);
        drawer.add(servicesSubmenu);
        drawer.add(books);

        drawer.add(Box.createVerticalGlue());

        drawer.add(logout);
    }

    private class MenuOverlay extends JPanel {

        private BufferedImage blurredBackground;
        private int x = -260;

        MenuOverlay() {

            setLayout(null);
            setOpaque(false);

            buildDrawer();

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {

                    if (e.getX() > 260) {
                        closeMenu();
                    }
                }
            });
        }

        void captureBackground() {

            int w = page.getWidth();
            int h = page.getHeight();

            if (w <= 0 || h <= 0) return;

            BufferedImage image = new BufferedImage(
                    w,
                    h,
                    BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g2 = image.createGraphics();

            page.paint(g2);

            g2.dispose();

            blurredBackground = blurImage(image);
        }

        void setDrawerX(int value) {

            x = value;

            drawer.setBounds(
                    x, 0, 260, getHeight()
            );

            repaint();
        }

        @Override
        public void doLayout() {

            drawer.setBounds(
                    x, 0, 260, getHeight()
            );
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g2 =
                    (Graphics2D) graphics.create();

            if (blurredBackground != null) {

                g2.drawImage(
                        blurredBackground,
                        0,
                        0,
                        getWidth(),
                        getHeight(),
                        null
                );

            } else {

                g2.setColor(Color.WHITE);

                g2.fillRect(
                        0,
                        0,
                        getWidth(),
                        getHeight()
                );
            }

            g2.setColor(
                    new Color(0, 0, 0, 105)
            );

            g2.fillRect(
                    0,
                    0,
                    getWidth(),
                    getHeight()
            );

            g2.dispose();
        }

        @Override
        public void addNotify() {

            super.addNotify();

            if (drawer.getParent() != this) {
                add(drawer);
            }
        }
    }

    private BufferedImage blurImage(BufferedImage source) {

        float value = 1f / 25f;

        float[] matrix = {
                value, value, value, value, value,
                value, value, value, value, value,
                value, value, value, value, value,
                value, value, value, value, value,
                value, value, value, value, value
        };

        Kernel kernel = new Kernel(5, 5, matrix);

        ConvolveOp operation = new ConvolveOp(
                kernel,
                ConvolveOp.EDGE_NO_OP,
                null
        );

        return operation.filter(source, null);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new WhatsNewFrame().setVisible(true);
        });
    }
}
