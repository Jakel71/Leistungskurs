package blatt41.A03;

import blatt41.aufgabe01.MessageHandler;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class RegisterClient {

    int port;
    String zielAdresse;

    public RegisterClient(int port, String zielAdresse) {
        this.port = port;
        this.zielAdresse = zielAdresse;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public void setZielAdresse(String zielAdresse) {
        this.zielAdresse = zielAdresse;
    }

    public void connect() throws IOException {
        Socket socket = new Socket(zielAdresse, port);

        communicate(socket);
    }

    public void communicate(Socket client) throws IOException {

        MessageHandler mh = new MessageHandler(client);
        String[] received = mh.receiveMessage();
        mh.checkProtocol(received,"WEL");
        Scanner sc = new Scanner(System.in);

        int action =0;

        while(true) {
            int lastAction = action;

            System.out.println("Was möchten sie machen?\n1\tRegistieren\n2\tEinloggen\n3\tBeenden");
            if(received[0].equals("ACC") && lastAction==2) {
                System.out.println("4\tNeue Wilkomensnachricht");
            }

            System.out.println("Bitte geben sie die Zahl der gewünschten Aktion ein:\n");
            action = sc.nextInt();
            sc.nextLine();

            switch(action) {
                case 1:
                    mh.sendMessage("REG", "");
                    while (true) {
                        System.out.print("Bitte geben sie ihren gewünschten Benutzernamen ein: ");
                        String username = sc.nextLine();
                        System.out.println();
                        mh.sendMessage("NAM", username);

                        if (mh.receiveMessage()[0].equals("ACC")) {
                            break;
                        }
                        System.out.println("Benutzername bereits vergeben, bitte wählen sie einen anderen.");
                    }
                    while (true) {
                        System.out.println("Bitte geben sie ihr gewünschtes Passwort ein, mindestens 4 Zeichen, eine Zahl und einen Buchstaben: ");
                        String password = sc.nextLine();
                        if (password.length() >= 4) {
                            if (password.chars().anyMatch(Character::isDigit)) {
                                if (password.chars().anyMatch(Character::isLetter)) {
                                    mh.sendMessage("PWD", password);
                                    if (mh.receiveMessage()[0].equals("ACC")) {
                                        received = mh.receiveMessage();
                                        if (received[0].equals("OK")) {
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                        System.out.println();
                    }
                    break;
                case 2:
                    mh.sendMessage("LOG", "");

                    System.out.print("Bitte geben sie ihren Benutzernamen ein: ");
                    String username = sc.nextLine();
                    mh.sendMessage("NAM", username);
                    System.out.print("Bitte geben sie ihren Passwort ein: ");
                    String password = sc.nextLine();
                    mh.sendMessage("PWD", password);
                    received = mh.receiveMessage();

                    break;
                case 3:
                    mh.sendMessage("OFF","bye bye");
                    mh.receiveMessage();

                    System.out.println("Kommunikation erfolgreich beendet.");

                    sc.close();
                    client.close();
                    return;
                case 4:
                    if(lastAction==2 && received[0].equals("ACC")) {
                        System.out.print("Bitte geben sie die neue Wilkommensnachricht ein: ");
                        String welcomeMessage = sc.nextLine();
                        mh.sendMessage("ANC", welcomeMessage);
                    }
            }
        }
//

    }
}
