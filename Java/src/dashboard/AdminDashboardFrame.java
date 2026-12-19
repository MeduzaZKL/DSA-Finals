package dashboard;

import catalog.Book;
import catalog.BookArray;
import catalog.BookHelper;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import roomscheduling.RoomReservation;
import roomscheduling.RoomScheduleManager;

import BorrowBook.BorrowManager;
import BorrowBook.BorrowRecord;
import java.util.LinkedList;
import java.util.Queue;

public class AdminDashboardFrame extends JFrame {
	
    private static final Color NAVY = new Color(0, 78, 116);
    private static final Color NAVY_DARK = new Color(0, 67, 101);
    private static final Color BLUE = new Color(0, 102, 153);
    private static final Color LIGHT_BLUE = new Color(235, 244, 249);
    private static final Color PAGE_BG = new Color(237, 245, 250);
    private static final Color BORDER = new Color(210, 221, 229);
    private static final Color TEXT = new Color(35, 45, 54);

    private final BookHelper bookHelper;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    
    private JLabel totalBooksValue;
    private JLabel inventoryCountValue;
    private JLabel pendingRoomRequestsValue;
    private JTable booksTable;
    private DefaultTableModel booksModel;
    private JTable roomRequestsTable;
    private DefaultTableModel roomRequestsModel;
    private JTable approvedRoomRequestsTable;
    private DefaultTableModel approvedRoomRequestsModel;

    private final BorrowManager borrowManager = new BorrowManager();
    private Queue<BorrowRecord> borrowQueue = new LinkedList<>();
    private JLabel pendingValue;
    private JLabel queueCountValue;
    private JTable requestsTable;
    private DefaultTableModel requestsModel;

    public AdminDashboardFrame() {
        this(new BookHelper());
    }

    public AdminDashboardFrame(BookHelper helper) {
        this.bookHelper = helper;

        setTitle("UbianHub Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null);

        setContentPane(buildMainLayout());
        refreshBookTable();
        showOverview();
    }

    private JPanel buildMainLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(19, 26, 19, 26));

        JLabel brand = new JLabel("\uD83D\uDCD6  UbianHub Admin Command Center");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brand.setForeground(Color.BLACK);

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
        JLabel account = new JLabel("Logged in: Admin  |  " + date);
        account.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        account.setForeground(TEXT);

        header.add(brand, BorderLayout.WEST);
        header.add(account, BorderLayout.EAST);

        JPanel sidebar = buildSidebar();

        contentPanel.setOpaque(false);
        contentPanel.add(buildOverviewPage(), "overview");
        contentPanel.add(buildInventoryPage(), "inventory");
<<<<<<< HEAD
        contentPanel.add(buildRequestsPage(), "requests");
=======
        contentPanel.add(buildRoomSchedulingPage(), "rooms");
>>>>>>> 5133a690d3103546cab1b838521babe072cec0d4

        root.add(header, BorderLayout.NORTH);
        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(new EmptyBorder(24, 14, 20, 14));

        JLabel section = new JLabel("UBIANHUB ADMIN");
        section.setFont(new Font("Segoe UI", Font.BOLD, 14));
        section.setForeground(new Color(165, 211, 234));
        section.setBorder(new EmptyBorder(5, 12, 18, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(section);
        sidebar.add(sidebarButton("Overview Dashboard", true, this::showOverview));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(sidebarButton("Books Inventory", false, this::showInventory));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(sidebarButton("Borrowing Requests", false, this::showRequests));
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(sidebarButton("Room Scheduling", false,
                this::showRoomScheduling));

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(45, 119, 151));
        separator.setBackground(new Color(45, 119, 151));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(separator);
        sidebar.add(Box.createVerticalStrut(18));
        sidebar.add(sidebarButton("Logout / Exit", false, this::confirmExit));
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton sidebarButton(String text, boolean selected, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(selected ? new Color(35, 112, 148) : NAVY);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(13, 14, 13, 10));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        return button;
    }

    private JPanel buildOverviewPage() {
        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(30, 28, 28, 28));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Command Overview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.BLACK);

        JLabel subtitle = new JLabel("Quick summary of library operations");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(85, 98, 108));

        body.add(title);
        body.add(Box.createVerticalStrut(4));
        body.add(subtitle);
        body.add(Box.createVerticalStrut(26));

        JPanel stats = new JPanel(new GridLayout(1, 3, 18, 0));
        stats.setOpaque(false);
        totalBooksValue = new JLabel("0");
        stats.add(statCard("Total Book Titles", totalBooksValue, "Registered in system"));
