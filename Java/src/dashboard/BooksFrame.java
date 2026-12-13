package dashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import catalog.Book;
import catalog.BookArray;
import catalog.BookHelper;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class BooksFrame extends JFrame {
    private static final Color NAVY = new Color(0, 78, 116);
    private static final Color BLUE = new Color(0, 102, 153);
    private static final Color LIGHT_BLUE = new Color(235, 245, 250);
    private static final Color CARD_BG = new Color(248, 251, 253);
    private static final Color CARD_BORDER = new Color(214, 226, 234);
    private static final Color TEXT = new Color(42, 52, 60);

    private static final String[] CATEGORIES = {
        "Mathematics", "Science", "English", "Filipino",
        "Social Studies", "Arts and Humanities",
        "Technical & Vocational Education",
        "Technology and Computer Studies"
    };

    private final BookHelper bookHelper = new BookHelper();

    private JPanel page;
    private JPanel drawer;
    private JPanel servicesSubmenu;
    private MenuOverlay menuOverlay;
    private Timer slideTimer;
    private int drawerX;
    private boolean menuOpen;

    public BooksFrame() {
        setTitle("UbianHub - Browse Books");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 720);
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
        menuButton.setToolTipText("Open navigation menu");
        menuButton.addActionListener(e -> openMenu());

        JTextField searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        searchField.setForeground(TEXT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 222, 228), 1, true),
                new EmptyBorder(9, 14, 9, 14)));
        searchField.setPreferredSize(new Dimension(360, 40));
        searchField.setToolTipText("Search books or subjects");

        JButton searchButton = new JButton("⌕");
        styleIconButton(searchButton);
        searchButton.setToolTipText("Search");

        ActionListener searchAction = e -> {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                showMessage("Search Books", "Enter a book title, author, or subject to search.");
            } else {
                BookArray results = bookHelper.searchBooks(query);
                showBooks("Search Results: " + query, results);
            }
        };
        searchField.addActionListener(searchAction);
        searchButton.addActionListener(searchAction);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JLabel brand = new JLabel("UbianHub");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brand.setForeground(NAVY);

        header.add(menuButton, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.CENTER);
        header.add(brand, BorderLayout.EAST);

        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(10, 55, 40, 55));

        JLabel browseTitle = new JLabel("Browse");
        browseTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        browseTitle.setForeground(NAVY);
        browseTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(browseTitle);
        content.add(Box.createVerticalStrut(20));

        JPanel gridPanel = new JPanel(new GridLayout(0, 2, 22, 20));
        gridPanel.setOpaque(false);
        gridPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (String category : CATEGORIES) {
            gridPanel.add(categoryCard(category));
        }

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridWrapper.add(gridPanel, BorderLayout.NORTH);
        content.add(gridWrapper);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(header, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        return root;
    }

    private void reserveActionPerformed(java.awt.event.ActionEvent evt) {
        closeMenu();
        roomscheduling.RoomSchedulingFrame room = new roomscheduling.RoomSchedulingFrame();
        room.setVisible(true);

        this.dispose();
    }

    private JPanel categoryCard(String categoryName) {
        CategoryCardPanel card = new CategoryCardPanel(categoryName);
        card.setPreferredSize(new Dimension(340, 112));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        JLabel titleLabel = new JLabel("<html><body style='width: 195px;'>"
                + categoryName + "</body></html>");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT);

        JLabel arrowLabel = new JLabel("→");
        arrowLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 22));
        arrowLabel.setForeground(BLUE);

        card.add(titleLabel, BorderLayout.CENTER);
        card.add(arrowLabel, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setHovered(true);
                arrowLabel.setForeground(NAVY);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setHovered(false);
                arrowLabel.setForeground(BLUE);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                showBooks(categoryName, bookHelper.getBooksBySubject(categoryName));
            }
        });
        return card;
    }

    private void showBooks(String title, BookArray books) {
        if (books.isEmpty()) {
            showMessage(title, "No matching books were found.");
            return;
        }

        String[] columns = {"Title", "Author", "Subject", "Year", "ISBN"};
        Object[][] rows = new Object[books.size()][columns.length];

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            rows[i][0] = book.getTitle();
            rows[i][1] = book.getAuthor();
            rows[i][2] = book.getSubject();
            rows[i][3] = book.getYear();
            rows[i][4] = book.getIsbn();
        }

        JTable table = new JTable(rows, columns);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(25);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setEnabled(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(760, Math.min(300, 55 + books.size() * 28)));

        JOptionPane.showMessageDialog(
                this, scrollPane, title + " — " + books.size() + " book(s)",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static class CategoryCardPanel extends JPanel {
        private static final int ARC = 28;
        private boolean hovered;

        CategoryCardPanel(String name) {
            super(new BorderLayout(12, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(18, 22, 18, 22));
            setToolTipText("Browse " + name);
        }

        void setHovered(boolean hovered) {
            this.hovered = hovered;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape roundRect = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, ARC, ARC);

            g2.setColor(hovered ? LIGHT_BLUE : CARD_BG);
            g2.fill(roundRect);
            g2.setColor(hovered ? BLUE : CARD_BORDER);
            g2.setStroke(new BasicStroke(hovered ? 1.8f : 1.2f));
            g2.draw(roundRect);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    private void styleIconButton(JButton button) {
        button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 25));
        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void openMenu() {
        if (menuOpen) return;
        menuOpen = true;
        menuOverlay.captureBackground();
        menuOverlay.setVisible(true);
        drawerX = -260;
        menuOverlay.setDrawerX(drawerX);

        if (slideTimer != null && slideTimer.isRunning()) slideTimer.stop();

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
        if (slideTimer != null && slideTimer.isRunning()) slideTimer.stop();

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
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setBorder(new EmptyBorder(13, 24, 13, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private void buildDrawer() {
        drawer = new JPanel();
        drawer.setLayout(new BoxLayout(drawer, BoxLayout.Y_AXIS));
        drawer.setBackground(NAVY);
        drawer.setBorder(new EmptyBorder(25, 0, 20, 0));

        JLabel menuTitle = new JLabel("  UbianHub");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        menuTitle.setForeground(Color.WHITE);
        menuTitle.setBorder(new EmptyBorder(5, 18, 25, 10));
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton home = menuItem("Home");
        JButton whatsNew = menuItem("What's New");
        JButton services = menuItem("Services");
        JButton books = menuItem("Books");

        servicesSubmenu = new JPanel();
        servicesSubmenu.setLayout(new BoxLayout(servicesSubmenu, BoxLayout.Y_AXIS));
        servicesSubmenu.setBackground(new Color(0, 62, 94));
        servicesSubmenu.setVisible(false);
        servicesSubmenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton borrow = submenuItem("Borrow a Book");
        JButton reserve = submenuItem("Reserve a Study Room");
        JButton customer = submenuItem("Customer Service");

        borrow.addActionListener(e -> {
            closeMenu();
            showMessage("Borrow a Book", "Book borrowing page will be connected here.");
        });
        reserve.addActionListener(this::reserveActionPerformed);
        customer.addActionListener(e -> {
            closeMenu();
            showMessage("Customer Service", "Customer service page will be connected here.");
        });

        servicesSubmenu.add(borrow);
        servicesSubmenu.add(reserve);
        servicesSubmenu.add(customer);

        services.addActionListener(e -> {
            servicesSubmenu.setVisible(!servicesSubmenu.isVisible());
            drawer.revalidate();
            drawer.repaint();
        });

        home.addActionListener(e -> {
            closeMenu();
            new MainDashboardFrame().setVisible(true);
            dispose();
        });
        whatsNew.addActionListener(e -> {
            closeMenu();
            showMessage("What's New", "Updates and announcements will appear here.");
        });
        books.addActionListener(e -> closeMenu());

        drawer.add(menuTitle);
        drawer.add(home);
        drawer.add(whatsNew);
        drawer.add(services);
        drawer.add(servicesSubmenu);
        drawer.add(books);
    }

    private JButton submenuItem(String text) {
        JButton button = new JButton("       •  " + text);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(new Color(235, 244, 249));
        button.setBackground(new Color(0, 62, 94));
        button.setBorder(new EmptyBorder(11, 10, 11, 5));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private void showMessage(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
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
                    if (e.getX() > 260) closeMenu();
                }
            });
        }

        void captureBackground() {
            int w = page.getWidth();
            int h = page.getHeight();
            if (w <= 0 || h <= 0) return;

            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = image.createGraphics();
            page.paint(g2);
            g2.dispose();
            blurredBackground = blurImage(image);
        }

        void setDrawerX(int value) {
            x = value;
            drawer.setBounds(x, 0, 260, getHeight());
            repaint();
        }

        @Override
        public void doLayout() {
            drawer.setBounds(x, 0, 260, getHeight());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();

            if (blurredBackground != null) {
                g2.drawImage(blurredBackground, 0, 0, getWidth(), getHeight(), null);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            g2.setColor(new Color(0, 0, 0, 105));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }

        @Override
        public void addNotify() {
            super.addNotify();
            if (drawer.getParent() != this) add(drawer);
        }
    }

    private BufferedImage blurImage(BufferedImage source) {
        float[] matrix = {
            1f / 25, 1f / 25, 1f / 25, 1f / 25, 1f / 25,
            1f / 25, 1f / 25, 1f / 25, 1f / 25, 1f / 25,
            1f / 25, 1f / 25, 1f / 25, 1f / 25, 1f / 25,
            1f / 25, 1f / 25, 1f / 25, 1f / 25, 1f / 25,
            1f / 25, 1f / 25, 1f / 25, 1f / 25, 1f / 25
        };
        Kernel kernel = new Kernel(5, 5, matrix);
        ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        return op.filter(source, null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BooksFrame().setVisible(true));
    }
}