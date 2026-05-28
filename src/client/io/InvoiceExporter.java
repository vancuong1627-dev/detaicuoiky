package client.io;

import common.model.Booking;
import common.model.Court;
import common.model.Invoice;

import java.io.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InvoiceExporter {

    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,###");

    public static boolean exportToTextFile(Invoice invoice, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {

            String line = "=".repeat(50);
            String dash = "-".repeat(50);

            writer.write(line); writer.newLine();
            writer.write(centerText("HOA DON THANH TOAN", 50)); writer.newLine();
            writer.write(centerText("HE THONG QUAN LY SAN THE THAO", 50)); writer.newLine();
            writer.write(line); writer.newLine();
            writer.newLine();

            writer.write(String.format("  Ma hoa don    : HD-%05d", invoice.getInvoiceId())); writer.newLine();
            writer.write(String.format("  Ma dat san    : #%d", invoice.getBookingId())); writer.newLine();
            writer.write(String.format("  Ngay thanh toan: %s", invoice.getPaidAt() != null ? invoice.getPaidAt() : now())); writer.newLine();
            writer.newLine();

            writer.write(dash); writer.newLine();
            writer.write("  THONG TIN CHI TIET"); writer.newLine();
            writer.write(dash); writer.newLine();

            writer.write(String.format("  San           : %s", nvl(invoice.getCourtName()))); writer.newLine();
            writer.write(String.format("  Khach hang    : %s", nvl(invoice.getCustomerName()))); writer.newLine();
            writer.write(String.format("  Ngay choi     : %s", nvl(invoice.getBookingDate()))); writer.newLine();
            writer.write(String.format("  Gio bat dau   : %s", nvl(invoice.getStartTime()))); writer.newLine();
            writer.write(String.format("  Gio ket thuc  : %s", nvl(invoice.getEndTime()))); writer.newLine();
            writer.write(String.format("  Phuong thuc TT: %s", "CASH".equals(invoice.getPaymentMethod()) ? "Tien mat" : "Chuyen khoan")); writer.newLine();
            writer.newLine();

            writer.write(dash); writer.newLine();
            writer.write(String.format("  TONG TIEN     : %s VND", MONEY_FORMAT.format(invoice.getAmount()))); writer.newLine();
            writer.write(line); writer.newLine();
            writer.newLine();

            writer.write(centerText("Cam on quy khach!", 50)); writer.newLine();
            writer.write(centerText("Hen gap lai!", 50)); writer.newLine();
            writer.write(line); writer.newLine();

            writer.flush();
            System.out.println("[IO] Xuat hoa don thanh cong: " + filePath);
            return true;

        } catch (IOException e) {
            System.err.println("[IO] Loi xuat hoa don: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private static String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    private static String nvl(String s) {
        return s != null ? s : "N/A";
    }

    private static String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
