package client.ui.component;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class StyledComponents {

    // Color palette - Dark theme
    public static final Color BG_DARK = new Color(18, 18, 30);
    public static final Color BG_PANEL = new Color(28, 28, 45);
    public static final Color BG_CARD = new Color(38, 38, 60);
    public static final Color BG_INPUT = new Color(48, 48, 75);
    public static final Color TEXT_PRIMARY = new Color(230, 230, 250);
    public static final Color TEXT_SECONDARY = new Color(160, 160, 200);
    public static final Color ACCENT_BLUE = new Color(80, 120, 255);
    public static final Color ACCENT_GREEN = new Color(50, 205, 100);
    public static final Color ACCENT_RED = new Color(255, 80, 80);
    public static final Color ACCENT_YELLOW = new Color(255, 200, 50);
    public static final Color ACCENT_PURPLE = new Color(160, 100, 255);
    public static final Color BORDER_COLOR = new Color(60, 60, 100);

    // Court status colors
    public static final Color STATUS_AVAILABLE = new Color(30, 120, 60);
    public static final Color STATUS_BOOKED = new Color(180, 140, 20);
    public static final Color STATUS_PLAYING = new Color(180, 50, 50);

    public static void applyGlobalTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", BG_DARK);
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
    }

    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 36));
        btn.setOpaque(true);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color original = bgColor;
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(original.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(original);
            }
        });

        return btn;
    }

    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        field.setToolTipText(placeholder);
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return field;
    }

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_PRIMARY);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        return label;
    }

    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setBackground(BG_INPUT);
        combo.setForeground(Color.BLACK); // Đổi thành màu đen để phòng trường hợp Windows vẽ nền trắng
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        return combo;
    }

    public static JPanel createPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_PANEL);
        return panel;
    }

    public static JPanel createCardPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(BG_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        if (title != null && !title.isEmpty()) {
            JLabel titleLabel = new JLabel(title);
            titleLabel.setForeground(ACCENT_BLUE);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
            panel.add(titleLabel, BorderLayout.NORTH);
        }
        return panel;
    }

    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(ACCENT_BLUE.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BORDER_COLOR);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(BG_PANEL);
        headerRenderer.setForeground(TEXT_PRIMARY);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerRenderer.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER_COLOR));
        table.getTableHeader().setDefaultRenderer(headerRenderer);
        table.getTableHeader().setBackground(BG_PANEL);

        table.setDefaultEditor(Object.class, null);
        return table;
    }

    public static JScrollPane wrapInScrollPane(Component comp) {
        JScrollPane scroll = new JScrollPane(comp);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        return scroll;
    }

    public static JPanel createFormRow(String labelText, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(BG_CARD);
        JLabel label = createLabel(labelText);
        label.setPreferredSize(new Dimension(120, 30));
        row.add(label, BorderLayout.WEST);
        row.add(input, BorderLayout.CENTER);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return row;
    }
}
