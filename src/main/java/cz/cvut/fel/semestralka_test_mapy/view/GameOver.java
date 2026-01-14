package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.model.Background;
import javafx.scene.layout.VBox;

public class GameOver extends EndScreen {
    public static VBox buildGameOver(Runnable onRestart, Runnable onExit, Background background) {
        return buildEndScreen("Game Over",
                onRestart, onExit, background);
    }
}