<<<<<<< HEAD
        pendingValue = new JLabel("0");
        stats.add(statCard("Pending Borrow Requests", pendingValue, "Waiting for approval"));
        stats.add(statCard("Study Room Requests", new JLabel("—"), "Not connected yet"));
=======
        stats.add(statCard("Pending Borrow Requests", new JLabel("—"), "Not connected yet"));
        pendingRoomRequestsValue = new JLabel("0");
        stats.add(statCard("Study Room Requests", pendingRoomRequestsValue, "Pending admin approval"));
>>>>>>> 5133a690d3103546cab1b838521babe072cec0d4
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 135));
        stats.setPreferredSize(new Dimension(900, 135));

        body.add(stats);
        body.add(Box.createVerticalStrut(26));

        JPanel lower = new JPanel(new GridLayout(1, 2, 18, 0));
        lower.setOpaque(false);
        lower.add(quickActionsCard());
        lower.add(recentActivityCard());
        lower.setPreferredSize(new Dimension(900, 275));
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 275));
        body.add(lower);

        page.add(body, BorderLayout.NORTH);
        return page;
    }

    private JPanel statCard(String heading, JLabel value, String note) {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(heading);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        value.setFont(new Font("Segoe UI", Font.BOLD, 30));
        value.setForeground(Color.BLACK);
        JLabel detail = new JLabel(note);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detail.setForeground(new Color(95, 105, 112));

        card.add(label);
        card.add(Box.createVerticalStrut(8));
        card.add(value);
        card.add(Box.createVerticalStrut(3));
        card.add(detail);
        return card;
    }

    private JPanel quickActionsCard() {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = cardHeading("Quick Actions & Overview");
        JLabel welcome = new JLabel("Welcome back, Administrator!");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton manage = actionButton("Manage Books");
        manage.addActionListener(e -> showInventory());

        card.add(heading);
        card.add(Box.createVerticalStrut(18));
        card.add(welcome);
        card.add(Box.createVerticalStrut(12));
        card.add(Box.createVerticalStrut(18));
        card.add(manage);
        return card;
    }

    private JPanel recentActivityCard() {
        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(cardHeading("Recent Activity"));
        card.add(Box.createVerticalStrut(20));

        JLabel note = new JLabel("<html><div style='width:330px'>"
                + "Room reservation requests are available for review and approval "
                + "in Room Scheduling."
                + "</div></html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        note.setForeground(TEXT);
        card.add(note);
        return card;
    }

    private JPanel buildInventoryPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(30, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel headings = new JPanel();
        headings.setOpaque(false);
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Books Inventory");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel subtitle = new JLabel("Add, view, and remove books from the catalog");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(85, 98, 108));
        headings.add(title);
        headings.add(Box.createVerticalStrut(4));
        headings.add(subtitle);

        JButton addButton = actionButton("+  Add Book");
        addButton.addActionListener(e -> addBookDialog());

        top.add(headings, BorderLayout.WEST);
        top.add(addButton, BorderLayout.EAST);

        JPanel tableCard = whiteCard();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel inventoryTitle = cardHeading("Registered Books");
        inventoryCountValue = new JLabel("0 books");
        inventoryCountValue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inventoryCountValue.setForeground(new Color(90, 100, 108));
        tableHeader.add(inventoryTitle, BorderLayout.WEST);
        tableHeader.add(inventoryCountValue, BorderLayout.EAST);

        booksModel = new DefaultTableModel(
                new Object[]{"Title", "Author", "Subject", "Year", "ISBN"}, 0) {
            	public boolean isCellEditable(int row, int column) { return false; }
        };
        booksTable = new JTable(booksModel);
        booksTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        booksTable.setRowHeight(30);
        booksTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        booksTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        booksTable.getTableHeader().setBackground(LIGHT_BLUE);
        booksTable.setFillsViewportHeight(true);

        JScrollPane scroll = new JScrollPane(booksTable);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JButton removeButton = new JButton("Remove Selected Book");
        removeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        removeButton.setForeground(Color.WHITE);
        removeButton.setBackground(new Color(196, 57, 66));
        removeButton.setFocusPainted(false);
        removeButton.setBorder(new EmptyBorder(10, 16, 10, 16));
        removeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeButton.addActionListener(e -> removeSelectedBook());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(removeButton);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(actions, BorderLayout.SOUTH);

        page.add(top, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildRoomSchedulingPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(30, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JPanel headings = new JPanel();
        headings.setOpaque(false);
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Room Scheduling");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel subtitle = new JLabel("Review pending requests and view approved reservations");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(85, 98, 108));
        headings.add(title);
        headings.add(Box.createVerticalStrut(4));
        headings.add(subtitle);

        JButton refreshButton = actionButton("Refresh");
        refreshButton.addActionListener(e -> refreshRoomRequests());
        top.add(headings, BorderLayout.WEST);
        top.add(refreshButton, BorderLayout.EAST);

        JPanel tableCard = whiteCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.add(cardHeading("Room Reservations"), BorderLayout.WEST);

        Object[] pendingColumns = {"Student", "Student ID", "Room", "Date", "Time",
            "Attendees", "Purpose", "Requested At"};
        Object[] approvedColumns = {"Student", "Student ID", "Room", "Date", "Time",
            "Attendees", "Purpose", "Requested At", "Approved At"};
        roomRequestsModel = createRoomRequestsModel(pendingColumns);
        roomRequestsTable = createRoomRequestsTable(roomRequestsModel);
        roomRequestsTable.setRowSelectionAllowed(false);
        approvedRoomRequestsModel = createRoomRequestsModel(approvedColumns);
        approvedRoomRequestsTable = createRoomRequestsTable(approvedRoomRequestsModel);

        JScrollPane pendingScroll = new JScrollPane(roomRequestsTable);
        pendingScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        JScrollPane approvedScroll = new JScrollPane(approvedRoomRequestsTable);
        approvedScroll.setBorder(BorderFactory.createLineBorder(BORDER));

        JButton approveButton = actionButton("Approve Next Request");
        approveButton.addActionListener(e -> approveNextRoomRequest());
        JButton rejectButton = actionButton("Reject Next Request");
        rejectButton.setForeground(new Color(150, 35, 40));
        rejectButton.setBackground(new Color(255, 235, 236));
        rejectButton.addActionListener(e -> rejectNextRoomRequest());

        JPanel pendingActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pendingActions.setOpaque(false);
        pendingActions.add(rejectButton);
        pendingActions.add(approveButton);

        JPanel pendingTab = new JPanel(new BorderLayout(0, 12));
        pendingTab.setOpaque(false);
        JLabel queueNote = new JLabel(
                "The requests are listed oldest-first. Approve or reject the oldest request in the queue.");
        queueNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueNote.setForeground(new Color(85, 98, 108));
        pendingTab.add(queueNote, BorderLayout.NORTH);
        pendingTab.add(pendingScroll, BorderLayout.CENTER);
        pendingTab.add(pendingActions, BorderLayout.SOUTH);

        JTabbedPane requestTabs = new JTabbedPane();
        requestTabs.addTab("Pending Requests", pendingTab);
        requestTabs.addTab("Approved Requests", approvedScroll);

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(requestTabs, BorderLayout.CENTER);

        page.add(top, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private DefaultTableModel createRoomRequestsModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createRoomRequestsTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(LIGHT_BLUE);
        table.setFillsViewportHeight(true);
        return table;
    }

    private JPanel whiteCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        return panel;
    }

    private JLabel cardHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 19));
        label.setForeground(Color.BLACK);
        return label;
    }

    private JButton actionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(new Color(25, 43, 52));
        button.setBackground(LIGHT_BLUE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 15, 9, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void refreshBookTable() {
        if (booksModel == null) return;

        booksModel.setRowCount(0);
        BookArray books = bookHelper.getAllBooksSorted();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            booksModel.addRow(new Object[]{
                    book.getTitle(), book.getAuthor(), book.getSubject(),
                    book.getYear(), book.getIsbn()
            });
        }

        if (inventoryCountValue != null) {
            inventoryCountValue.setText(books.size() + " book(s)");
        }
        if (totalBooksValue != null) {
            totalBooksValue.setText(String.valueOf(books.size()));
        }
    }

    private void addBookDialog() {
        JTextField title = new JTextField(22);
        JTextField author = new JTextField(22);
        JTextField subject = new JTextField(22);
        JTextField year = new JTextField(22);
        JTextField isbn = new JTextField(22);

        JPanel form = new JPanel(new GridLayout(5, 2, 9, 9));
        form.add(new JLabel("Book Title:"));
        form.add(title);
        form.add(new JLabel("Author:"));
        form.add(author);
        form.add(new JLabel("Subject:"));
        form.add(subject);
        form.add(new JLabel("Publication Year:"));
        form.add(year);
        form.add(new JLabel("ISBN:"));
        form.add(isbn);
        
        int result = JOptionPane.showConfirmDialog(this, form, "Add New Book",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int publicationYear = Integer.parseInt(year.getText().trim());
            bookHelper.addBook(title.getText(), author.getText(),
                    subject.getText(), publicationYear, isbn.getText());
            refreshBookTable();
            JOptionPane.showMessageDialog(this, "Book added successfully.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid publication year.",
                    "Invalid Year", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Unable to Add Book", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void removeSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a book from the table first.",
                    "No Book Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String isbn = String.valueOf(booksModel.getValueAt(selectedRow, 4));
        String title = String.valueOf(booksModel.getValueAt(selectedRow, 0));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove \"" + title + "\" from the catalog?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (bookHelper.removeBookByIsbn(isbn)) {
                refreshBookTable();
                JOptionPane.showMessageDialog(this, "Book removed successfully.",
                        "Removed", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private JPanel buildRequestsPage() {
    JPanel page = new JPanel(new BorderLayout(0, 18));
    page.setOpaque(false);
    page.setBorder(new EmptyBorder(30, 28, 28, 28));

    JPanel headings = new JPanel();
    headings.setOpaque(false);
    headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
    JLabel title = new JLabel("Borrowing Requests");
    title.setFont(new Font("Segoe UI", Font.BOLD, 28));
    JLabel subtitle = new JLabel("Requests are served in the order they were submitted (queue)");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(85, 98, 108));
    headings.add(title);
    headings.add(Box.createVerticalStrut(4));
    headings.add(subtitle);

    JPanel tableCard = whiteCard();
    tableCard.setLayout(new BorderLayout(0, 12));

    JPanel tableHeader = new JPanel(new BorderLayout());
    tableHeader.setOpaque(false);
    queueCountValue = new JLabel("0 pending");
    queueCountValue.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    queueCountValue.setForeground(new Color(90, 100, 108));
    tableHeader.add(cardHeading("Pending Queue"), BorderLayout.WEST);
    tableHeader.add(queueCountValue, BorderLayout.EAST);

    requestsModel = new DefaultTableModel(
            new Object[]{"#", "Record ID", "Student No.", "Name", "Book ID",
                    "Book Title", "Borrow Date", "Return Date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    requestsTable = new JTable(requestsModel);
    requestsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    requestsTable.setRowHeight(30);
    requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    requestsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    requestsTable.getTableHeader().setBackground(LIGHT_BLUE);
    requestsTable.setFillsViewportHeight(true);

    JScrollPane scroll = new JScrollPane(requestsTable);
    scroll.setBorder(BorderFactory.createLineBorder(BORDER));

    JButton rejectButton = colorButton("Reject Front Request", new Color(196, 57, 66));
    rejectButton.addActionListener(e -> processFrontRequest(false));
    JButton acceptButton = colorButton("Accept Front Request", new Color(34, 139, 84));
    acceptButton.addActionListener(e -> processFrontRequest(true));

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
    actions.setOpaque(false);
    actions.add(rejectButton);
    actions.add(acceptButton);

    tableCard.add(tableHeader, BorderLayout.NORTH);
    tableCard.add(scroll, BorderLayout.CENTER);
    tableCard.add(actions, BorderLayout.SOUTH);

    page.add(headings, BorderLayout.NORTH);
    page.add(tableCard, BorderLayout.CENTER);
    return page;
   }

    private JButton colorButton(String text, Color color) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI", Font.BOLD, 14));
    button.setForeground(Color.WHITE);
    button.setBackground(color);
    button.setFocusPainted(false);
    button.setBorder(new EmptyBorder(10, 16, 10, 16));
    button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return button;
    }

    private void refreshRequests() {
    borrowQueue = borrowManager.getPendingQueue();

    if (requestsModel != null) {
        requestsModel.setRowCount(0);
        int position = 1;
        for (BorrowRecord r : borrowQueue) {
            requestsModel.addRow(new Object[]{position++, r.getRecordId(),
                    r.getStudentNumber(), r.getFullName(), r.getBookId(),
                    r.getBookTitle(), r.getBorrowDate(), r.getReturnDate()});
        }
        if (requestsModel.getRowCount() > 0) requestsTable.setRowSelectionInterval(0, 0);
    }
    if (queueCountValue != null) queueCountValue.setText(borrowQueue.size() + " pending");
    if (pendingValue != null) pendingValue.setText(String.valueOf(borrowQueue.size()));
    }

    private void processFrontRequest(boolean accept) {
    BorrowRecord front = borrowQueue.peek();
    if (front == null) {
        JOptionPane.showMessageDialog(this, "There are no pending requests.",
                "Queue Empty", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    String action = accept ? "Accept" : "Reject";
    int confirm = JOptionPane.showConfirmDialog(this,
            action + " request " + front.getRecordId() + "?\n"
                    + front.getFullName() + " - " + front.getBookTitle(),
            "Confirm " + action, JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    borrowQueue.poll(); // remove from the front of the queue
    borrowManager.updateStatus(front.getRecordId(), accept ? "APPROVED" : "REJECTED");
    refreshRequests();
    }

    private void showOverview() {
<<<<<<< HEAD
    contentLayout.show(contentPanel, "overview");
    refreshBookTable();
    refreshRequests();
    }

    private void showRequests() {
    contentLayout.show(contentPanel, "requests");
    refreshRequests();
=======
        contentLayout.show(contentPanel, "overview");
        refreshBookTable();
        refreshRoomRequests();
>>>>>>> 5133a690d3103546cab1b838521babe072cec0d4
    }

    private void showInventory() {
        contentLayout.show(contentPanel, "inventory");
        refreshBookTable();
    }

    private void showRoomScheduling() {
        contentLayout.show(contentPanel, "rooms");
        refreshRoomRequests();
    }

    private void refreshRoomRequests() {
        if (roomRequestsModel == null || approvedRoomRequestsModel == null) return;

        try {
            RoomScheduleManager manager = RoomScheduleManager.getInstance();
            RoomReservation[] pending = manager.getPendingRequests();
            RoomReservation[] approved = manager.getApprovedQueue();
            roomRequestsModel.setRowCount(0);
            addRoomRequestsToModel(roomRequestsModel, pending, false);
            approvedRoomRequestsModel.setRowCount(0);
            addRoomRequestsToModel(approvedRoomRequestsModel, approved, true);
            if (pendingRoomRequestsValue != null) {
                pendingRoomRequestsValue.setText(String.valueOf(pending.length));
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load room reservation requests: " + ex.getMessage(),
                    "Room Scheduling Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addRoomRequestsToModel(DefaultTableModel model, RoomReservation[] requests,
            boolean includeApprovedAt) {
        for (RoomReservation request : requests) {
            Object[] row = {
                    request.getStudentName(), request.getStudentId(), request.getRoom(),
                    request.getDate(), request.getTimeSlot(), request.getAttendees(),
                    request.getPurpose(), request.getRequestedAt()
            };
            if (includeApprovedAt) {
                row = new Object[]{
                        request.getStudentName(), request.getStudentId(), request.getRoom(),
                        request.getDate(), request.getTimeSlot(), request.getAttendees(),
                        request.getPurpose(), request.getRequestedAt(),
                        request.getApprovedAt().isEmpty() ? "Not recorded" : request.getApprovedAt()
                };
            }
            model.addRow(row);
        }
    }

    private void approveNextRoomRequest() {
        try {
            RoomScheduleManager manager = RoomScheduleManager.getInstance();
            if (manager.getPendingRequests().length == 0) {
                JOptionPane.showMessageDialog(this, "There are no pending requests to approve.",
                        "No Pending Requests", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            RoomReservation approved = manager.approveNextPendingRequest();
            refreshRoomRequests();
            JOptionPane.showMessageDialog(this,
                    "The request for " + approved.getStudentName() + " has been approved. A notification has been sent to " + approved.getStudentName() + ".",
                    "Request Approved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to approve the room reservation request: " + ex.getMessage(),
                    "Room Scheduling Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rejectNextRoomRequest() {
        try {
            RoomScheduleManager manager = RoomScheduleManager.getInstance();
            RoomReservation[] pending = manager.getPendingRequests();
            if (pending.length == 0) {
                JOptionPane.showMessageDialog(this, "There are no pending requests to reject.",
                        "No Pending Requests", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            RoomReservation nextRequest = pending[0];
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Reject the oldest request from " + nextRequest.getStudentName()
                            + " for " + nextRequest.getRoom() + " on "
                            + nextRequest.getDate() + "?",
                    "Confirm Rejection", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            RoomReservation rejected = manager.rejectNextPendingRequest();
            refreshRoomRequests();
            JOptionPane.showMessageDialog(this,
                    "The request for " + rejected.getStudentName() + " has been rejected. A notification has been sent to " + rejected.getStudentName() + ".",
                    "Request Rejected", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unable to reject the room reservation request: " + ex.getMessage(),
                    "Room Scheduling Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void placeholder(String feature) {
        JOptionPane.showMessageDialog(this,
                feature + " is not connected yet.",
                "Feature Not Connected", JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to exit the admin dashboard?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) dispose();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboardFrame().setVisible(true));
    }
}