package BorrowBook;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import catalog.Book;
import catalog.BookArray;
import catalog.BookHelper;
import dashboard.AppNavigator;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

public class BorrowBookFrame extends JFrame {

    // Palette matching MainDashboardFrame & RoomSchedulingFrame
    private static final Color NAVY = new Color(0, 78, 116);
    private static final Color BLUE = new Color(0, 102, 153);
    private static final Color LIGHT_BLUE = new Color(235, 245, 250);
    private static final Color TEXT = new Color(42, 52, 60);
    private static final Color TEXT_MUTED = new Color(105, 115, 123);
    private static final Color BORDER_COLOR = new Color(215, 222, 228);

    private static final String FONT = "Segoe UI";

    private JTextField nameField, studentNumField, phoneField, bookTitleField, bookIdField;
    private JComboBox<String> borrowDay, borrowMonth, borrowYear;
    private JComboBox<String> returnDay, returnMonth, returnYear;
    private JButton submitButton, cancelButton;
    private JTextField catalogSearchField;
    private final BookHelper bookHelper = new BookHelper();
    private final BorrowManager manager = new BorrowManager();

    public BorrowBookFrame() {
        setTitle("UbianHub - Borrow Book");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(AppNavigator.WINDOW_WIDTH, AppNavigator.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);

        buildUI();
        initDates();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 24, 15, 24));

        JButton backButton = new JButton("←");
        styleIconButton(backButton);
        backButton.setToolTipText("Back to Main Dashboard");
        backButton.addActionListener(e -> AppNavigator.home(this));

        catalogSearchField = createBlankTextField();
        catalogSearchField.setPreferredSize(new Dimension(360, 40));
        catalogSearchField.setToolTipText("Search by book title, author, subject, or ISBN");
        catalogSearchField.addActionListener(e -> searchCatalog());

        JButton searchButton = new JButton("⌕");
        styleIconButton(searchButton);
        searchButton.setToolTipText("Search");
        searchButton.addActionListener(e -> searchCatalog());

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(catalogSearchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JLabel brand = new JLabel("UbianHub");
        brand.setFont(new Font(FONT, Font.BOLD, 16));
        brand.setForeground(NAVY);

        header.add(backButton, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.CENTER);
        header.add(brand, BorderLayout.EAST);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 14));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(8, 36, 24, 36));

        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        titlePanel.setBackground(Color.WHITE);

        JPanel textHeaderPanel = new JPanel();
        textHeaderPanel.setLayout(new BoxLayout(textHeaderPanel, BoxLayout.Y_AXIS));
        textHeaderPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Borrow a Book");
        titleLabel.setFont(new Font(FONT, Font.BOLD, 24));
        titleLabel.setForeground(TEXT);

        JLabel subtitleLabel = new JLabel("Find and request physical copy of book.");
        subtitleLabel.setFont(new Font(FONT, Font.PLAIN, 14));
        subtitleLabel.setForeground(TEXT_MUTED);

        textHeaderPanel.add(titleLabel);
        textHeaderPanel.add(Box.createVerticalStrut(2));
        textHeaderPanel.add(subtitleLabel);

        titlePanel.add(textHeaderPanel);

        JPanel splitPanel = new JPanel(new GridBagLayout());
        splitPanel.setBackground(Color.WHITE);
        GridBagConstraints outerGbc = new GridBagConstraints();

        outerGbc.gridx = 0;
        outerGbc.gridy = 0;
        outerGbc.weightx = 0.72;
        outerGbc.weighty = 1.0;
        outerGbc.fill = GridBagConstraints.BOTH;
        outerGbc.anchor = GridBagConstraints.NORTHWEST;
        outerGbc.insets = new Insets(0, 0, 0, 18);
        splitPanel.add(buildFormCard(), outerGbc);

        outerGbc.gridx = 1;
        outerGbc.weightx = 0.28;
        outerGbc.fill = GridBagConstraints.HORIZONTAL;
        outerGbc.insets = new Insets(0, 0, 0, 0);
        splitPanel.add(buildInfoCard(), outerGbc);

        contentPanel.add(titlePanel, BorderLayout.NORTH);
        contentPanel.add(splitPanel, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getViewport().setBackground(Color.WHITE);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    private JPanel buildFormCard() {
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(24, 24, 22, 24)));

        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(0, 0, 14, 16);
        fgbc.anchor = GridBagConstraints.WEST;
        fgbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = createBlankTextField();
        studentNumField = createBlankTextField();
        phoneField = createBlankTextField();
        bookTitleField = createBlankTextField();
        bookIdField = createBlankTextField();

        borrowDay = createComboBox(new String[0], 64);
        borrowMonth = createComboBox(monthNames(), 125);
        borrowYear = createComboBox(yearNames(), 82);
        returnDay = createComboBox(new String[0], 64);
        returnMonth = createComboBox(monthNames(), 125);
        returnYear = createComboBox(yearNames(), 82);

        int row = 0;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Full Name:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(nameField, fgbc);
        row++;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Student Number:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(studentNumField, fgbc);
        row++;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Phone Number:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(phoneField, fgbc);
        row++;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Book Title:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(bookTitleField, fgbc);
        row++;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Book ID:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(bookIdField, fgbc);
        row++;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Borrow Date:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(datePanel(borrowDay, borrowMonth, borrowYear), fgbc);
        row++;

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Return Date:"), fgbc);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(datePanel(returnDay, returnMonth, returnYear), fgbc);
        row++;

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);

        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font(FONT, Font.BOLD, 14));
        cancelButton.setForeground(TEXT);
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 18, 8, 18)));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> dispose());

        submitButton = new JButton("Submit Request");
        submitButton.setFont(new Font(FONT, Font.BOLD, 14));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(BLUE);
        submitButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 1, true),
                new EmptyBorder(8, 20, 8, 20)));
        submitButton.setFocusPainted(false);
        submitButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        submitButton.addActionListener(this::submitActionPerformed);

        buttonRow.add(cancelButton);
        buttonRow.add(submitButton);

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.gridwidth = 2;
        fgbc.insets = new Insets(6, 0, 0, 0);
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        formCard.add(buttonRow, fgbc);

        return formCard;
    }

    private JPanel buildInfoCard() {
        JPanel infoCard = new JPanel();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBackground(LIGHT_BLUE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(208, 228, 240), 1, true),
                new EmptyBorder(22, 22, 22, 22)));
        infoCard.setPreferredSize(new Dimension(280, 320));
        infoCard.setMaximumSize(new Dimension(310, 420));

        JLabel infoTitle = new JLabel("Book Availability & Rules");
        infoTitle.setFont(new Font(FONT, Font.BOLD, 16));
        infoTitle.setForeground(TEXT);
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoCard.add(infoTitle);
        infoCard.add(createRuleHeader("Book Borrowing Guidelines"));
        infoCard.add(createRulesArea(
                "• Max 3–5 books borrowed at a time (up to 7–14 days)\n"
                + "• Overnight reserve books due by 9:00 AM next school day\n"
                + "• Overdue fine of ₱5.00–₱10.00 per day applies\n"
                + "• Valid Student ID required; no overdue balances allowed"));

        infoCard.add(createRuleHeader("For damaged/lost books"));
        infoCard.add(createRulesArea(
                "• Lost or damaged books must be replaced or paid in full"));

        infoCard.add(createRuleHeader("For room-use materials"));
        infoCard.add(createRulesArea(
                "• Reference books and theses are for library room use only"));

        JSeparator divider = new JSeparator(SwingConstants.HORIZONTAL);
        divider.setForeground(new Color(205, 224, 236));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel availabilityLabel = new JLabel("▦  Available Books Today: 142/150");
        availabilityLabel.setFont(new Font(FONT, Font.BOLD, 14));
        availabilityLabel.setForeground(TEXT);
        availabilityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        availabilityLabel.setBorder(new EmptyBorder(12, 0, 0, 0));

        infoCard.add(Box.createVerticalStrut(14));
        infoCard.add(divider);
        infoCard.add(availabilityLabel);

        return infoCard;
    }

    private JLabel createRuleHeader(String text) {
        JLabel header = new JLabel(text);
        header.setFont(new Font(FONT, Font.BOLD, 13));
        header.setForeground(TEXT);
        header.setBorder(new EmptyBorder(12, 0, 6, 0));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        return header;
    }

    private JTextArea createRulesArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font(FONT, Font.PLAIN, 13));
        area.setForeground(TEXT);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    private JLabel createRowLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(FONT, Font.BOLD, 14));
        label.setForeground(TEXT);
        return label;
    }

    private JTextField createBlankTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font(FONT, Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        return field;
    }

    private JComboBox<String> createComboBox(String[] items, int width) {
        JComboBox<String> combo = new JComboBox<>(new DefaultComboBoxModel<>(items));
        combo.setFont(new Font(FONT, Font.PLAIN, 14));
        combo.setForeground(TEXT);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        combo.setPreferredSize(new Dimension(width, 34));
        return combo;
    }

    private void styleIconButton(JButton button) {
        button.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 25));
        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JPanel datePanel(JComboBox<String> day, JComboBox<String> month, JComboBox<String> year) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        p.setOpaque(false);
        p.add(day);
        p.add(month);
        p.add(year);
        return p;
    }

    private String[] monthNames() {
        String[] names = new String[12];
        for (Month m : Month.values()) {
            names[m.ordinal()] = m.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        }
        return names;
    }

    private String[] yearNames() {
        int y = LocalDate.now().getYear();
        return new String[]{String.valueOf(y), String.valueOf(y + 1), String.valueOf(y + 2)};
    }

    private void initDates() {
        LocalDate today = LocalDate.now();
        String currentMonth = today.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String currentYear = String.valueOf(today.getYear());

        setToday(borrowDay, borrowMonth, borrowYear, currentMonth, currentYear, today);
        setToday(returnDay, returnMonth, returnYear, currentMonth, currentYear, today);

        bindDateBoxes(borrowDay, borrowMonth, borrowYear);
        bindDateBoxes(returnDay, returnMonth, returnYear);
    }

    private void setToday(JComboBox<String> day, JComboBox<String> month, JComboBox<String> year,
            String monthName, String yearName, LocalDate today) {
        month.setSelectedItem(monthName);
        year.setSelectedItem(yearName);
        refreshDays(day, month, year);
        day.setSelectedItem(String.valueOf(today.getDayOfMonth()));
    }

    private void bindDateBoxes(JComboBox<String> day, JComboBox<String> month, JComboBox<String> year) {
        month.addActionListener(e -> refreshDays(day, month, year));
        year.addActionListener(e -> refreshDays(day, month, year));
    }

    private void refreshDays(JComboBox<String> day, JComboBox<String> month, JComboBox<String> year) {
        if (month.getSelectedIndex() < 0 || year.getSelectedItem() == null) {
            return;
        }
        int maxDays = YearMonth.of(Integer.parseInt((String) year.getSelectedItem()),
                month.getSelectedIndex() + 1).lengthOfMonth();
        if (day.getItemCount() == maxDays) {
            return;
        }
        int previous = Math.max(day.getSelectedIndex(), 0);
        day.removeAllItems();
        for (int d = 1; d <= maxDays; d++) {
            day.addItem(String.valueOf(d));
        }
        day.setSelectedIndex(Math.min(previous, maxDays - 1));
    }

    private void searchCatalog() {
        String query = catalogSearchField.getText().trim();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a title, author, subject, or ISBN.", "Search Books", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        BookArray results = bookHelper.searchBooks(query);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matching books were found.", "Search Results", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] columns = {"Title", "Author", "Subject", "Year", "ISBN"};
        Object[][] rows = new Object[results.size()][columns.length];
        for (int i = 0; i < results.size(); i++) {
            Book book = results.get(i);
            rows[i][0] = book.getTitle();
            rows[i][1] = book.getAuthor();
            rows[i][2] = book.getSubject();
            rows[i][3] = book.getYear();
            rows[i][4] = book.getIsbn();
        }
        JTable table = new JTable(rows, columns);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(720, Math.min(320, 60 + results.size() * 27)));
        int choice = JOptionPane.showConfirmDialog(this, scroll,
                "Select a book (double-click a row, then press OK)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        int selected = table.getSelectedRow();
        if (choice == JOptionPane.OK_OPTION && selected >= 0) {
            bookTitleField.setText(String.valueOf(table.getValueAt(selected, 0)));
            bookIdField.setText(String.valueOf(table.getValueAt(selected, 4)));
        }
    }

    private void submitActionPerformed(java.awt.event.ActionEvent evt) {
        String name = nameField.getText().trim();
        String studentNum = studentNumField.getText().trim();
        String phone = phoneField.getText().trim();
        String title = bookTitleField.getText().trim();
        String bookId = bookIdField.getText().trim();

        if (name.isEmpty() || studentNum.isEmpty() || phone.isEmpty()
                || title.isEmpty() || bookId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate borrow = readDate(borrowDay, borrowMonth, borrowYear);
        LocalDate ret = readDate(returnDay, returnMonth, returnYear);

        if (!ret.isAfter(borrow)) {
            JOptionPane.showMessageDialog(this, "Return date must be after the borrow date.",
                    "Invalid Dates", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String error = manager.submitRequest(studentNum, name, phone, bookId, title, borrow, ret);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Request Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Request submitted! Wait for admin approval.");
        dispose();
    }

    private LocalDate readDate(JComboBox<String> day, JComboBox<String> month, JComboBox<String> year) {
        return LocalDate.of(Integer.parseInt((String) year.getSelectedItem()),
                month.getSelectedIndex() + 1,
                Integer.parseInt((String) day.getSelectedItem()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BorrowBookFrame().setVisible(true));
    }
}