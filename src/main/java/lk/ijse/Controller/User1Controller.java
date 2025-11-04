package lk.ijse.Controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.*;
import java.net.Socket;

public class User1Controller {


    public ImageView imageView;
    @FXML
    private TextArea txtChatArea;
    @FXML
    private TextField txtMessage;
    @FXML
    private Button btnSend;

    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    String message="";

    @FXML
    public void initialize() {
        new Thread(() -> {
            try {
                socket = new Socket("localhost",3000);
                txtChatArea.appendText("Connected to Server!\n");

                in = new DataInputStream(socket.getInputStream());
                out = new DataOutputStream(socket.getOutputStream());


                out.writeUTF("User1");
                out.flush();

                while (true){
                    message=in.readUTF();

                    if (message.equals("IMAGE")) {
                        int length=in.readInt();
                        byte[] imageBytes=new byte[length];
                        in.readFully(imageBytes);
                        ByteArrayInputStream bais=
                                new ByteArrayInputStream(imageBytes);
                        Image image=new Image(bais);
                        imageView.setImage(image);
                    } else {
                        txtChatArea.appendText(message + "\n");
                    }
                }
            } catch (IOException e) {
                appendText("Disconnected from server.\n");
            }
        }).start();
    }

    @FXML
    public void onSendAction() {
        try {
            String message = txtMessage.getText().trim();
            if (!message.isEmpty()) {
                out.writeUTF(message);
                out.flush();
                appendText("User1: " + message + "\n");
                txtMessage.clear();
            }
        } catch (IOException e) {
            appendText("Error sending message.\n");
        }
    }

    private void appendText(String text) {
        Platform.runLater(() -> txtChatArea.appendText(text));
    }


}