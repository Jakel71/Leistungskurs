package blatt42.createGame;

import blatt41.aufgabe01.MessageHandler;

import java.io.IOException;
import java.net.*;

public class Game {
    final int serverport = 1221;
    final int lobbyport = 1112;
    private String username;
    private String IP;
    Socket serverConnection;
    private MessageHandler mh;
    private int playerCount;


    public Game(String username,String ipServer) throws IOException {
        this.username = username;
        this.IP = InetAddress.getLocalHost().getHostAddress();
        this.serverConnection = new Socket(ipServer, serverport);
        this.mh  = new MessageHandler(serverConnection);
        this.playerCount = 1;
    }

    public String getUsername() {
        return username;
    }

    public String getIP() {
        return IP;
    }


    public void createGame() throws IOException {
        mh.sendMessage("USR", username);

        String[] response = mh.receiveMessage();
        if(!response[0].equals("ACK")){
            System.out.println("Error creating game: " + response[1]);
            this.fin();
            return;
        }

        System.out.println("Game created successfully with name: " + username);
        this.startHost();

    }

    public void startHost() throws IOException {
        ServerSocket serverSocket = new ServerSocket(lobbyport);
        while (true) {
            Socket client = serverSocket.accept();
            this.playerCount++;
            this.updatePlayerCount();
            Thread t = new Thread(new Runnable() {
                private Socket client;
                private MessageHandler mhl = new MessageHandler(client);
                private String username;

                private void communicate() {
                    try {
                        mh.sendMessage("ACK", "You are in the lobby!");

                        while (true) {
                            String[] received = mh.receiveMessage();
                            switch (received[0]) {
                                case "EXT":
                                    mh.sendMessage("EXT", "You are gone.");
                                    this.client.close();
                                    playerCount--;
                                    updatePlayerCount();
                                    return;
                                case "STR":
                                    if (client.getInetAddress().equals(serverSocket.getInetAddress())) {
                                        startGame();
                                        mh.sendMessage("ACK", "Game is starting!");
                                    } else {
                                        mh.sendMessage("NACK", "You are not the host!");
                                    }
                                    break;
                                case "USR":
                                    this.username = received[1];
                                    mh.sendMessage("ACK", "");
                                    break;
                            }
                        }
                    } catch (IOException e) {
                        e.getMessage();
                    }
                }

                @Override
                public void run() {
                    this.communicate();
                }
            });
            t.start();
        }
    }


    public void closeLobby() throws IOException {
        mh.sendMessage("EXT", username);
        String[] response = mh.receiveMessage();
        if(!response[0].equals("ACK")){
            System.out.println("Error closing lobby: " + response[1]);
            this.fin();
            return;
        }
    }

    public void requestList() {
            refresh(serverConnection);
    }

    public void refresh(Socket socket) {
        try {

            mh.sendMessage("REQ", "");

            String[] received = mh.receiveMessage();

            mh.checkProtocol(received, "SER");

            if (received[1].equals("")) {
                System.out.println("Keine Spiele vorhanden...");

            } else {

                String[] gamesListe = received[1].split(";"); //ip,spielname

                System.out.println("Alle verfügbaren Spiele: ");

                for (int i = 0; i < gamesListe.length; i++) {
                    String[] arr = gamesListe[i].split(",");
                    System.out.println(i + 1 + ": " + arr[1] + " on " + arr[0]);
                }
            }
            //TODO: möglichkeit des joinens einbauen + client Comm zu host
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public void fin() throws IOException {
        mh.sendMessage("FIN", "");
        mh.receiveMessage();
        serverConnection.close();
    }
    public void updatePlayerCount() throws IOException {
        mh.sendMessage("PCU",String.valueOf(this.playerCount));
    }

    public void startGame() throws IOException {
        if(playerCount >= 3 && playerCount <= 8) {
            mh.sendMessage("STR", username);
        } else {
            System.out.println("Error: Start nicht gueltig, Spielerzahl unzureichend.");
        }
    }
}
