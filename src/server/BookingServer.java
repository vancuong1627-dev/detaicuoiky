package server;

import server.db.DatabaseConnection;
import server.db.UserDAO;
import server.service.BookingService;

import java.io.File;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class BookingServer {

    private static final int PORT = 9999;
    private final List<ClientHandler> clients = new ArrayList<>();
    private BookingService service;
    private boolean running = true;

    public static void main(String[] args) {
        new BookingServer().start();
    }

    public void start() {
        System.out.println("========================================");
        System.out.println("  HE THONG QUAN LY DAT SAN THE THAO");
        System.out.println("  Server dang khoi dong...");
        System.out.println("========================================");

        // Test database connection
        try {
            DatabaseConnection.getInstance().getConnection();
            System.out.println("[Server] Ket noi database thanh cong!");
        } catch (Exception e) {
            System.err.println("[Server] LOI: Khong ket noi duoc database!");
            System.err.println("[Server] " + e.getMessage());
            System.err.println("[Server] Hay chay file db_init.sql truoc!");
            return;
        }

        // Init default users if empty
        initDefaultUsers();

        // Init service
        String shiftPath = getShiftXmlPath();
        service = new BookingService(shiftPath);

        // Start server
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("[Server] Dang lang nghe tren port " + PORT + "...");
            System.out.println("[Server] San sang nhan ket noi tu Client!");
            System.out.println("========================================");

            while (running) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, service);
                clients.add(handler);
                handler.start();
                System.out.println("[Server] So client ket noi: " + getActiveClientCount());
            }
        } catch (Exception e) {
            System.err.println("[Server] Loi: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initDefaultUsers() {
        try {
            UserDAO userDAO = new UserDAO();
            if (userDAO.getUserCount() == 0) {
                System.out.println("[Server] Tao tai khoan mac dinh...");
                userDAO.createUser("admin", "admin123", "Quan Ly", "ADMIN", "0900000001");
                userDAO.createUser("staff1", "staff123", "Nhan Vien 1", "STAFF", "0900000002");
                userDAO.createUser("staff2", "staff123", "Nhan Vien 2", "STAFF", "0900000003");
                System.out.println("[Server] Da tao 3 tai khoan: admin/admin123, staff1/staff123, staff2/staff123");
            }
        } catch (Exception e) {
            System.err.println("[Server] Loi tao user mac dinh: " + e.getMessage());
        }
    }

    private String getShiftXmlPath() {
        // Try to find shifts.xml relative to the running location
        String[] paths = {
            "src/data/shifts.xml",
            "data/shifts.xml",
            "../src/data/shifts.xml"
        };
        for (String p : paths) {
            File f = new File(p);
            if (f.exists()) return f.getAbsolutePath();
        }
        // Default: create in src/data
        File f = new File("src/data/shifts.xml");
        f.getParentFile().mkdirs();
        return f.getAbsolutePath();
    }

    private int getActiveClientCount() {
        clients.removeIf(c -> !c.isConnected());
        return clients.size();
    }
}
