package blatt42.createGame;

import blatt41.aufgabe01.MessageHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class GameHost extends Thread{
    final private int port;
    private Socket client;
    final private ServerSocket serverSocket;
    private MessageHandler mh;
    private String username;

    public GameHost(int port) throws IOException {
        this.port = port;
        this.serverSocket = new ServerSocket(this.port);
    }

    private void connect(){
        try {
            this.client = serverSocket.accept();
            this.mh = new MessageHandler(this.client);
        }catch (IOException e){
            e.getMessage();
        }
        try {
            new GameHost(port).start();
        } catch (IOException e) {
            e.getMessage();
        }
    }

    private void communicate() {
        try {
            mh.sendMessage("ACK", "You are in the lobby!");

            while (true) {
                String[] received = mh.receiveMessage();
                switch (received[0]) {
                    case "EXT":
                        mh.sendMessage("EXT", "You are gone.");
                        this.client.close();
                        this.serverSocket.close();
                        return;
                    case "STR":
                        if(client.getInetAddress().equals(serverSocket.getInetAddress())){
                            mh.sendMessage("ACK", "Game is starting!");
                        } else {
                            mh.sendMessage("NACK", "You are not the host!");
                        }
                        break;
                    case "USR":
                        username=received[1];
                        mh.sendMessage("ACK","");
                        break;
                }
            }
        } catch (IOException e) {
            e.getMessage();
        }
    }

    public void run(){
        this.connect();
        this.communicate();
    }

}
