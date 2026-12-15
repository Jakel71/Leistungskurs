package blatt42.insider;

import java.io.IOException;

public class MainServer {
    public static void main(String[] args) throws IOException {
        InsiderServer is = new InsiderServer();
        is.start();
    }
}
