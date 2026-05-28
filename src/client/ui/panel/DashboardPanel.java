package client.ui.panel;

import client.network.NetworkClient;
import client.ui.component.CourtCard;
import common.model.Court;
import common.protocol.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class DashboardPanel extends JPanel {

    private final NetworkClient client;
    private JPanel courtGrid;
    private List<CourtCard> courtCards = new ArrayList<>();
    private JLabel lblInfo;
    private Timer refreshTimer;

    public DashboardPanel(NetworkClient client) {
        this.client = client;
        initUI();
        loadCourts();
        startAutoRefresh();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_DARK);

        JLabel title = createTitleLabel("TONG QUAN SAN THE THAO");
        header.add(title, BorderLayout.WEST);

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        legend.setBackground(BG_DARK);
        legend.add(createLegendItem("Trong", STATUS_AVAILABLE));
        legend.add(createLegendItem("Da dat", STATUS_BOOKED));
        legend.add(createLegendItem("Dang choi", STATUS_PLAYING));
        header.add(legend, BorderLayout.EAST);

        lblInfo = createLabel("Dang tai du lieu...");
        lblInfo.setForeground(TEXT_SECONDARY);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_DARK);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(lblInfo, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Court grid
        courtGrid = new JPanel(new GridLayout(0, 4, 12, 12));
        courtGrid.setBackground(BG_DARK);

        JScrollPane scroll = new JScrollPane(courtGrid);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        // Refresh button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(BG_DARK);
        JButton btnRefresh = createButton("Lam moi", ACCENT_BLUE);
        btnRefresh.addActionListener(e -> loadCourts());
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createLegendItem(String text, Color color) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panel.setBackground(BG_DARK);

        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(14, 14));
        panel.add(dot);

        JLabel label = createLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(label);

        return panel;
    }

    public void loadCourts() {
        SwingWorker<List<Court>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Court> doInBackground() {
                Request req = new Request(ActionType.GET_COURTS);
                Response resp = client.sendRequest(req);
                if (resp.isSuccess()) {
                    return (List<Court>) resp.getData();
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    List<Court> courts = get();
                    if (courts != null) {
                        updateCourtGrid(courts);
                        long available = courts.stream().filter(c -> "AVAILABLE".equals(c.getStatus())).count();
                        long booked = courts.stream().filter(c -> "BOOKED".equals(c.getStatus())).count();
                        long playing = courts.stream().filter(c -> "PLAYING".equals(c.getStatus())).count();
                        lblInfo.setText(String.format("Tong: %d san | Trong: %d | Da dat: %d | Dang choi: %d",
                                courts.size(), available, booked, playing));
                    }
                } catch (Exception e) {
                    lblInfo.setText("Loi tai du lieu: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    private void updateCourtGrid(List<Court> courts) {
        if (courtCards.isEmpty()) {
            courtGrid.removeAll();
            courtCards.clear();
            for (Court court : courts) {
                CourtCard card = new CourtCard(court);
                courtCards.add(card);
                courtGrid.add(card);
            }
        } else {
            for (int i = 0; i < courts.size() && i < courtCards.size(); i++) {
                courtCards.get(i).updateCourt(courts.get(i));
            }
        }
        courtGrid.revalidate();
        courtGrid.repaint();
    }

    private void startAutoRefresh() {
        refreshTimer = new Timer(3000, e -> loadCourts());
        refreshTimer.start();
    }

    public void stopRefresh() {
        if (refreshTimer != null) refreshTimer.stop();
    }
}
