package blatt42.createGame;

import java.io.IOException;

public class main {
    public static void main(String[] args) throws IOException {
        for (int i = 0; i < 100; i++) {

            Game game = new Game("Jan" + i, "10.8.48.87");
            game.createGame();
            if(!game.serverConnection.isClosed()) {
                game.requestList();
                game.fin();
            }
        }
    }
}
