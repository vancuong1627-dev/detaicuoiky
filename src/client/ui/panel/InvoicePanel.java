package client.ui.panel;

import client.io.InvoiceExporter;
import client.network.NetworkClient;
import common.model.*;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class InvoicePanel extends JPanel {

    private final NetworkClient client;
    private final User currentUser;
    private JTable unpaidTable, invoiceTable;
    private DefaultTableModel unpaidModel, invoiceModel;
    private JComboBox<String> cmbPayment;
    private DecimalFormat df = new DecimalFormat("#,###");

    public InvoicePanel(NetworkClient client, User currentUser) {
        this.client = client;
        this.currentUser = currentUser;
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(createTitleLabel("THANH TOAN & HOA DON"), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        split.setBackground(BG_DARK);
        split.setDividerLocation(250);
        split.setBorder(null);

        // Top: Unpaid bookings
        JPanel unpaidCard = createCardPanel("Booking chua thanh toan");
        String[] cols1 = {"ID", "San", "Khach hang", "Ngay", "Bat dau", "Ket thuc", "Thanh tien"};
        unpaidModel = new DefaultTableModel(cols1, 0);
        unpaidTable = createTable(unpaidModel);
        unpaidTable.getColumnModel().getColumn(0).setMaxWidth(50);

        JPanel unpaidBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        unpaidBtns.setBackground(BG_CARD);
        cmbPayment = createComboBox(new String[]{"CASH", "TRANSFER"});
        cmbPayment.setPreferredSize(new Dimension(120, 30));
        JButton btnPay = createButton("Thanh toan", ACCENT_GREEN);
        btnPay.addActionListener(e -> createInvoice());
        JButton btnRefresh = createButton("Lam moi", ACCENT_BLUE);
        btnRefresh.addActionListener(e -> loadData());
        unpaidBtns.add(createLabel("Phuong thuc:"));
        unpaidBtns.add(cmbPayment);
        unpaidBtns.add(btnPay);
        unpaidBtns.add(btnRefresh);

        JPanel unpaidContent = new JPanel(new BorderLayout(0, 8));
        unpaidContent.setBackground(BG_CARD);
        unpaidContent.add(wrapInScrollPane(unpaidTable), BorderLayout.CENTER);
        unpaidContent.add(unpaidBtns, BorderLayout.SOUTH);
        unpaidCard.add(unpaidContent, BorderLayout.CENTER);
        split.setTopComponent(unpaidCard);

        // Bottom: Paid invoices
        JPanel invoiceCard = createCardPanel("Hoa don da thanh toan");
        String[] cols2 = {"Ma HD", "San", "Khach hang", "Ngay", "So tien", "Phuong thuc", "Ngay TT"};
        invoiceModel = new DefaultTableModel(cols2, 0);
        invoiceTable = createTable(invoiceModel);

        JPanel invoiceBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        invoiceBtns.setBackground(BG_CARD);
        JButton btnExport = createButton("Xuat hoa don (.txt)", ACCENT_PURPLE);
        btnExport.setPreferredSize(new Dimension(180, 34));
        btnExport.addActionListener(e -> exportInvoice());
        invoiceBtns.add(btnExport);

        JPanel invoiceContent = new JPanel(new BorderLayout(0, 8));
        invoiceContent.setBackground(BG_CARD);
        invoiceContent.add(wrapInScrollPane(invoiceTable), BorderLayout.CENTER);
        invoiceContent.add(invoiceBtns, BorderLayout.SOUTH);
        invoiceCard.add(invoiceContent, BorderLayout.CENTER);
        split.setBottomComponent(invoiceCard);

        add(split, BorderLayout.CENTER);
    }

    public void loadData() {
        // Load unpaid bookings (COMPLETED but no invoice)
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            protected Object[] doInBackground() {
                Request req1 = new Request(ActionType.GET_BOOKINGS_BY_DATE);
                req1.put("date", "ALL_COMPLETED");
                // We'll use GET_INVOICES to get paid ones
                Request req2 = new Request(ActionType.GET_INVOICES);
                Response resp2 = client.sendRequest(req2);
                List<Invoice> invoices = resp2.isSuccess() ? (List<Invoice>) resp2.getData() : null;
                return new Object[]{invoices};
            }
            protected void done() {
                try {
                    Object[] result = get();
                    List<Invoice> invoices = (List<Invoice>) result[0];
                    invoiceModel.setRowCount(0);
                    if (invoices != null) {
                        for (Invoice inv : invoices) {
                            invoiceModel.addRow(new Object[]{
                                    "HD-" + String.format("%05d", inv.getInvoiceId()),
                                    inv.getCourtName(), inv.getCustomerName(), inv.getBookingDate(),
                                    df.format(inv.getAmount()) + " VND", inv.getPaymentMethod(), inv.getPaidAt()
                            });
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();

        // Load unpaid bookings
        loadUnpaidBookings();
    }

    private List<Booking> unpaidBookings;

    private void loadUnpaidBookings() {
        SwingWorker<List<Booking>, Void> w = new SwingWorker<>() {
            protected List<Booking> doInBackground() {
                // Get bookings with COMPLETED status but no invoice
                // Use a special request to server
                Request req = new Request(ActionType.GET_BOOKINGS_BY_DATE);
                req.put("date", java.time.LocalDate.now().toString());
                Response resp = client.sendRequest(req);
                if (resp.isSuccess()) {
                    List<Booking> all = (List<Booking>) resp.getData();
                    // Filter completed ones
                    java.util.List<Booking> completed = new java.util.ArrayList<>();
                    if (all != null) {
                        for (Booking b : all) {
                            if ("COMPLETED".equals(b.getStatus())) completed.add(b);
                        }
                    }
                    return completed;
                }
                return null;
            }
            protected void done() {
                try {
                    unpaidBookings = get();
                    unpaidModel.setRowCount(0);
                    if (unpaidBookings != null) {
                        for (Booking b : unpaidBookings) {
                            unpaidModel.addRow(new Object[]{
                                    b.getBookingId(), b.getCourtName(), b.getCustomerName(),
                                    b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                                    df.format(b.getTotalAmount()) + " VND"
                            });
                        }
                    }
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void createInvoice() {
        int row = unpaidTable.getSelectedRow();
        if (row < 0 || unpaidBookings == null) {
            JOptionPane.showMessageDialog(this, "Vui long chon booking chua thanh toan!");
            return;
        }
        Booking b = unpaidBookings.get(row);
        SwingWorker<Response, Void> w = new SwingWorker<>() {
            protected Response doInBackground() {
                Request req = new Request(ActionType.CREATE_INVOICE);
                req.put("bookingId", b.getBookingId());
                req.put("paymentMethod", cmbPayment.getSelectedItem());
                return client.sendRequest(req);
            }
            protected void done() {
                try {
                    Response resp = get();
                    JOptionPane.showMessageDialog(InvoicePanel.this, resp.getMessage(),
                            resp.isSuccess() ? "Thanh cong" : "Loi",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                    if (resp.isSuccess()) loadData();
                } catch (Exception ignored) {}
            }
        };
        w.execute();
    }

    private void exportInvoice() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui long chon hoa don de xuat!");
            return;
        }

        // Build invoice object from table data
        Invoice inv = new Invoice();
        inv.setInvoiceId(Integer.parseInt(((String) invoiceModel.getValueAt(row, 0)).replace("HD-", "")));
        inv.setCourtName((String) invoiceModel.getValueAt(row, 1));
        inv.setCustomerName((String) invoiceModel.getValueAt(row, 2));
        inv.setBookingDate((String) invoiceModel.getValueAt(row, 3));
        String amountStr = ((String) invoiceModel.getValueAt(row, 4)).replace(" VND", "").replace(",", "");
        inv.setAmount(Double.parseDouble(amountStr));
        inv.setPaymentMethod((String) invoiceModel.getValueAt(row, 5));
        inv.setPaidAt((String) invoiceModel.getValueAt(row, 6));

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("HoaDon_HD-" + String.format("%05d", inv.getInvoiceId()) + ".txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (InvoiceExporter.exportToTextFile(inv, path)) {
                JOptionPane.showMessageDialog(this, "Xuat hoa don thanh cong!\n" + path,
                        "Thanh cong", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Xuat hoa don that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
