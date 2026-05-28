package client.ui.panel;

import client.network.NetworkClient;
import common.model.*;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class MyBookingsPanel extends JPanel {

    private final NetworkClient client;
    private final User currentUser;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private List<Booking> bookings;
    private DecimalFormat df = new DecimalFormat("#,###");

    public MyBookingsPanel(NetworkClient client, User currentUser) {
        this.client = client;
        this.currentUser = currentUser;
        initUI();
        loadMyBookings();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        add(createTitleLabel("DON DAT CUA TOI"), BorderLayout.NORTH);

        // Main content card
        JPanel mainCard = createCardPanel("Lich su dat san");

        // Top controls
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_CARD);

        // Info label
        JLabel lblInfo = createLabel("Danh sach tat ca cac don dat san cua ban");
        lblInfo.setForeground(TEXT_SECONDARY);
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        topPanel.add(lblInfo, BorderLayout.WEST);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(BG_CARD);

        JButton btnCancel = createButton("Huy dat san", ACCENT_RED);
        btnCancel.addActionListener(e -> cancelBooking());

        JButton btnRefresh = createButton("Lam moi", ACCENT_BLUE);
        btnRefresh.addActionListener(e -> loadMyBookings());

        btnPanel.add(btnCancel);
        btnPanel.add(btnRefresh);
        topPanel.add(btnPanel, BorderLayout.EAST);

        // Table
        String[] cols = {"ID", "San", "Ngay", "Gio bat dau", "Gio ket thuc", "Thanh tien", "Trang thai"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingTable = createTable(tableModel);
        bookingTable.getColumnModel().getColumn(0).setMaxWidth(50);
        bookingTable.getColumnModel().getColumn(3).setMaxWidth(100);
        bookingTable.getColumnModel().getColumn(4).setMaxWidth(100);

        // Status column color renderer
        bookingTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    String status = value != null ? value.toString() : "";
                    switch (status) {
                        case "Da dat":
                            c.setForeground(ACCENT_YELLOW);
                            break;
                        case "Dang choi":
                            c.setForeground(ACCENT_BLUE);
                            break;
                        case "Hoan thanh":
                            c.setForeground(ACCENT_GREEN);
                            break;
                        case "Da huy":
                            c.setForeground(ACCENT_RED);
                            break;
                        default:
                            c.setForeground(TEXT_PRIMARY);
                    }
                    c.setBackground(BG_CARD);
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return c;
            }
        });

        JPanel tableContent = new JPanel(new BorderLayout(0, 8));
        tableContent.setBackground(BG_CARD);
        tableContent.add(topPanel, BorderLayout.NORTH);
        tableContent.add(wrapInScrollPane(bookingTable), BorderLayout.CENTER);

        // Bottom summary
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        bottomPanel.setBackground(BG_CARD);
        JLabel lblNote = createLabel("* Chi co the huy cac don dat co trang thai 'Da dat' (chua bat dau choi).");
        lblNote.setForeground(TEXT_SECONDARY);
        lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        bottomPanel.add(lblNote);
        tableContent.add(bottomPanel, BorderLayout.SOUTH);

        mainCard.add(tableContent, BorderLayout.CENTER);
        add(mainCard, BorderLayout.CENTER);
    }

    private void loadMyBookings() {
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            protected List<Booking> doInBackground() {
                Request req = new Request(ActionType.GET_MY_BOOKINGS);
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
                                    b.getBookingDate(),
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

    private void cancelBooking() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui long chon 1 don dat trong bang!");
            return;
        }

        int bookingId = (int) tableModel.getValueAt(row, 0);
        String status = tableModel.getValueAt(row, 6).toString();

        if (!"Da dat".equals(status)) {
            JOptionPane.showMessageDialog(this,
                    "Chi co the huy don dat co trang thai 'Da dat'!\nTrang thai hien tai: " + status,
                    "Khong the huy", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String courtName = tableModel.getValueAt(row, 1).toString();
        String date = tableModel.getValueAt(row, 2).toString();
        String startTime = tableModel.getValueAt(row, 3).toString();
        String endTime = tableModel.getValueAt(row, 4).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Ban co chac muon huy don dat nay?\n\n" +
                        "San: " + courtName + "\n" +
                        "Ngay: " + date + "\n" +
                        "Gio: " + startTime + " - " + endTime + "\n",
                "Xac nhan huy dat san", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        Request req = new Request(ActionType.CUSTOMER_CANCEL_BOOKING);
        req.put("bookingId", bookingId);

        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() { return client.sendRequest(req); }
            protected void done() {
                try {
                    Response resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(MyBookingsPanel.this, resp.getMessage(),
                                "Thanh cong", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(MyBookingsPanel.this, resp.getMessage(),
                                "Loi", JOptionPane.ERROR_MESSAGE);
                    }
                    loadMyBookings();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MyBookingsPanel.this, "Loi: " + e.getMessage(),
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
