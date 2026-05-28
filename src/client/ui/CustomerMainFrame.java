package client.ui;

import client.network.NetworkClient;
import client.ui.panel.*;
import common.model.User;
import client.ui.component.StyledComponents;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static client.ui.component.StyledComponents.*;

public class CustomerMainFrame extends JFrame {

    private final NetworkClient client;
    private final User currentUser;
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;

    public CustomerMainFrame(NetworkClient client, User currentUser) {
        this.client = client;
        this.currentUser = currentUser;
        initUI();
    }

    private void initUI() {
        setTitle("Dat San The Thao - " + currentUser.getFullName() + " [KHACH HANG]");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel lblTitle = new JLabel("\u26BD DAT SAN THE THAO ONLINE \uD83C\uDFF8");
        lblTitle.setForeground(ACCENT_BLUE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(lblTitle, BorderLayout.WEST);

        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        userInfo.setBackground(BG_PANEL);
        JLabel lblUser = createLabel("Xin chao, " + currentUser.getFullName());
        lblUser.setForeground(ACCENT_GREEN);
        JButton btnLogout = createButton("Dang xuat", ACCENT_RED);
        btnLogout.setPreferredSize(new Dimension(110, 30));
        btnLogout.addActionListener(e -> logout());
        userInfo.add(lblUser);
        userInfo.add(btnLogout);
        header.add(userInfo, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BG_DARK);
        tabbedPane.setForeground(Color.BLACK);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Customer tabs
        dashboardPanel = new DashboardPanel(client);
        tabbedPane.addTab("  Tong quan san  ", dashboardPanel);
        tabbedPane.addTab("  Dat san  ", new CustomerBookingPanel(client, currentUser));
        tabbedPane.addTab("  Don dat cua toi  ", new MyBookingsPanel(client, currentUser));

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(BG_PANEL);
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 15, 4, 15));
        JLabel lblStatus = createLabel("Ket noi: Server | Khach hang: " + currentUser.getFullName() +
                " | SĐT: " + (currentUser.getPhone() != null ? currentUser.getPhone() : "Chua cap nhat"));
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatus.setForeground(TEXT_SECONDARY);
        statusBar.add(lblStatus, BorderLayout.WEST);

        mainPanel.add(statusBar, BorderLayout.SOUTH);
        setContentPane(mainPanel);

        // Window close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                logout();
            }
        });
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Ban muon dang xuat?",
                "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dashboardPanel.stopRefresh();
            client.disconnect();
            dispose();
            SwingUtilities.invokeLater(() -> {
                LoginFrame login = new LoginFrame();
                login.setVisible(true);
            });
        }
    }
}
