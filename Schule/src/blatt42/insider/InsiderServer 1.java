package blatt42.insider;

import blatt41.aufgabe01.MessageHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class InsiderServer {
    private ArrayList<String> activeLobbies;
    private ArrayList<Character> joinedPlayers;

    public final int PORT = 1221;

    public InsiderServer() {
        activeLobbies = new ArrayList<>();
        joinedPlayers = new ArrayList<>();
    }

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        while (true) {
            Socket client = serverSocket.accept();
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        communicate(client);
                    } catch (IOException e) {
                        System.out.println(e.getStackTrace());
                    }
                }
            });
            t.start();
        }
    }

    public boolean updatePlayerCount(char newPC, String ip) {
        for (String i : activeLobbies) {
            if (i.contains(ip)) {
                joinedPlayers.set(activeLobbies.indexOf(i), newPC);
                return true;
            }
        }
        return false;
    }

    public void communicate(Socket client) throws IOException {
        MessageHandler mh = new MessageHandler(client);
        boolean active = true;
        while (active) {
            String[] arr = mh.receiveMessage();
            String ip = client.getInetAddress().getHostAddress();
            switch(arr[0]) {
                case "USR": // create new lobby
                    String str = ip + "," + arr[1] + ";";
                    if (activeLobbies.contains(str)) {
                        mh.sendMessage("NACK", "Lobby already exists");
                        break;
                    } else {
                        activeLobbies.add(str);
                        joinedPlayers.add('1');
                        mh.sendMessage("ACK", "");
                    }
                    break;
                case "REQ": // get active lobbies
                    StringBuilder builder = new StringBuilder();
                    for (String s : activeLobbies) {
                        builder.append(s);
                    }
                    mh.sendMessage("SER", builder.toString());
                    break;
                case "FIN": // finish communication
                    mh.sendMessage("FIN", "");
                    client.close();
                    active = false;
                    break;
                case "ACK": // thx
                    mh.sendMessage("ACK", "THX");
                    break;
                case "EXT": // close active lobby
                    if (activeLobbies.remove(ip + "," + arr[1] + ";")) {
                        mh.sendMessage("ACK", "");
                    } else {
                        mh.sendMessage("NACK", "Lobby doesn't exist");
                    }
                    break;
                case "PCU": // update player count (msg = Anz Spieler, host-side überprüft)
                    char newPC = arr[1].charAt(0);
                    if (updatePlayerCount(newPC, client.getInetAddress().getHostAddress())) {
                        mh.sendMessage("ACK", arr[1]);
                    }
                    else {
                        mh.sendMessage("NACK", "Lobby doesn't exist");
                    }

                    break;
                case "STR": // start game (msg = username)
                    joinedPlayers.remove(activeLobbies.indexOf(ip +  "," + arr[1] + ";"));
                    activeLobbies.remove(ip +  "," + arr[1] + ";");
                    break;
            }
        }
    }

}
