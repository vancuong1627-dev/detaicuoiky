package server;

import common.model.User;
import common.protocol.*;
import server.service.BookingService;

import java.io.*;
import java.net.Socket;

public class ClientHandler extends Thread {

    private final Socket socket;
    private final BookingService service;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private User currentUser;
    private boolean running = true;

    public ClientHandler(Socket socket, BookingService service) {
        this.socket = socket;
        this.service = service;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            System.out.println("[Server] Client ket noi: " + socket.getInetAddress());

            while (running) {
                try {
                    Request request = (Request) in.readObject();
                    System.out.println("[Server] Nhan request: " + request.getAction() + " tu " +
                            (currentUser != null ? currentUser.getUsername() : "chua dang nhap"));

                    Response response = service.handleRequest(request, currentUser);

                    // If login successful, save user
                    if (request.getAction() == ActionType.LOGIN && response.isSuccess()) {
                        currentUser = (User) response.getData();
                    }

                    sendResponse(response);

                } catch (EOFException e) {
                    System.out.println("[Server] Client ngat ket noi.");
                    break;
                } catch (ClassNotFoundException e) {
                    System.err.println("[Server] Loi doc request: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("[Server] Client disconnect: " + e.getMessage());
        } finally {
            close();
        }
    }

    public synchronized void sendResponse(Response response) {
        try {
            out.writeObject(response);
            out.flush();
            out.reset(); // Reset object cache to send fresh data
        } catch (IOException e) {
            System.err.println("[Server] Loi gui response: " + e.getMessage());
        }
    }

    public void close() {
        running = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public User getCurrentUser() { return currentUser; }
    public boolean isConnected() { return socket != null && !socket.isClosed(); }
}
