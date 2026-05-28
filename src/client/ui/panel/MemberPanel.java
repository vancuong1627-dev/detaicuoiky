package client.ui.panel;

import client.network.NetworkClient;
import common.model.Member;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class MemberPanel extends JPanel {

    private final NetworkClient client;
    private JTextField txtName, txtPhone, txtEmail;
    private JComboBox<String> cmbType;
    private JTable memberTable;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private List<Member> members;
    private DecimalFormat df = new DecimalFormat("#,###");

    public MemberPanel(NetworkClient client) {
        this.client = client;
        initUI();
        loadMembers();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createTitleLabel("QUAN LY HOI VIEN"), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setBackground(BG_DARK);
        split.setDividerLocation(320);
        split.setBorder(null);

        // Form
        JPanel formCard = createCardPanel("Thong tin hoi vien");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(BG_CARD);

        txtName = createTextField("Ho ten");
        txtPhone = createTextField("So dien thoai");
        txtEmail = createTextField("Email");
        cmbType = createComboBox(new String[]{"REGULAR", "VIP"});

        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Ho ten:", txtName));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("SDT:", txtPhone));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Email:", txtEmail));
        form.add(Box.createVerticalStrut(8));
        form.add(createFormRow("Loai:", cmbType));
        form.add(Box.createVerticalStrut(16));

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        btnPanel.setBackground(BG_CARD);

        JButton btnAdd = createButton("Them", ACCENT_GREEN);
        btnAdd.addActionListener(e -> addMember());
        JButton btnUpdate = createButton("Cap nhat", ACCENT_BLUE);
        btnUpdate.addActionListener(e -> updateMember());
        JButton btnDelete = createButton("Xoa", ACCENT_RED);
        btnDelete.addActionListener(e -> deleteMember());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        form.add(btnPanel);

        formCard.add(form, BorderLayout.CENTER);
        split.setLeftComponent(formCard);

        // Table
        JPanel tableCard = createCardPanel("Danh sach hoi vien");
        JPanel tableContent = new JPanel(new BorderLayout(0, 8));
        tableContent.setBackground(BG_CARD);

        // Search bar
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(BG_CARD);
        txtSearch = createTextField("Tim theo SDT...");
        JButton btnSearch = createButton("Tim", ACCENT_BLUE);
        btnSearch.setPreferredSize(new Dimension(80, 30));
        btnSearch.addActionListener(e -> searchMember());
        JButton btnAll = createButton("Tat ca", ACCENT_PURPLE);
        btnAll.setPreferredSize(new Dimension(80, 30));
        btnAll.addActionListener(e -> loadMembers());
        searchPanel.add(txtSearch, BorderLayout.CENTER);
        JPanel searchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        searchBtns.setBackground(BG_CARD);
        searchBtns.add(btnSearch);
        searchBtns.add(btnAll);
        searchPanel.add(searchBtns, BorderLayout.EAST);
        tableContent.add(searchPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Ho ten", "SDT", "Email", "Loai", "Tong chi tieu"};
        tableModel = new DefaultTableModel(cols, 0);
        memberTable = createTable(tableModel);
        memberTable.getColumnModel().getColumn(0).setMaxWidth(50);
        memberTable.getSelectionModel().addListSelectionListener(e -> fillForm());

        tableContent.add(wrapInScrollPane(memberTable), BorderLayout.CENTER);
        tableCard.add(tableContent, BorderLayout.CENTER);
        split.setRightComponent(tableCard);

        add(split, BorderLayout.CENTER);
    }

    public void loadMembers() {
        SwingWorker<List<Member>, Void> w = new SwingWorker<>() {
            protected List<Member> doInBackground() {
                Response resp = client.sendRequest(new Request(ActionType.GET_MEMBERS));
                return resp.isSuccess() ? (List<Member>) resp.getData() : null;
            }
            protected void done() {
                try {
                    members = get();
                    updateTable();
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        if (members != null) {
            for (Member m : members) {
                tableModel.addRow(new Object[]{
                        m.getMemberId(), m.getFullName(), m.getPhone(),
                        m.getEmail(), m.getMemberType(), df.format(m.getTotalSpent()) + " VND"
                });
            }
        }
    }

    private void fillForm() {
        int row = memberTable.getSelectedRow();
        if (row >= 0 && members != null && row < members.size()) {
            Member m = members.get(row);
            txtName.setText(m.getFullName());
            txtPhone.setText(m.getPhone());
            txtEmail.setText(m.getEmail());
            cmbType.setSelectedItem(m.getMemberType());
        }
    }

    private void addMember() {
        Member m = new Member(txtName.getText().trim(), txtPhone.getText().trim(),
                txtEmail.getText().trim(), (String) cmbType.getSelectedItem());

        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() {
                Request req = new Request(ActionType.ADD_MEMBER);
                req.put("member", m);
                return client.sendRequest(req);
            }
            protected void done() {
                try {
                    Response resp = get();
                    showMsg(resp);
                    if (resp.isSuccess()) { clearForm(); loadMembers(); }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void updateMember() {
        int row = memberTable.getSelectedRow();
        if (row < 0 || members == null) { JOptionPane.showMessageDialog(this, "Chon hoi vien!"); return; }

        Member m = members.get(row);
        m.setFullName(txtName.getText().trim());
        m.setPhone(txtPhone.getText().trim());
        m.setEmail(txtEmail.getText().trim());
        m.setMemberType((String) cmbType.getSelectedItem());

        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() {
                Request req = new Request(ActionType.UPDATE_MEMBER);
                req.put("member", m);
                return client.sendRequest(req);
            }
            protected void done() {
                try { showMsg(get()); loadMembers(); } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void deleteMember() {
        int row = memberTable.getSelectedRow();
        if (row < 0 || members == null) { JOptionPane.showMessageDialog(this, "Chon hoi vien!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xac nhan xoa?", "Xoa", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        int id = members.get(row).getMemberId();
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() {
                Request req = new Request(ActionType.DELETE_MEMBER);
                req.put("memberId", id);
                return client.sendRequest(req);
            }
            protected void done() {
                try { showMsg(get()); loadMembers(); clearForm(); } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void searchMember() {
        String phone = txtSearch.getText().trim();
        if (phone.isEmpty()) { loadMembers(); return; }
        SwingWorker<List<Member>, Void> w = new SwingWorker<>() {
            protected List<Member> doInBackground() {
                Request req = new Request(ActionType.SEARCH_MEMBER);
                req.put("phone", phone);
                Response resp = client.sendRequest(req);
                return resp.isSuccess() ? (List<Member>) resp.getData() : null;
            }
            protected void done() {
                try { members = get(); updateTable(); } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void clearForm() {
        txtName.setText(""); txtPhone.setText(""); txtEmail.setText("");
    }

    private void showMsg(Response resp) {
        JOptionPane.showMessageDialog(this, resp.getMessage(),
                resp.isSuccess() ? "Thanh cong" : "Loi",
                resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }
}
