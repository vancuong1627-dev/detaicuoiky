package client.ui.panel;

import client.network.NetworkClient;
import common.model.*;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class BookingPanel extends JPanel {

    private final NetworkClient client;
    private final User currentUser;
    private JComboBox<String> cmbCourt;
    private JTextField txtDate, txtStartTime, txtEndTime;
    private JTextField txtCustomerName, txtCustomerPhone;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private List<Court> courts;
    private List<Booking> bookings;
    private DecimalFormat df = new DecimalFormat("#,###");

    public BookingPanel(NetworkClient client, User currentUser) {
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
        split.setDividerLocation(350);
        split.setBorder(null);

        // Left: Form
        JPanel formCard = createCardPanel("Thong tin dat san");
        JPanel formContent = new JPanel();
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));
        formContent.setBackground(BG_CARD);

        cmbCourt = createComboBox(new String[]{"Dang tai..."});
        txtDate = createTextField("yyyy-MM-dd");
        txtDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        txtStartTime = createTextField("HH:mm");
        txtStartTime.setText("08:00");
        txtEndTime = createTextField("HH:mm");
        txtEndTime.setText("09:00");
        txtCustomerName = createTextField("Ten khach hang");
        txtCustomerPhone = createTextField("So dien thoai");

        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("San:", cmbCourt));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Ngay:", txtDate));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Gio bat dau:", txtStartTime));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Gio ket thuc:", txtEndTime));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("Ten khach:", txtCustomerName));
        formContent.add(Box.createVerticalStrut(8));
        formContent.add(createFormRow("SDT:", txtCustomerPhone));
        formContent.add(Box.createVerticalStrut(16));

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 6, 6));
        btnPanel.setBackground(BG_CARD);

        JButton btnBook = createButton("Dat san", ACCENT_BLUE);
        btnBook.addActionListener(e -> bookCourt());

        JButton btnStart = createButton("Bat dau choi", ACCENT_GREEN);
        btnStart.addActionListener(e -> startPlaying());

        JButton btnComplete = createButton("Hoan thanh", ACCENT_PURPLE);
        btnComplete.addActionListener(e -> completeBooking());

        JButton btnCancel = createButton("Huy dat", ACCENT_RED);
        btnCancel.addActionListener(e -> cancelBooking());

        btnPanel.add(btnBook);
        btnPanel.add(btnStart);
        btnPanel.add(btnComplete);
        btnPanel.add(btnCancel);

        formContent.add(btnPanel);
        formCard.add(formContent, BorderLayout.CENTER);
        split.setLeftComponent(formCard);

        // Right: Table
        JPanel tableCard = createCardPanel("Lich dat san hom nay");
        String[] cols = {"ID", "San", "Khach hang", "SDT", "Bat dau", "Ket thuc", "Thanh tien", "Trang thai"};
        tableModel = new DefaultTableModel(cols, 0);
        bookingTable = createTable(tableModel);
        bookingTable.getColumnModel().getColumn(0).setMaxWidth(50);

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
        tableCard.add(tableContent, BorderLayout.CENTER);
        split.setRightComponent(tableCard);

        add(split, BorderLayout.CENTER);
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
                            cmbCourt.addItem(c.getCourtId() + " - " + c.getCourtName() +
                                    " (" + df.format(c.getPricePerHour()) + " VND/h)");
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    public void loadBookings() {
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            protected List<Booking> doInBackground() {
                Request req = new Request(ActionType.GET_BOOKINGS_BY_DATE);
                req.put("date", txtDate.getText().trim());
                Response resp = client.sendRequest(req);
                return resp.isSuccess() ? (List<Booking>) resp.getData() : null;
            }
            protected void done() {
                try {
                    bookings = get();
                    tableModel.setRowCount(0);
                    if (bookings != null) {
                        for (Booking b : bookings) {
                            tableModel.addRow(new Object[]{
                                    b.getBookingId(),
                                    b.getCourtName(),
                                    b.getCustomerName(),
                                    b.getCustomerPhone(),
                                    b.getStartTime(),
                                    b.getEndTime(),
                                    df.format(b.getTotalAmount()) + " VND",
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

        Court selected = courts.get(idx);
        Request req = new Request(ActionType.BOOK_COURT);
        req.put("courtId", selected.getCourtId());
        req.put("bookingDate", txtDate.getText().trim());
        req.put("startTime", txtStartTime.getText().trim());
        req.put("endTime", txtEndTime.getText().trim());
        req.put("customerName", txtCustomerName.getText().trim());
        req.put("customerPhone", txtCustomerPhone.getText().trim());
        req.put("memberId", 0);

        sendAsync(req);
    }

    private void startPlaying() {
        int bookingId = getSelectedBookingId();
        if (bookingId < 0) return;
        Request req = new Request(ActionType.START_PLAYING);
        req.put("bookingId", bookingId);
        sendAsync(req);
    }

    private void completeBooking() {
        int bookingId = getSelectedBookingId();
        if (bookingId < 0) return;
        Request req = new Request(ActionType.COMPLETE_BOOKING);
        req.put("bookingId", bookingId);
        sendAsync(req);
    }

    private void cancelBooking() {
        int bookingId = getSelectedBookingId();
        if (bookingId < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Ban co chac muon huy dat san nay?",
                "Xac nhan", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Request req = new Request(ActionType.CANCEL_BOOKING);
            req.put("bookingId", bookingId);
            sendAsync(req);
        }
    }

    private void sendAsync(Request req) {
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() { return client.sendRequest(req); }
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(BookingPanel.this, resp.getMessage(),
                                "Thanh cong", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(BookingPanel.this, resp.getMessage(),
                                "Loi", JOptionPane.ERROR_MESSAGE);
                    }
                    loadBookings();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(BookingPanel.this, "Loi: " + e.getMessage(),
                            "Loi", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private int getSelectedBookingId() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui long chon 1 booking trong bang!");
            return -1;
        }
        return (int) tableModel.getValueAt(row, 0);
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
