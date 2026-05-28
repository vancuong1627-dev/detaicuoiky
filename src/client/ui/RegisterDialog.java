package client.ui;

import client.network.NetworkClient;
import common.protocol.ActionType;
import common.protocol.Request;
import common.protocol.Response;

import javax.swing.*;
import java.awt.*;

import static client.ui.component.StyledComponents.*;

public class RegisterDialog extends JDialog {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtFullName;
    private JTextField txtPhone;
    private JButton btnRegister;
    private JButton btnCancel;
    private NetworkClient networkClient;
    private String host;
    private int port;

    public RegisterDialog(JFrame parent, NetworkClient networkClient, String host, int port) {
        super(parent, "Đăng Ký Tài Khoản", true);
        this.networkClient = networkClient;
        this.host = host;
        this.port = port;
        initUI();
    }

    private void initUI() {
        setSize(400, 450);
        setLocationRelativeTo(getParent());
        setResizable(false);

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
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title
        JLabel lblTitle = new JLabel("ĐĂNG KÝ TÀI KHOẢN");
        lblTitle.setForeground(ACCENT_BLUE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.add(Box.createVerticalStrut(20));

        txtUsername = createTextField("Nhập tên đăng nhập");
        formPanel.add(createFieldPanel("Tên đăng nhập (*):", txtUsername));

        txtPassword = createPasswordField();
        formPanel.add(createFieldPanel("Mật khẩu (*):", txtPassword));

        txtFullName = createTextField("Nhập họ và tên");
        formPanel.add(createFieldPanel("Họ và tên (*):", txtFullName));

        txtPhone = createTextField("Nhập số điện thoại");
        formPanel.add(createFieldPanel("Số điện thoại:", txtPhone));

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnPanel.setOpaque(false);

        btnRegister = createButton("XÁC NHẬN", ACCENT_GREEN);
        btnRegister.addActionListener(e -> performRegister());

        btnCancel = createButton("HỦY", ACCENT_RED);
        btnCancel.addActionListener(e -> dispose());

        btnPanel.add(btnRegister);
        btnPanel.add(btnCancel);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createFieldPanel(String labelText, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        panel.add(createLabel(labelText), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(panel, BorderLayout.CENTER);
        wrapper.add(Box.createVerticalStrut(10), BorderLayout.SOUTH);
        return wrapper;
    }

    private void performRegister() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String phone = txtPhone.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường bắt buộc (*)", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnRegister.setEnabled(false);

        SwingWorker<Response, Void> worker = new SwingWorker<>() {
            @Override
            protected Response doInBackground() {
                if (!networkClient.connect(host, port)) {
                    return Response.error("Không kết nối được server!");
                }
                Request req = new Request(ActionType.REGISTER);
                req.put("username", username);
                req.put("password", password);
                req.put("fullName", fullName);
                req.put("phone", phone);
                Response resp = networkClient.sendRequest(req);
                networkClient.disconnect();
                return resp;
            }

            @Override
            protected void done() {
                btnRegister.setEnabled(true);
                try {
                    Response resp = get();
                    if (resp != null && resp.isSuccess()) {
                        JOptionPane.showMessageDialog(RegisterDialog.this, resp.getMessage(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    } else {
                        String msg = resp != null ? resp.getMessage() : "Lỗi kết nối máy chủ!";
                        JOptionPane.showMessageDialog(RegisterDialog.this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(RegisterDialog.this, "Lỗi: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
