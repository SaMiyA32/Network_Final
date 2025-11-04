package lk.ijse.Controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ServerController {

    @FXML
    public ImageView imageView;
    @FXML
    private TextArea txtChatArea;
    @FXML
    private TextField txtMessage;
    @FXML
    private Button btnSend;

    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    @FXML
    public void initialize() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(3000);
                appendText("Server Started! Waiting for Users...\n");

                while (true) {
                    Socket socket = serverSocket.accept();
                    appendText("Client Connected: " + socket.getInetAddress().getHostAddress() + "\n");

                    ClientHandler clientHandler = new ClientHandler(socket, this);
                    clients.add(clientHandler);
                    new Thread(clientHandler).start();
                }

            } catch (IOException e) {
                appendText("Server Error: " + e.getMessage() + "\n");
            }
        }).start();
    }


    @FXML
    public void onSendAction() {
        try {
            String message = txtMessage.getText().trim();
            if (!message.isEmpty()) {
                broadcast("Server: " + message);
                txtMessage.clear();
            }
        } catch (Exception e) {
            appendText("Error sending message.\n");
        }
    }


    public void broadcast(String message) {
        appendText(message + "\n");
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }


    public void broadcastImage(byte[] imageBytes) {
        for (ClientHandler client : clients) {
            client.sendImage(imageBytes);
        }
    }

    public void removeClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
    }

    private void appendText(String text) {
        Platform.runLater(() -> txtChatArea.appendText(text));
    }
}

class ClientHandler implements Runnable {
    private Socket socket;
    private ServerController serverController;
    private DataInputStream in;
    private DataOutputStream out;
    private String username;

    public ClientHandler(Socket socket, ServerController serverController) {
        this.socket = socket;
        this.serverController = serverController;
    }

    @Override
    public void run() {
        try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());


            this.username = in.readUTF();
            serverController.broadcast(username + " has joined the chat.");


            while (true) {
                String message = in.readUTF();

                if (message.equals("IMAGE")) {

                    int length = in.readInt();
                    byte[] imageBytes = new byte[length];
                    in.readFully(imageBytes);


                    Platform.runLater(() -> {
                        Image image = new Image(new ByteArrayInputStream(imageBytes));
                        serverController.imageView.setImage(image);
                    });


                    serverController.broadcastImage(imageBytes);
                    serverController.broadcast(username + " sent an image.");

                } else {

                    serverController.broadcast(username + ": " + message);
                }
            }
        } catch (IOException e) {

            handleDisconnection();
        } finally {
            closeConnection();
        }
    }


    public void sendMessage(String message) {
        try {
            out.writeUTF(message);
            out.flush();
        } catch (IOException e) {
            System.err.println("Error sending message to " + username + ": " + e.getMessage());
        }
    }


    public void sendImage(byte[] imageBytes) {
        try {
            out.writeUTF("IMAGE");
            out.writeInt(imageBytes.length);
            out.write(imageBytes);
            out.flush();
        } catch (IOException e) {
            System.err.println("Error sending image to " + username + ": " + e.getMessage());
        }
    }

    private void handleDisconnection() {
        if (username == null) {
            username = "A user";
        }
        serverController.broadcast(username + " has left the chat.");
        serverController.removeClient(this);
    }


    private void closeConnection() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}