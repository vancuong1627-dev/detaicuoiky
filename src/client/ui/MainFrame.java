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

public class MainFrame extends JFrame {

    private final NetworkClient client;
    private final User currentUser;
    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;

    public MainFrame(NetworkClient client, User currentUser) {
        this.client = client;
        this.currentUser = currentUser;
        initUI();
    }

    private void initUI() {
        setTitle("He Thong Quan Ly San The Thao - " + currentUser.getFullName() +
                " [" + currentUser.getRole() + "]");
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

        JLabel lblTitle = new JLabel("\u26BD HE THONG QUAN LY SAN THE THAO \uD83C\uDFF8");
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
        tabbedPane.setForeground(Color.BLACK); // Sử dụng màu đen để dễ nhìn trên nền tab sáng của Windows
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Tabs accessible by all roles
        dashboardPanel = new DashboardPanel(client);
        tabbedPane.addTab("  Tong quan  ", dashboardPanel);
        tabbedPane.addTab("  Dat san  ", new BookingPanel(client, currentUser));
        tabbedPane.addTab("  Hoi vien  ", new MemberPanel(client));
        tabbedPane.addTab("  Thanh toan  ", new InvoicePanel(client, currentUser));

        // Admin-only tabs
        if (currentUser.isAdmin()) {
            tabbedPane.addTab("  Doanh thu  ", new RevenuePanel(client));
            tabbedPane.addTab("  Ca lam viec  ", new ShiftPanel(client));
            tabbedPane.addTab("  Nhan vien  ", new UserPanel(client));
        }

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(BG_PANEL);
        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 15, 4, 15));
        JLabel lblStatus = createLabel("Ket noi: Server | Role: " + currentUser.getRole() +
                " | User: " + currentUser.getUsername());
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
