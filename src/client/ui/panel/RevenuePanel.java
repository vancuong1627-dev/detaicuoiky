package client.ui.panel;

import client.network.NetworkClient;
import common.model.Invoice;
import common.protocol.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static client.ui.component.StyledComponents.*;

public class RevenuePanel extends JPanel {

    private final NetworkClient client;
    private JTextField txtFromDate, txtToDate;
    private JLabel lblTotalRevenue;
    private JTable revenueTable;
    private DefaultTableModel tableModel;
    private DecimalFormat df = new DecimalFormat("#,###");

    public RevenuePanel(NetworkClient client) {
        this.client = client;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(createTitleLabel("THONG KE DOANH THU"), BorderLayout.NORTH);

        // Filter
        JPanel filterCard = createCardPanel("");
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(BG_CARD);

        filterPanel.add(createLabel("Tu ngay:"));
        txtFromDate = createTextField("yyyy-MM-dd");
        txtFromDate.setPreferredSize(new Dimension(130, 30));
        txtFromDate.setText(LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        filterPanel.add(txtFromDate);

        filterPanel.add(createLabel("Den ngay:"));
        txtToDate = createTextField("yyyy-MM-dd");
        txtToDate.setPreferredSize(new Dimension(130, 30));
        txtToDate.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        filterPanel.add(txtToDate);

        JButton btnSearch = createButton("Thong ke", ACCENT_BLUE);
        btnSearch.addActionListener(e -> loadRevenue());
        filterPanel.add(btnSearch);

        filterPanel.add(Box.createHorizontalStrut(20));
        lblTotalRevenue = new JLabel("TONG DOANH THU: 0 VND");
        lblTotalRevenue.setForeground(ACCENT_GREEN);
        lblTotalRevenue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        filterPanel.add(lblTotalRevenue);

        filterCard.add(filterPanel, BorderLayout.CENTER);
        add(filterCard, BorderLayout.NORTH);

        // Revenue table
        JPanel tableCard = createCardPanel("Chi tiet hoa don");
        String[] cols = {"Ma HD", "San", "Khach hang", "Ngay", "Gio", "So tien", "PT Thanh toan", "Ngay TT"};
        tableModel = new DefaultTableModel(cols, 0);
        revenueTable = createTable(tableModel);

        tableCard.add(wrapInScrollPane(revenueTable), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
    }

    private void loadRevenue() {
        SwingWorker<Object[], Void> w = new SwingWorker<>() {
            protected Object[] doInBackground() {
                Request req = new Request(ActionType.GET_REVENUE);
                req.put("fromDate", txtFromDate.getText().trim());
                req.put("toDate", txtToDate.getText().trim());
                Response resp = client.sendRequest(req);
                if (resp.isSuccess()) {
                    List<Object> data = (List<Object>) resp.getData();
                    double revenue = (Double) data.get(0);
                    List<Invoice> invoices = (List<Invoice>) data.get(1);
                    return new Object[]{revenue, invoices};
                }
                return null;
            }
            protected void done() {
                try {
                    Object[] result = get();
                    if (result != null) {
                        double revenue = (Double) result[0];
                        List<Invoice> invoices = (List<Invoice>) result[1];
                        lblTotalRevenue.setText("TONG DOANH THU: " + df.format(revenue) + " VND");
                        tableModel.setRowCount(0);
                        for (Invoice inv : invoices) {
                            tableModel.addRow(new Object[]{
                                    "HD-" + String.format("%05d", inv.getInvoiceId()),
                                    inv.getCourtName(), inv.getCustomerName(), inv.getBookingDate(),
                                    inv.getStartTime() + "-" + inv.getEndTime(),
                                    df.format(inv.getAmount()) + " VND",
                                    inv.getPaymentMethod(), inv.getPaidAt()
                            });
                        }
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(RevenuePanel.this, "Loi: " + e.getMessage());
                }
            }
        };
        w.execute();
    }
}
