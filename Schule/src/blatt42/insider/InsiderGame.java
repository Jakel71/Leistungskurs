package blatt42.insider;

import java.util.ArrayList;

public interface InsiderGame {
    public ArrayList<String> getGames();
    public void createGame(String username);
    public ArrayList<String> getUsers(String gameAddress);



}
