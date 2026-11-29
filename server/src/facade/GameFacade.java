public interface GameFacade {
    GameState startGame(String playerName, String mazeId, Level level, Long seed);
    GameState move(String gameId, Direction direction);
    GameState getGame(String gameId);
    Hud getHud(String gameId);
    GameState restart(String gameId);
    void deleteGame(String gameId);
    List<MazeInfo> listMazes();
}