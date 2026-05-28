package client.ui;

import client.network.NetworkClient;
import common.model.User;
import common.protocol.*;
import client.ui.component.StyledComponents;

import javax.swing.*;
import java.awt.*;

import static client.ui.component.StyledComponents.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtHost;
    private JTextField txtPort;
    private JButton btnLogin;
    private JLabel lblStatus;
    private NetworkClient networkClient;

    public LoginFrame() {
        this.networkClient = new NetworkClient();
        initUI();
    }

    private void initUI() {
        setTitle("Đăng Nhập - Hệ Thống Quản Lý Sân Thể Thao");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient-like dark background
        JPanel mainPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 15, 35),
                        0, getHeight(), new Color(30, 25, 55));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel lblIcon = new JLabel("\u26BD \uD83C\uDFF8", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitle = new JLabel("QUẢN LÝ SÂN THỂ THAO");
        lblTitle.setForeground(ACCENT_BLUE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Đăng nhập để tiếp tục");
        lblSub.setForeground(TEXT_SECONDARY);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(lblIcon);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(lblTitle);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(lblSub);
        titlePanel.add(Box.createVerticalStrut(20));

        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // Server info
        JPanel serverRow = new JPanel(new GridLayout(1, 2, 8, 0));
        serverRow.setOpaque(false);
        serverRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel hostPanel = new JPanel(new BorderLayout(0, 4));
        hostPanel.setOpaque(false);
        hostPanel.add(createLabel("Server Host:"), BorderLayout.NORTH);
        txtHost = createTextField("localhost");
        txtHost.setText("localhost");
        hostPanel.add(txtHost, BorderLayout.CENTER);

        JPanel portPanel = new JPanel(new BorderLayout(0, 4));
        portPanel.setOpaque(false);
        portPanel.add(createLabel("Port:"), BorderLayout.NORTH);
        txtPort = createTextField("9999");
        txtPort.setText("9999");
        portPanel.add(txtPort, BorderLayout.CENTER);

        serverRow.add(hostPanel);
        serverRow.add(portPanel);

        formPanel.add(serverRow);
        formPanel.add(Box.createVerticalStrut(16));

        // Username
        JPanel userPanel = new JPanel(new BorderLayout(0, 4));
        userPanel.setOpaque(false);
        userPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        userPanel.add(createLabel("Tên đăng nhập:"), BorderLayout.NORTH);
        txtUsername = createTextField("Nhập tên đăng nhập");
        userPanel.add(txtUsername, BorderLayout.CENTER);
        formPanel.add(userPanel);
        formPanel.add(Box.createVerticalStrut(12));

        // Password
        JPanel passPanel = new JPanel(new BorderLayout(0, 4));
        passPanel.setOpaque(false);
        passPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        passPanel.add(createLabel("Mật khẩu:"), BorderLayout.NORTH);
        txtPassword = createPasswordField();
        passPanel.add(txtPassword, BorderLayout.CENTER);
        formPanel.add(passPanel);
        formPanel.add(Box.createVerticalStrut(20));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        
        btnLogin = createButton("ĐĂNG NHẬP", ACCENT_BLUE);
        btnLogin.addActionListener(e -> performLogin());
        
        JButton btnRegister = createButton("ĐĂNG KÝ", ACCENT_GREEN);
        btnRegister.addActionListener(e -> {
            String host = txtHost.getText().trim();
            String portStr = txtPort.getText().trim();
            int port;
            try {
                port = Integer.parseInt(portStr);
            } catch (NumberFormatException ex) {
                lblStatus.setText("Port không hợp lệ!");
                return;
            }
            RegisterDialog dialog = new RegisterDialog(this, networkClient, host, port);
            dialog.setVisible(true);
        });

        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);

        formPanel.add(btnPanel);
        formPanel.add(Box.createVerticalStrut(12));

        // Status
        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setForeground(ACCENT_RED);
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(lblStatus);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // Enter key triggers login
        getRootPane().setDefaultButton(btnLogin);
    }

    private void performLogin() {
        String host = txtHost.getText().trim();
        String portStr = txtPort.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            lblStatus.setText("Port không hợp lệ!");
            return;
        }

        btnLogin.setEnabled(false);
        lblStatus.setForeground(TEXT_SECONDARY);
        lblStatus.setText("Đang kết nối...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            String errorMsg = "";

            @Override
            protected User doInBackground() {
                if (!networkClient.connect(host, port)) {
                    errorMsg = "Không kết nối được server!";
                    return null;
                }

                Request req = new Request(ActionType.LOGIN);
                req.put("username", username);
                req.put("password", password);
                Response resp = networkClient.sendRequest(req);

                if (resp.isSuccess()) {
                    return (User) resp.getData();
                } else {
                    errorMsg = resp.getMessage();
                    return null;
                }
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    User user = get();
                    if (user != null) {
                        lblStatus.setForeground(ACCENT_GREEN);
                        lblStatus.setText("Đăng nhập thành công!");
                        // Open appropriate frame based on role
                        SwingUtilities.invokeLater(() -> {
                            if (user.isCustomer()) {
                                CustomerMainFrame customerFrame = new CustomerMainFrame(networkClient, user);
                                customerFrame.setVisible(true);
                            } else {
                                MainFrame mainFrame = new MainFrame(networkClient, user);
                                mainFrame.setVisible(true);
                            }
                            LoginFrame.this.dispose();
                        });
                    } else {
                        lblStatus.setForeground(ACCENT_RED);
                        lblStatus.setText(errorMsg);
                        networkClient.disconnect();
                    }
                } catch (Exception e) {
                    lblStatus.setForeground(ACCENT_RED);
                    lblStatus.setText("Lỗi: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
}
