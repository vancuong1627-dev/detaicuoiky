package client.ui.component;

import common.model.Court;

import javax.swing.*;
import java.awt.*;

import static client.ui.component.StyledComponents.*;

public class CourtCard extends JPanel {

    private final Court court;
    private JLabel nameLabel;
    private JLabel typeLabel;
    private JLabel statusLabel;
    private JLabel priceLabel;

    public CourtCard(Court court) {
        this.court = court;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 5));
        setPreferredSize(new Dimension(180, 120));
        setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        updateColors();

        // Top: court name
        nameLabel = new JLabel(court.getCourtName(), SwingConstants.CENTER);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        add(nameLabel, BorderLayout.NORTH);

        // Center: type + status
        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        centerPanel.setOpaque(false);

        typeLabel = new JLabel(court.isBadminton() ? "Cau Long" : "Bong Da", SwingConstants.CENTER);
        typeLabel.setForeground(new Color(255, 255, 255, 200));
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        centerPanel.add(typeLabel);

        statusLabel = new JLabel(getStatusText(), SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        centerPanel.add(statusLabel);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom: price
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");
        priceLabel = new JLabel(df.format(court.getPricePerHour()) + " VND/h", SwingConstants.CENTER);
        priceLabel.setForeground(new Color(255, 255, 255, 180));
        priceLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        add(priceLabel, BorderLayout.SOUTH);
    }

    public void updateCourt(Court updated) {
        court.setStatus(updated.getStatus());
        statusLabel.setText(getStatusText());
        updateColors();
        repaint();
    }

    private void updateColors() {
        Color bg;
        switch (court.getStatus()) {
            case "BOOKED": bg = STATUS_BOOKED; break;
            case "PLAYING": bg = STATUS_PLAYING; break;
            default: bg = STATUS_AVAILABLE; break;
        }
        setBackground(bg);
    }

    private String getStatusText() {
        switch (court.getStatus()) {
            case "AVAILABLE": return "TRONG";
            case "BOOKED": return "DA DAT";
            case "PLAYING": return "DANG CHOI";
            default: return court.getStatus();
        }
    }

    public Court getCourt() { return court; }
}
