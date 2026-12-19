package dashboard;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Small reusable information screen for menu destinations without a dedicated workflow. */
public final class InformationFrame extends JFrame {
    private final String informationTitle;
    public InformationFrame(String title) {
        informationTitle = title; setTitle("UbianHub - " + title);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(AppNavigator.WINDOW_WIDTH, AppNavigator.WINDOW_HEIGHT); setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(0, 20)); root.setBackground(Color.WHITE); root.setBorder(new EmptyBorder(35, 45, 35, 45));
        JButton back = new JButton("← Back to Home"); back.addActionListener(e -> AppNavigator.home(this));
        JLabel heading = new JLabel(title); heading.setFont(new Font("Segoe UI", Font.BOLD, 28)); heading.setForeground(new Color(0,78,116));
        JLabel note = new JLabel(title.equals("What's New") ? "Library announcements and updates will be posted here." : "For assistance, please contact the library support team.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false); top.add(back, BorderLayout.WEST); top.add(heading, BorderLayout.CENTER);
        root.add(top, BorderLayout.NORTH); root.add(note, BorderLayout.CENTER); setContentPane(root);
    }
    public String getInformationTitle() { return informationTitle; }
}
