package roomscheduling;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RoomSchedulingFrame extends JFrame {

    // Palette matching MainDashboardFrame
    private static final Color NAVY = new Color(0, 78, 116);
    private static final Color BLUE = new Color(0, 102, 153);
    private static final Color LIGHT_BLUE = new Color(235, 245, 250);
    private static final Color TEXT = new Color(42, 52, 60);
    private static final Color BORDER_COLOR = new Color(215, 222, 228);

    public RoomSchedulingFrame() {
        setTitle("UbianHub - Study Room Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1080, 760);
        setMinimumSize(new Dimension(900, 660));
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        // 1. Top Navigation Bar
        JPanel header = new JPanel(new BorderLayout(15, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(15, 24, 15, 24));

        JButton backButton = new JButton("←");
        styleIconButton(backButton);
        backButton.setToolTipText("Back to Main Dashboard");
        backButton.addActionListener(this::backButtonActionPerformed);

        JTextField searchField = createBlankTextField();
        searchField.setPreferredSize(new Dimension(360, 40));
        searchField.setToolTipText("Search the library");

        JButton searchButton = new JButton("⌕");
        styleIconButton(searchButton);
        searchButton.setToolTipText("Search");

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JLabel brand = new JLabel("UbianHub");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brand.setForeground(NAVY);

        header.add(backButton, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.CENTER);
        header.add(brand, BorderLayout.EAST);

        // 2. Main Content Area
        JPanel contentPanel = new JPanel(new BorderLayout(0, 14));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(8, 36, 24, 36));

        // Top Banner: Title & Subtitle
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        titlePanel.setBackground(Color.WHITE);

        JPanel textHeaderPanel = new JPanel();
        textHeaderPanel.setLayout(new BoxLayout(textHeaderPanel, BoxLayout.Y_AXIS));
        textHeaderPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Reserve a Study Room");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(TEXT);

        JLabel subtitleLabel = new JLabel("Book a room for individual or group study sessions.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(105, 115, 123));

        textHeaderPanel.add(titleLabel);
        textHeaderPanel.add(Box.createVerticalStrut(2));
        textHeaderPanel.add(subtitleLabel);

        titlePanel.add(textHeaderPanel);

        // Split Panel: Form Card (Left) & Room Availability Card (Right)
        JPanel splitPanel = new JPanel(new GridBagLayout());
        splitPanel.setBackground(Color.WHITE);
        GridBagConstraints outerGbc = new GridBagConstraints();

        // Left Card: Labels on Left, Fields on Right
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(24, 24, 22, 24)));

        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(0, 0, 14, 16);
        fgbc.anchor = GridBagConstraints.WEST;
        fgbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Row 0: Full Name / Student Name
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Full Name / Student Name:"), fgbc);

        JTextField nameField = createBlankTextField();
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(nameField, fgbc);
        row++;

        // Row 1: Student ID / Contact Number
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Student ID / Contact Number:"), fgbc);

        JTextField idField = createBlankTextField();
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(idField, fgbc);
        row++;

        // Row 2: Room Selection
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        fgbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createRowLabel("Room Selection:"), fgbc);

        String[] rooms = {"Room 1", "Room 2", "Room 3"};
        JComboBox<String> roomCombo = createComboBox(rooms);
        roomCombo.setMaximumRowCount(4);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        fgbc.anchor = GridBagConstraints.WEST;
        formCard.add(roomCombo, fgbc);
        row++;

        // Row 3: Date (Day, Month, Year + visual date input box)
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Date:"), fgbc);

        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dateRow.setOpaque(false);

        String[] days = new String[31];
        for (int i = 1; i <= 31; i++) {
            days[i - 1] = String.valueOf(i);
        }
        JComboBox<String> dayCombo = createComboBox(days);
        dayCombo.setSelectedItem("14");
        dayCombo.setPreferredSize(new Dimension(64, 34));

        String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        };
        JComboBox<String> monthCombo = createComboBox(months);
        monthCombo.setSelectedItem("December");
        monthCombo.setPreferredSize(new Dimension(125, 34));

        String[] years = {"2026", "2027"};
        JComboBox<String> yearCombo = createComboBox(years);
        yearCombo.setSelectedItem("2026");
        yearCombo.setPreferredSize(new Dimension(82, 34));

        dateRow.add(dayCombo);
        dateRow.add(monthCombo);
        dateRow.add(yearCombo);

        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(dateRow, fgbc);
        row++;

        // Row 4: Time Slot
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        fgbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createRowLabel("Time Slot:"), fgbc);

        String[] timeSlots = {
            "08:00 AM - 10:00 AM",
            "10:00 AM - 12:00 PM",
            "01:00 PM - 03:00 PM",
            "03:00 PM - 05:00 PM"
        };
        JComboBox<String> timeCombo = createComboBox(timeSlots);
        timeCombo.setMaximumRowCount(4);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        fgbc.anchor = GridBagConstraints.WEST;
        formCard.add(timeCombo, fgbc);
        row++;

        // Row 5: Number of Attendees
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        formCard.add(createRowLabel("Number of Attendees:"), fgbc);

        JPanel attendeesRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        attendeesRow.setOpaque(false);

        String[] attendeeDropdownItems = {"1", "2", "3", "4", "5", "6+"};
        JComboBox<String> attendeeDropdown = createComboBox(attendeeDropdownItems);
        attendeeDropdown.setPreferredSize(new Dimension(56, 32));
        attendeesRow.add(attendeeDropdown);

        String[] quickCounts = {"2", "3", "4", "5", "6+"};
        for (String count : quickCounts) {
            JButton countBox = new JButton(count);
            countBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            countBox.setForeground(TEXT);
            countBox.setBackground(Color.WHITE);
            countBox.setPreferredSize(new Dimension(count.equals("6+") ? 42 : 34, 32));
            countBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
            countBox.setFocusPainted(false);
            countBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            countBox.addActionListener(e -> attendeeDropdown.setSelectedItem(count));
            attendeesRow.add(countBox);
        }

        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        formCard.add(attendeesRow, fgbc);
        row++;

        // Row 6: Purpose of Study / Equipment Needed
        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.weightx = 0.0;
        fgbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createRowLabel("Purpose of Study / Equipment Needed:"), fgbc);

        JTextArea purposeArea = new JTextArea(3, 20);
        purposeArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        purposeArea.setForeground(TEXT);
        purposeArea.setLineWrap(true);
        purposeArea.setWrapStyleWord(true);
        purposeArea.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane purposeScroll = new JScrollPane(purposeArea);
        purposeScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
        purposeScroll.setPreferredSize(new Dimension(260, 74));

        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        fgbc.fill = GridBagConstraints.BOTH;
        formCard.add(purposeScroll, fgbc);
        row++;

        // Row 7: Action Buttons (Cancel & Reserve Room)
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cancelButton.setForeground(TEXT);
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 18, 8, 18)));
        cancelButton.setFocusPainted(false);
        cancelButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancelButton.addActionListener(e -> dispose());

        JButton reserveButton = new JButton("Reserve Room");
        reserveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        reserveButton.setForeground(Color.WHITE);
        reserveButton.setBackground(BLUE);
        reserveButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 1, true),
                new EmptyBorder(8, 20, 8, 20)));
        reserveButton.setFocusPainted(false);
        reserveButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        reserveButton.addActionListener(e -> {
            String studentName = nameField.getText().trim();
            String studentId = idField.getText().trim();

            if (studentName.isEmpty() || studentId.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your Full Name / Student Name and Student ID / Contact Number.",
                        "Incomplete Details",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Room reservation request ready (no array/queue connected yet).\n\n"
                            + "Student: " + studentName + "\n"
                            + "ID / Contact: " + studentId + "\n"
                            + "Room: " + roomCombo.getSelectedItem() + "\n"
                            + "Date: " + dayCombo.getSelectedItem() + " " + monthCombo.getSelectedItem() + " " + yearCombo.getSelectedItem() + "\n"
                            + "Time Slot: " + timeCombo.getSelectedItem() + "\n"
                            + "Attendees: " + attendeeDropdown.getSelectedItem() + "\n"
                            + "Purpose / Equipment: " + purposeArea.getText().trim(),
                    "Reservation Form Preview",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        buttonRow.add(cancelButton);
        buttonRow.add(reserveButton);

        fgbc.gridx = 0;
        fgbc.gridy = row;
        fgbc.gridwidth = 2;
        fgbc.insets = new Insets(6, 0, 0, 0);
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        formCard.add(buttonRow, fgbc);

        // Right Card: Room Availability & Rules
        JPanel infoCard = new JPanel();
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setBackground(LIGHT_BLUE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(208, 228, 240), 1, true),
                new EmptyBorder(22, 22, 22, 22)));
        infoCard.setPreferredSize(new Dimension(280, 290));
        infoCard.setMaximumSize(new Dimension(310, 340));

        JLabel infoTitle = new JLabel("Room Availability & Rules");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        infoTitle.setForeground(TEXT);
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel ruleHeader = new JLabel("Room Reservation Guidelines");
        ruleHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ruleHeader.setForeground(TEXT);
        ruleHeader.setBorder(new EmptyBorder(12, 0, 6, 0));
        ruleHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        String rulesText = "• Max 2 hours per session\n"
                + "• Minimum 2 students for group rooms\n"
                + "• Maintain library quiet zone decorum\n"
                + "• Walk-ins held for 15 minutes max";
        JTextArea rulesArea = new JTextArea(rulesText);
        rulesArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rulesArea.setForeground(TEXT);
        rulesArea.setOpaque(false);
        rulesArea.setEditable(false);
        rulesArea.setFocusable(false);
        rulesArea.setLineWrap(true);
        rulesArea.setWrapStyleWord(true);
        rulesArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator divider = new JSeparator(SwingConstants.HORIZONTAL);
        divider.setForeground(new Color(205, 224, 236));
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel availabilityLabel = new JLabel("▦  Available Rooms Today: 3/3");
        availabilityLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        availabilityLabel.setForeground(TEXT);
        availabilityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        availabilityLabel.setBorder(new EmptyBorder(12, 0, 0, 0));

        infoCard.add(infoTitle);
        infoCard.add(ruleHeader);
        infoCard.add(rulesArea);
        infoCard.add(Box.createVerticalStrut(14));
        infoCard.add(divider);
        infoCard.add(availabilityLabel);

        // Assemble Split Panel
        outerGbc.gridx = 0;
        outerGbc.gridy = 0;
        outerGbc.weightx = 0.72;
        outerGbc.weighty = 1.0;
        outerGbc.fill = GridBagConstraints.BOTH;
        outerGbc.anchor = GridBagConstraints.NORTHWEST;
        outerGbc.insets = new Insets(0, 0, 0, 18);
        splitPanel.add(formCard, outerGbc);

        outerGbc.gridx = 1;
        outerGbc.weightx = 0.28;
        outerGbc.fill = GridBagConstraints.HORIZONTAL;
        outerGbc.insets = new Insets(0, 0, 0, 0);
        splitPanel.add(infoCard, outerGbc);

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

    private void backButtonActionPerformed(java.awt.event.ActionEvent evt) {
        dashboard.MainDashboardFrame dashboard = new dashboard.MainDashboardFrame();
        dashboard.setVisible(true);

        this.dispose();
    }
    
    private JLabel createRowLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT);
        return label;
    }

    private JTextField createBlankTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        return field;
    }

    private <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setForeground(TEXT);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1, true));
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoomSchedulingFrame().setVisible(true));
    }
}