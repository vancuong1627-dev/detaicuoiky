package client.network;

import common.protocol.Request;
import common.protocol.Response;

import java.io.*;
import java.net.Socket;

public class NetworkClient {

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private boolean connected = false;

    public synchronized boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            connected = true;
            System.out.println("[Client] Ket noi server thanh cong: " + host + ":" + port);
            return true;
        } catch (IOException e) {
            System.err.println("[Client] Khong ket noi duoc server: " + e.getMessage());
            connected = false;
            return false;
        }
    }

    public synchronized Response sendRequest(Request request) {
        if (!connected) {
            return Response.error("Chua ket noi den server!");
        }
        try {
            out.writeObject(request);
            out.flush();
            out.reset();
            Response response = (Response) in.readObject();
            return response;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Client] Loi gui/nhan: " + e.getMessage());
            connected = false;
            return Response.error("Mat ket noi den server!");
        }
    }

    public void disconnect() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() { return connected; }
}
