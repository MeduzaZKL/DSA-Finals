package dashboard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import catalog.Book;
import catalog.BookArray;
import catalog.BookGraph;
import catalog.BookHelper;
import authentication.SignUpFrame;
import roomscheduling.RoomSchedulingFrame;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class MainDashboardFrame extends JFrame {

    private static final Color NAVY = new Color(0, 78, 116);
    private static final Color BLUE = new Color(0, 102, 153);
    private static final Color LIGHT_BLUE = new Color(235, 245, 250);
    private static final Color TEXT = new Color(42, 52, 60);

    private final BookHelper bookHelper = new BookHelper();
    private final BookGraph bookGraph = new BookGraph();

    private JPanel page;
    private JPanel drawer;
    private JPanel servicesSubmenu;
    private MenuOverlay menuOverlay;
    private Timer slideTimer;
    private int drawerX;
    private boolean menuOpen;

    public MainDashboardFrame() {
        setTitle("Library Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        buildRecommendationGraph();

        page = buildPage();
        setContentPane(page);

        menuOverlay = new MenuOverlay();
        setGlassPane(menuOverlay);
        getGlassPane().setVisible(false);
    }

    private void buildRecommendationGraph() {
        BookArray allBooks = bookHelper.getAllBooksSorted();
        bookGraph.buildRelationshipEdges(allBooks);
    }

    private JPanel buildPage() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Fixed top navigation bar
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
        searchField.setToolTipText("Search books by title, author, or subject");

        JButton searchButton = new JButton("⌕");
        styleIconButton(searchButton);
        searchButton.setToolTipText("Search");

        ActionListener searchAction = e -> {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                showMessage("Search Books", "Enter a book title, author, or subject to search.");
            } else {
                BookArray results = bookHelper.searchBooks(query);
                BookArray recommendations = bookGraph.recommendFrom(results, 5);
                showBooksWithRecommendations("Search Results: " + query, results, recommendations);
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
        content.setBorder(new EmptyBorder(10, 55, 35, 55));

        content.add(sectionTitle("About Us"));
        content.add(Box.createVerticalStrut(12));
        content.add(paragraph(
                "Welcome to the UbianHub, a convenient online space "
              + "designed to help students access library services and learning "
              + "resources. Explore available books, reserve a study room, and "
              + "discover e-learning materials in one place."));
        content.add(Box.createVerticalStrut(35));

        content.add(sectionTitle("Features"));
        content.add(Box.createVerticalStrut(16));
        content.add(featureCard("▣", "Book Borrowing",
                "Browse available books and submit a borrowing request.",
                this::borrowCardActionPerformed));
        content.add(Box.createVerticalStrut(12));
        content.add(featureCard("▦", "Scheduling",
                "Reserve a study room for your individual or group study sessions.",
                this::schedulingCardActionPerformed));
        content.add(Box.createVerticalStrut(12));
        content.add(featureCard("▶", "Access E-learning Materials",
                "Explore digital learning materials and other academic resources.",
                e -> showMessage("E-learning Materials",
                        "E-learning portal and digital resources will be connected here.")));
        content.add(Box.createVerticalStrut(35));

        JPanel contact = new JPanel();
        contact.setLayout(new BoxLayout(contact, BoxLayout.Y_AXIS));
        contact.setBackground(LIGHT_BLUE);
        contact.setBorder(new EmptyBorder(22, 25, 22, 25));
        contact.setAlignmentX(Component.LEFT_ALIGNMENT);
        contact.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

        JLabel contactTitle = new JLabel("Contact Information");
        contactTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        contactTitle.setForeground(NAVY);
        contactTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel email = contactLine("Email: UbianHub@university.edu.ph");
        JLabel phone = contactLine("Phone: 09100000000");
        JLabel location = contactLine("Location: Kumintang Ibaba, Batangas City");

        contact.add(contactTitle);
        contact.add(Box.createVerticalStrut(12));
        contact.add(email);
        contact.add(Box.createVerticalStrut(7));
        contact.add(phone);
        contact.add(Box.createVerticalStrut(7));
        contact.add(location);
        content.add(contact);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setBackground(Color.WHITE);

        root.add(header, BorderLayout.NORTH);
        root.add(scrollPane, BorderLayout.CENTER);
        return root;
    }

    private void showBooksWithRecommendations(String title, BookArray books, BookArray recommendations) {
        if (books == null || books.isEmpty()) {
            showMessage(title, "No matching books were found.");
            return;
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(780, 440));

        panel.add(buildBooksTableScroll(books, 190));
        panel.add(Box.createVerticalStrut(14));

        JLabel recLabel = new JLabel("Related Recommendations (Graph)");
        recLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        recLabel.setForeground(NAVY);
        recLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(recLabel);
        panel.add(Box.createVerticalStrut(6));

        if (recommendations == null || recommendations.isEmpty()) {
            JLabel empty = new JLabel("No additional related books found.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(empty);
        } else {
            JScrollPane recScroll = buildBooksTableScroll(recommendations, 150);
            recScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(recScroll);
        }

        JOptionPane.showMessageDialog(
                this, panel, title + " — " + books.size() + " book(s)",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private JScrollPane buildBooksTableScroll(BookArray books, int height) {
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
        scrollPane.setPreferredSize(new Dimension(760, height));
        return scrollPane;
    }

    private void borrowCardActionPerformed(ActionEvent evt) {
        BooksFrame booksFrame = new BooksFrame();
        booksFrame.setVisible(true);
        this.dispose();
    }

    private void reserveActionPerformed(ActionEvent evt) {
        closeMenu();
        RoomSchedulingFrame room = new RoomSchedulingFrame();
        room.setVisible(true);
        this.dispose();
    }

    private void schedulingCardActionPerformed(ActionEvent evt) {
        RoomSchedulingFrame room = new RoomSchedulingFrame();
        room.setVisible(true);
        this.dispose();
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 28));
        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel contactLine(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextArea paragraph(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        area.setForeground(TEXT);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setBorder(null);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        area.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        return area;
    }

    private JPanel featureCard(String symbol, String title, String description, ActionListener onClick) {
        JPanel card = new JPanel(new BorderLayout(18, 0));
        card.setBackground(new Color(248, 251, 253));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 233, 238)),
                new EmptyBorder(18, 20, 18, 20)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        card.setPreferredSize(new Dimension(700, 105));

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));
        icon.setForeground(BLUE);
        icon.setOpaque(true);
        icon.setBackground(LIGHT_BLUE);
        icon.setPreferredSize(new Dimension(65, 65));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 18));
        heading.setForeground(TEXT);

        JLabel detail = new JLabel(description);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detail.setForeground(new Color(105, 115, 123));

        textPanel.add(heading);
        textPanel.add(Box.createVerticalStrut(7));
        textPanel.add(detail);

        card.add(icon, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);

        if (onClick != null) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.actionPerformed(
                            new ActionEvent(card, ActionEvent.ACTION_PERFORMED, title));
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBackground(new Color(240, 247, 252));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBackground(new Color(248, 251, 253));
                }
            });
        }

        return card;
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
            BooksFrame book = new BooksFrame();
            book.setVisible(true);
            this.dispose();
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
            services.setText(servicesSubmenu.isVisible()
                    ? "Services   " : "Services   ");
            drawer.revalidate();
            drawer.repaint();
        });

        home.addActionListener(e -> closeMenu());
        whatsNew.addActionListener(e -> {
            closeMenu();
            showMessage("What's New", "Updates and announcements will appear here.");
        });
        books.addActionListener(e -> {
            closeMenu();
            BooksFrame book = new BooksFrame();
            book.setVisible(true);
            this.dispose();
        });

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

    /**
     * Glass-pane overlay: displays a blurred snapshot behind the sliding drawer.
     */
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
            1f/25, 1f/25, 1f/25, 1f/25, 1f/25,
            1f/25, 1f/25, 1f/25, 1f/25, 1f/25,
            1f/25, 1f/25, 1f/25, 1f/25, 1f/25,
            1f/25, 1f/25, 1f/25, 1f/25, 1f/25,
            1f/25, 1f/25, 1f/25, 1f/25, 1f/25
        };
        Kernel kernel = new Kernel(5, 5, matrix);
        ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        return op.filter(source, null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainDashboardFrame().setVisible(true));
    }
}