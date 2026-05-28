package client.ui.panel;

import client.network.NetworkClient;
import common.model.Shift;
import common.model.User;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class ShiftPanel extends JPanel {

    private final NetworkClient client;
    private JComboBox<String> cmbUser, cmbShiftType;
    private JTextField txtDate, txtFilterDate;
    private JTable shiftTable;
    private DefaultTableModel tableModel;
    private List<User> users;

    public ShiftPanel(NetworkClient client) {
        this.client = client;
        initUI();
        loadUsers();
        loadShifts();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(createTitleLabel("QUAN LY CA LAM VIEC (XML)"), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setBackground(BG_DARK);
        split.setDividerLocation(320);
        split.setBorder(null);

        // Form
        JPanel formCard = createCardPanel("Phan ca lam viec");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(BG_CARD);

        cmbUser = createComboBox(new String[]{"Dang tai..."});
        txtDate = createTextField("yyyy-MM-dd");
        txtDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        cmbShiftType = createComboBox(new String[]{"MORNING", "AFTERNOON", "EVENING"});

        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Nhan vien:", cmbUser));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Ngay:", txtDate));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Ca:", cmbShiftType));
        form.add(Box.createVerticalStrut(16));

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 6, 0));
        btnPanel.setBackground(BG_CARD);
        JButton btnAdd = createButton("Them ca", ACCENT_GREEN);
        btnAdd.addActionListener(e -> addShift());
        JButton btnDelete = createButton("Xoa ca", ACCENT_RED);
        btnDelete.addActionListener(e -> deleteShift());
        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        form.add(btnPanel);
        formCard.add(form, BorderLayout.CENTER);
        split.setLeftComponent(formCard);

        // Table
        JPanel tableCard = createCardPanel("Lich ca lam viec");
        JPanel tableContent = new JPanel(new BorderLayout(0, 8));
        tableContent.setBackground(BG_CARD);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.setBackground(BG_CARD);
        filterPanel.add(createLabel("Loc ngay:"));
        txtFilterDate = createTextField("yyyy-MM-dd");
        txtFilterDate.setPreferredSize(new Dimension(130, 30));
        filterPanel.add(txtFilterDate);
        JButton btnFilter = createButton("Loc", ACCENT_BLUE);
        btnFilter.setPreferredSize(new Dimension(70, 30));
        btnFilter.addActionListener(e -> loadShifts());
        filterPanel.add(btnFilter);
        JButton btnAll = createButton("Tat ca", ACCENT_PURPLE);
        btnAll.setPreferredSize(new Dimension(70, 30));
        btnAll.addActionListener(e -> { txtFilterDate.setText(""); loadShifts(); });
        filterPanel.add(btnAll);
        tableContent.add(filterPanel, BorderLayout.NORTH);

        String[] cols = {"Nhan vien", "Ngay", "Ca", "Bat dau", "Ket thuc"};
        tableModel = new DefaultTableModel(cols, 0);
        shiftTable = createTable(tableModel);
        tableContent.add(wrapInScrollPane(shiftTable), BorderLayout.CENTER);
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
                    if (users != null) {
                        cmbUser.removeAllItems();
                        for (User u : users) cmbUser.addItem(u.getUserId() + " - " + u.getFullName());
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void loadShifts() {
        SwingWorker<List<Shift>, Void> w = new SwingWorker<>() {
            protected List<Shift> doInBackground() {
                Request req = new Request(ActionType.GET_SHIFTS);
                String d = txtFilterDate.getText().trim();
                if (!d.isEmpty()) req.put("date", d);
                Response resp = client.sendRequest(req);
                return resp.isSuccess() ? (List<Shift>) resp.getData() : null;
            }
            protected void done() {
                try {
                    List<Shift> shifts = get();
                    tableModel.setRowCount(0);
                    if (shifts != null) {
                        for (Shift s : shifts) {
                            tableModel.addRow(new Object[]{s.getUserName(), s.getDate(), s.getShiftLabel(), s.getStartTime(), s.getEndTime()});
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void addShift() {
        if (users == null || cmbUser.getSelectedIndex() < 0) return;
        User u = users.get(cmbUser.getSelectedIndex());
        String st = (String) cmbShiftType.getSelectedItem();
        String s, e2;
        switch (st) { case "MORNING": s="06:00"; e2="14:00"; break; case "AFTERNOON": s="14:00"; e2="22:00"; break; default: s="22:00"; e2="06:00"; }
        Shift shift = new Shift(u.getUserId(), u.getFullName(), txtDate.getText().trim(), st, s, e2);
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() { Request req = new Request(ActionType.ADD_SHIFT); req.put("shift", shift); return client.sendRequest(req); }
            protected void done() { try { JOptionPane.showMessageDialog(ShiftPanel.this, get().getMessage()); loadShifts(); } catch (Exception ignored) {} }
        };
        w.execute();
    }

    private void deleteShift() {
        int row = shiftTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Chon ca!"); return; }
        String userName = (String) tableModel.getValueAt(row, 0);
        String date = (String) tableModel.getValueAt(row, 1);
        String label = (String) tableModel.getValueAt(row, 2);
        String shiftType = label.contains("Sang") ? "MORNING" : label.contains("Chieu") ? "AFTERNOON" : "EVENING";
        int uid = 0;
        if (users != null) for (User u : users) if (u.getFullName().equals(userName)) { uid = u.getUserId(); break; }
        int fuid = uid;
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() { Request req = new Request(ActionType.DELETE_SHIFT); req.put("userId", fuid); req.put("date", date); req.put("shiftType", shiftType); return client.sendRequest(req); }
            protected void done() { try { JOptionPane.showMessageDialog(ShiftPanel.this, get().getMessage()); loadShifts(); } catch (Exception ignored) {} }
        };
        w.execute();
    }
}
