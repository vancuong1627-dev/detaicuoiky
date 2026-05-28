package client.ui.panel;

import client.network.NetworkClient;
import common.model.*;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class CustomerBookingPanel extends JPanel {

    private final NetworkClient client;
    private final User currentUser;
    private JComboBox<String> cmbCourt;
    private JTextField txtDate, txtStartTime, txtEndTime;
    private JLabel lblEstimate;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private List<Court> courts;
    private DecimalFormat df = new DecimalFormat("#,###");

    public CustomerBookingPanel(NetworkClient client, User currentUser) {
        this.client = client;
        this.currentUser = currentUser;
        initUI();
        loadCourts();
        loadBookings();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        add(createTitleLabel("DAT SAN"), BorderLayout.NORTH);

        // Split: form left, table right
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setBackground(BG_DARK);
        split.setDividerLocation(380);
        split.setBorder(null);

        // Left: Form
        JPanel formCard = createCardPanel("Thong tin dat san");
        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setBackground(BG_CARD);

        // Customer info display
        JPanel customerInfoPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        customerInfoPanel.setBackground(BG_CARD);
        customerInfoPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel lblCustomerName = createLabel("Khach hang: " + currentUser.getFullName());
        lblCustomerName.setForeground(ACCENT_GREEN);
        lblCustomerName.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel lblCustomerPhone = createLabel("SDT: " + (currentUser.getPhone() != null ? currentUser.getPhone() : "Chua cap nhat"));
        lblCustomerPhone.setForeground(TEXT_SECONDARY);

        customerInfoPanel.add(lblCustomerName);
        customerInfoPanel.add(lblCustomerPhone);

        JPanel infoWrapper = new JPanel(new BorderLayout());
        infoWrapper.setBackground(new Color(38, 80, 60));
        infoWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_GREEN, 1),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        infoWrapper.add(customerInfoPanel, BorderLayout.CENTER);
        infoWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        formContent.add(Box.createVerticalStrut(8));
        formContent.add(infoWrapper);
        formContent.add(Box.createVerticalStrut(12));

        cmbCourt = createComboBox(new String[]{"Dang tai..."});
        txtDate = createTextField("yyyy-MM-dd");
        txtDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        txtStartTime = createTextField("HH:mm");
        txtStartTime.setText("08:00");
        txtEndTime = createTextField("HH:mm");
        txtEndTime.setText("09:00");

        formContent.add(createFormRow("San:", cmbCourt));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Ngay:", txtDate));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Gio bat dau:", txtStartTime));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Gio ket thuc:", txtEndTime));
        formContent.add(Box.createVerticalStrut(12));

        // Estimate display
        lblEstimate = createLabel("Tam tinh: ---");
        lblEstimate.setForeground(ACCENT_YELLOW);
        lblEstimate.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEstimate.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel estimatePanel = new JPanel(new BorderLayout());
        estimatePanel.setBackground(BG_CARD);
        estimatePanel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        estimatePanel.add(lblEstimate, BorderLayout.WEST);
        estimatePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        formContent.add(estimatePanel);
        formContent.add(Box.createVerticalStrut(12));

        // Auto calculate estimate when time changes
        txtStartTime.addActionListener(e -> updateEstimate());
        txtEndTime.addActionListener(e -> updateEstimate());
        cmbCourt.addActionListener(e -> updateEstimate());

        // Book button
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        btnPanel.setBackground(BG_CARD);

        JButton btnBook = createButton("DAT SAN", ACCENT_BLUE);
        btnBook.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBook.addActionListener(e -> bookCourt());

        JButton btnRefreshDate = createButton("Xem lich", ACCENT_PURPLE);
        btnRefreshDate.addActionListener(e -> loadBookings());

        btnPanel.add(btnBook);
        btnPanel.add(btnRefreshDate);
        formContent.add(btnPanel);

        formCard.add(formContent, BorderLayout.CENTER);
        split.setLeftComponent(formCard);

        // Right: Table - bookings for selected date
        JPanel tableCard = createCardPanel("Lich dat san trong ngay");
        String[] cols = {"San", "Gio bat dau", "Gio ket thuc", "Trang thai"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingTable = createTable(tableModel);

        JPanel tableTopPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tableTopPanel.setBackground(BG_CARD);
        JButton btnRefresh = createButton("Lam moi", ACCENT_BLUE);
        btnRefresh.setPreferredSize(new Dimension(100, 30));
        btnRefresh.addActionListener(e -> loadBookings());
        tableTopPanel.add(btnRefresh);

        JPanel tableContent = new JPanel(new BorderLayout(0, 8));
        tableContent.setBackground(BG_CARD);
        tableContent.add(tableTopPanel, BorderLayout.NORTH);
        tableContent.add(wrapInScrollPane(bookingTable), BorderLayout.CENTER);

        // Legend
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        legendPanel.setBackground(BG_CARD);
        JLabel legendNote = createLabel("* Xem lich de chon khung gio trong.");
        legendNote.setForeground(TEXT_SECONDARY);
        legendNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        legendPanel.add(legendNote);
        tableContent.add(legendPanel, BorderLayout.SOUTH);

        tableCard.add(tableContent, BorderLayout.CENTER);
        split.setRightComponent(tableCard);

        add(split, BorderLayout.CENTER);
    }

    private void updateEstimate() {
        try {
            if (courts == null || courts.isEmpty()) return;
            int idx = cmbCourt.getSelectedIndex();
            if (idx < 0) return;

            Court court = courts.get(idx);
            LocalTime start = LocalTime.parse(txtStartTime.getText().trim());
            LocalTime end = LocalTime.parse(txtEndTime.getText().trim());
            if (end.isAfter(start)) {
                long minutes = ChronoUnit.MINUTES.between(start, end);
                double hours = minutes / 60.0;
                double amount = hours * court.getPricePerHour();
                lblEstimate.setText("Tam tinh: " + df.format(amount) + " VND (" + String.format("%.1f", hours) + " gio)");
            } else {
                lblEstimate.setText("Tam tinh: Gio khong hop le");
            }
        } catch (Exception ignored) {
            lblEstimate.setText("Tam tinh: ---");
        }
    }

    private void loadCourts() {
        SwingWorker<List<Court>, Void> w = new SwingWorker<>() {
            protected List<Court> doInBackground() {
                Response resp = client.sendRequest(new Request(ActionType.GET_COURTS));
                return resp.isSuccess() ? (List<Court>) resp.getData() : null;
            }
            protected void done() {
                try {
                    courts = get();
                    if (courts != null) {
                        cmbCourt.removeAllItems();
                        for (Court c : courts) {
                            String type = c.isBadminton() ? "Cau long" : "Bong da";
                            cmbCourt.addItem(c.getCourtId() + " - " + c.getCourtName() +
                                    " (" + type + " | " + df.format(c.getPricePerHour()) + " VND/h)");
                        }
                        updateEstimate();
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void loadBookings() {
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            protected List<Booking> doInBackground() {
                Request req = new Request(ActionType.GET_BOOKINGS_BY_DATE);
                req.put("date", txtDate.getText().trim());
                Response resp = client.sendRequest(req);
                return resp.isSuccess() ? (List<Booking>) resp.getData() : null;
            }
            protected void done() {
                try {
                    List<Booking> bookings = get();
                    tableModel.setRowCount(0);
                    if (bookings != null) {
                        for (Booking b : bookings) {
                            tableModel.addRow(new Object[]{
                                    b.getCourtName(),
                                    b.getStartTime(),
                                    b.getEndTime(),
                                    getStatusVi(b.getStatus())
                            });
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void bookCourt() {
        if (courts == null || courts.isEmpty()) return;
        int idx = cmbCourt.getSelectedIndex();
        if (idx < 0) return;

        // Validate
        String date = txtDate.getText().trim();
        String startTime = txtStartTime.getText().trim();
        String endTime = txtEndTime.getText().trim();

        if (date.isEmpty() || startTime.isEmpty() || endTime.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui long nhap day du thong tin!",
                    "Loi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Court selected = courts.get(idx);

        // Confirmation
        try {
            LocalTime start = LocalTime.parse(startTime);
            LocalTime end = LocalTime.parse(endTime);
            long minutes = ChronoUnit.MINUTES.between(start, end);
            double hours = minutes / 60.0;
            double amount = hours * selected.getPricePerHour();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Xac nhan dat san?\n\n" +
                            "San: " + selected.getCourtName() + "\n" +
                            "Ngay: " + date + "\n" +
                            "Gio: " + startTime + " - " + endTime + "\n" +
                            "Thanh tien: " + df.format(amount) + " VND\n",
                    "Xac nhan dat san", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gio nhap khong hop le!",
                    "Loi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Request req = new Request(ActionType.CUSTOMER_BOOK_COURT);
        req.put("courtId", selected.getCourtId());
        req.put("bookingDate", date);
        req.put("startTime", startTime);
        req.put("endTime", endTime);

        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() { return client.sendRequest(req); }
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(CustomerBookingPanel.this, resp.getMessage(),
                                "Thanh cong", JOptionPane.INFORMATION_MESSAGE);
                        loadBookings();
                    } else {
                        JOptionPane.showMessageDialog(CustomerBookingPanel.this, resp.getMessage(),
                                "Loi", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(CustomerBookingPanel.this, "Loi: " + e.getMessage(),
                            "Loi", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private String getStatusVi(String status) {
        switch (status) {
            case "BOOKED": return "Da dat";
            case "PLAYING": return "Dang choi";
            case "COMPLETED": return "Hoan thanh";
            case "CANCELLED": return "Da huy";
            default: return status;
        }
    }
}
