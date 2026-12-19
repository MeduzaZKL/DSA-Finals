package BorrowBook;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.JOptionPane;

/**
 *
 * @author Rain Cielo
 */
public class BorrowBookFrame extends JFrame {

    private static final Color TEXT_DARK = new Color(26, 32, 44);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color LINE = new Color(229, 231, 235);
    private static final Color PRIMARY = new Color(11, 106, 156);

    private static final String FONT = "Segoe UI";

    private JTextField nameField, studentNumField, phoneField, bookTitleField, bookIdField;
    private JComboBox<String> borrowDay, borrowMonth, borrowYear;
    private JComboBox<String> returnDay, returnMonth, returnYear;
    private JButton submitButton, cancelButton;
    private final BorrowManager manager = new BorrowManager();

    public BorrowBookFrame() {
        setTitle("UbianHub - Borrow Book");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buildUI();
        initDates();

        setSize(1200, 880);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }


    private void buildUI() {
        // Outer margins (same left/top spacing as the original design)
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(90, 50, 40, 30));

        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.82;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 30);
        center.add(buildFormPanel(), c);

        c.gridx = 1;
        c.weightx = 0.18;
        c.weighty = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.insets = new Insets(0, 0, 0, 0);
        center.add(buildInfoPanel(), c);

        root.add(center, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(root);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);
        getContentPane().setBackground(Color.WHITE);
        getContentPane().add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel title = new JLabel("Borrow a Book");
        title.setFont(new Font(FONT, Font.BOLD, 24));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Find and request physical copy of book.");
        subtitle.setFont(new Font(FONT, Font.PLAIN, 14));
        subtitle.setForeground(TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        return header;
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(55, 38, 25, 50)));

        nameField = createField();
        studentNumField = createField();
        phoneField = createField();
        bookTitleField = createField();
        bookIdField = createField();

        borrowDay = createCombo(new String[0], 56);
        borrowMonth = createCombo(monthNames(), 115);
        borrowYear = createCombo(yearNames(), 72);
        returnDay = createCombo(new String[0], 56);
        returnMonth = createCombo(monthNames(), 115);
        returnYear = createCombo(yearNames(), 72);

        int row = 0;
        addRow(form, row++, "Full Name:", nameField, 6);
        addRow(form, row++, "Student Number:", studentNumField, 6);
        addRow(form, row++, "Phone Number:", phoneField, 6);
        addRow(form, row++, "Book Title:", bookTitleField, 6);
        addRow(form, row++, "Book ID:", bookIdField, 6);
        addRow(form, row++, "Borrow Date:", datePanel(borrowDay, borrowMonth, borrowYear), 14);
        addRow(form, row++, "Return Date:", datePanel(returnDay, returnMonth, returnYear), 14);

        // Buttons: right-aligned, directly under the last row
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font(FONT, Font.BOLD, 14));
        cancelButton.setForeground(TEXT_DARK);
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setBorder(new CompoundBorder(new LineBorder(new Color(199, 205, 212)),
                new EmptyBorder(10, 24, 10, 24)));
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> dispose());

        submitButton = new JButton("Submit Request");
        submitButton.setFont(new Font(FONT, Font.BOLD, 14));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(PRIMARY);
        submitButton.setBorder(new EmptyBorder(11, 24, 11, 24));
        submitButton.setFocusPainted(false);
        submitButton.addActionListener(this::submitActionPerformed);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(Box.createHorizontalStrut(38));
        buttons.add(submitButton);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(28, 0, 0, 0);
        form.add(buttons, c);

        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.weighty = 1;
        form.add(Box.createVerticalGlue(), c);

        return form;
    }

    private JPanel buildInfoPanel() {
        JPanel info = new JPanel(new BorderLayout(0, 17));
        info.setBackground(new Color(240, 247, 252));
        info.setBorder(new CompoundBorder(new LineBorder(new Color(207, 226, 238)),
                new EmptyBorder(28, 25, 28, 25)));

        JLabel heading = new JLabel("Book Availability & Rules");
        heading.setFont(new Font(FONT, Font.BOLD, 14));
        heading.setForeground(new Color(10, 32, 44));
        info.add(heading, BorderLayout.NORTH);

        // Plain Swing rules panel; text wraps as the panel gets narrower
        JPanel rules = buildRulesPanel();
        rules.setBorder(new EmptyBorder(0, 0, 40, 0));
        info.add(rules, BorderLayout.CENTER);
        info.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                rules.revalidate(); // recompute wrapped text heights
            }
        });

        JLabel available = new JLabel("Available Books Today: 142/150");
        available.setFont(new Font(FONT, Font.BOLD, 14));
        available.setForeground(new Color(10, 32, 44));

        JPanel footer = new JPanel(new BorderLayout(0, 30));
        footer.setOpaque(false);
        footer.add(new JSeparator(), BorderLayout.NORTH);
        footer.add(available, BorderLayout.CENTER);
        info.add(footer, BorderLayout.SOUTH);

        return info;
    }

    private JPanel buildRulesPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);

        int row = 0;
        row = addSection(p, row, "Book Borrowing Guidelines",
                "Max 3\u20135 books borrowed at a time (up to 7\u201314 days)",
                "Overnight reserve books due by 9:00 AM next school day",
                "Overdue fine of \u20B15.00\u2013\u20B110.00 per day applies",
                "Valid Student ID required; no overdue balances allowed");
        row = addSection(p, row, "For damaged/lost books",
                "Lost or damaged books must be replaced or paid in full");
        row = addSection(p, row, "For room-use materials",
                "Reference books and theses are for library room use only");

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.weighty = 1;
        p.add(Box.createVerticalGlue(), c);
        return p;
    }

    private int addSection(JPanel p, int row, String title, String... bullets) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;

        JLabel heading = new JLabel(title);
        heading.setFont(new Font(FONT, Font.BOLD, 12));
        heading.setForeground(new Color(10, 32, 44));
        c.insets = new Insets(row == 0 ? 0 : 14, 0, 16, 0);
        c.gridy = row++;
        p.add(heading, c);

        for (String bullet : bullets) {
            JTextArea text = new WrappingText("\u2022 " + bullet, 300);
            text.setEditable(false);
            text.setFocusable(false);
            text.setOpaque(false);
            text.setLineWrap(true);
            text.setWrapStyleWord(true);
            text.setBorder(null);
            text.setFont(new Font(FONT, Font.PLAIN, 12));
            text.setForeground(TEXT_DARK);
            c.insets = new Insets(0, 0, 8, 0);
            c.gridy = row++;
            p.add(text, c);
        }
        return row;
    }

    private void addRow(JPanel panel, int row, String labelText, JComponent field, int vInset) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font(FONT, Font.BOLD, 14));
        label.setForeground(TEXT_DARK);
        label.setPreferredSize(new Dimension(190, 22));

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.weightx = 0;
        c.insets = new Insets(vInset, 0, vInset, 40);
        panel.add(label, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(vInset, 0, vInset, 0);
        panel.add(field, c);
    }

    private JTextField createField() {
        JTextField f = new JTextField();
        f.setFont(new Font(FONT, Font.PLAIN, 14));
        f.setBorder(new CompoundBorder(new LineBorder(LINE), new EmptyBorder(8, 10, 8, 10)));
        f.setPreferredSize(new Dimension(320, 50)); // width is only a minimum; it stretches
        return f;
    }

    /** Fixed-size dropdown (does not stretch when maximized). */
    private JComboBox<String> createCombo(String[] items, int width) {
        JComboBox<String> box = new JComboBox<>(new DefaultComboBoxModel<>(items));
        box.setFont(new Font(FONT, Font.PLAIN, 13));
        box.setBackground(Color.WHITE);
        Dimension size = new Dimension(width, 28);
        box.setPreferredSize(size);
        box.setMinimumSize(size);
        box.setMaximumSize(size);
        return box;
    }

    /** Day, Month, Year in a row, left-aligned with the text fields. */
    private JPanel datePanel(JComboBox<String> day, JComboBox<String> month, JComboBox<String> year) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        p.setOpaque(false);
        p.add(day);
        p.add(Box.createHorizontalStrut(30));
        p.add(month);
        p.add(Box.createHorizontalStrut(30));
        p.add(year);
        p.add(Box.createHorizontalGlue());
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

        // Attach listeners only after the initial values are set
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
        java.awt.EventQueue.invokeLater(() -> new BorrowBookFrame().setVisible(true));
    }

    private static class WrappingText extends JTextArea {

        private final int preferredWidth;

        WrappingText(String text, int preferredWidth) {
            super(text);
            this.preferredWidth = preferredWidth;
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.width = preferredWidth;
            return d;
        }

        @Override
        public Dimension getMinimumSize() {
            Dimension d = super.getMinimumSize();
            d.width = 50;
            return d;
        }
    }
}
