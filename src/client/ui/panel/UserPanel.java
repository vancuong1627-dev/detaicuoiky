package client.ui.panel;

import client.network.NetworkClient;
import common.model.User;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class UserPanel extends JPanel {

    private final NetworkClient client;
    private JTextField txtUsername, txtFullName, txtPhone, txtPassword;
    private JComboBox<String> cmbRole;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private List<User> users;

    public UserPanel(NetworkClient client) {
        this.client = client;
        initUI();
        loadUsers();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(createTitleLabel("QUAN LY NHAN VIEN"), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setBackground(BG_DARK);
        split.setDividerLocation(320);
        split.setBorder(null);

        // Form
        JPanel formCard = createCardPanel("Thong tin nhan vien");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(BG_CARD);

        txtUsername = createTextField("Username");
        txtPassword = createTextField("Mat khau");
        txtFullName = createTextField("Ho ten");
        txtPhone = createTextField("SDT");
        cmbRole = createComboBox(new String[]{"STAFF", "ADMIN"});

        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Username:", txtUsername));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Mat khau:", txtPassword));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Ho ten:", txtFullName));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("SDT:", txtPhone));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Quyen:", cmbRole));
        form.add(Box.createVerticalStrut(16));

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 6, 0));
        btnPanel.setBackground(BG_CARD);
        JButton btnAdd = createButton("Them NV", ACCENT_GREEN);
        btnAdd.addActionListener(e -> addUser());
        JButton btnUpdate = createButton("Cap nhat", ACCENT_BLUE);
        btnUpdate.addActionListener(e -> updateUser());
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        form.add(btnPanel);
        formCard.add(form, BorderLayout.CENTER);
        split.setLeftComponent(formCard);

        // Table
        JPanel tableCard = createCardPanel("Danh sach nhan vien");
        String[] cols = {"ID", "Username", "Ho ten", "Quyen", "SDT", "Trang thai"};
        tableModel = new DefaultTableModel(cols, 0);
        userTable = createTable(tableModel);
        userTable.getColumnModel().getColumn(0).setMaxWidth(50);
        userTable.getSelectionModel().addListSelectionListener(e -> fillForm());

        JPanel tableContent = new JPanel(new BorderLayout(0, 8));
        tableContent.setBackground(BG_CARD);
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setBackground(BG_CARD);
        JButton btnRefresh = createButton("Lam moi", ACCENT_BLUE);
        btnRefresh.setPreferredSize(new Dimension(100, 30));
        btnRefresh.addActionListener(e -> loadUsers());
        topBar.add(btnRefresh);
        tableContent.add(topBar, BorderLayout.NORTH);
        tableContent.add(wrapInScrollPane(userTable), BorderLayout.CENTER);
        tableCard.add(tableContent, BorderLayout.CENTER);
        split.setRightComponent(tableCard);

        add(split, BorderLayout.CENTER);
    }

    private void loadUsers() {
        SwingWorker<List<User>, Void> w = new SwingWorker<>() {
            protected List<User> doInBackground() {
                Response resp = client.sendRequest(new Request(ActionType.GET_USERS));
                return resp.isSuccess() ? (List<User>) resp.getData() : null;
            }
            protected void done() {
                try {
                    users = get();
                    tableModel.setRowCount(0);
                    if (users != null) {
                        for (User u : users) {
                            tableModel.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(),
                                    u.getRole(), u.getPhone(), u.isActive() ? "Active" : "Inactive"});
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void fillForm() {
        int row = userTable.getSelectedRow();
        if (row >= 0 && users != null && row < users.size()) {
            User u = users.get(row);
            txtUsername.setText(u.getUsername());
            txtFullName.setText(u.getFullName());
            txtPhone.setText(u.getPhone());
            cmbRole.setSelectedItem(u.getRole());
        }
    }

    private void addUser() {
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() {
                Request req = new Request(ActionType.ADD_USER);
                req.put("username", txtUsername.getText().trim());
                req.put("password", txtPassword.getText().trim());
                req.put("fullName", txtFullName.getText().trim());
                req.put("role", cmbRole.getSelectedItem());
                req.put("phone", txtPhone.getText().trim());
                return client.sendRequest(req);
            }
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(UserPanel.this, resp.getMessage());
                    if (resp.isSuccess()) loadUsers();
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void updateUser() {
        int row = userTable.getSelectedRow();
        if (row < 0 || users == null) { JOptionPane.showMessageDialog(this, "Chon nhan vien!"); return; }
        User u = users.get(row);
        u.setFullName(txtFullName.getText().trim());
        u.setPhone(txtPhone.getText().trim());
        u.setRole((String) cmbRole.getSelectedItem());
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() {
                Request req = new Request(ActionType.UPDATE_USER);
                req.put("user", u);
                return client.sendRequest(req);
            }
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(UserPanel.this, resp.getMessage());
                    loadUsers();
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }
}
