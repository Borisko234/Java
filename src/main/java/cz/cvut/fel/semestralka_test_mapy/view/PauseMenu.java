package cz.cvut.fel.semestralka_test_mapy.view;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class PauseMenu {

    private final StackPane menuPane;
    private boolean isVisible = false;

    public PauseMenu(StackPane root, Runnable onResume, Runnable onNewGame,
                     Runnable onSave, Runnable onLoad, Runnable onQuit) {

        Rectangle overlay = new Rectangle();
        overlay.setWidth(root.getWidth());
        overlay.setHeight(root.getHeight());
        overlay.setFill(Color.rgb(0, 0, 0, 0.7));

        Label title = new Label("Game Paused");
        title.setStyle("-fx-font-size: 32px; -fx-text-fill: white; -fx-font-weight: bold;");

        Button resumeBtn = createMenuButton("Resume Game", onResume);
        Button newGameBtn = createMenuButton("New Game", onNewGame);
        Button saveBtn = createMenuButton("Save Game", onSave);
        Button loadBtn = createMenuButton("Load Game", onLoad);
        Button quitBtn = createMenuButton("Quit Game", onQuit);

        VBox menuBox = new VBox(15, title, resumeBtn, newGameBtn, saveBtn, loadBtn, quitBtn);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setStyle("-fx-background-color: rgba(40, 40, 40, 0.95); -fx-padding: 30px; " +
                "-fx-background-radius: 10px; -fx-border-color: white; " +
                "-fx-border-width: 2px; -fx-border-radius: 10px;");
        menuBox.setMaxWidth(root.getWidth() / 2);
        menuBox.setMaxHeight(root.getHeight() / 2);

        menuPane = new StackPane(overlay, menuBox);
        menuPane.setVisible(false);


        root.getChildren().add(menuPane);

        menuPane.toFront();
    }

    private Button createMenuButton(String text, Runnable action) {
        Button button = new Button(text);
        button.setPrefWidth(200);
        button.setPrefHeight(40);
        button.setStyle("-fx-font-size: 16px; -fx-background-color: #3c3f41; " +
                "-fx-text-fill: white; -fx-background-radius: 5px;");

        button.setOnMouseEntered(e ->
                button.setStyle("-fx-font-size: 16px; -fx-background-color: #4e5254; " +
                        "-fx-text-fill: white; -fx-background-radius: 5px;"));

        button.setOnMouseExited(e ->
                button.setStyle("-fx-font-size: 16px; -fx-background-color: #3c3f41; " +
                        "-fx-text-fill: white; -fx-background-radius: 5px;"));

        button.setOnAction(e -> {
            if (action != null) {
                action.run();
            }
        });

        return button;
    }

    /**
     * Show pause menu with a small fadeIn animation
     */
    public void show() {
        menuPane.setVisible(true);
        menuPane.toFront();
        isVisible = true;

        menuPane.setOpacity(1);
        menuPane.setScaleX(0.6);
        menuPane.setScaleY(0.6);

        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(200), menuPane);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        javafx.animation.ScaleTransition scaleIn = new javafx.animation.ScaleTransition(
                javafx.util.Duration.millis(200), menuPane);
        scaleIn.setFromX(0.6);
        scaleIn.setFromY(0.6);
        scaleIn.setToX(1);
        scaleIn.setToY(1);

        javafx.animation.ParallelTransition pt = new javafx.animation.ParallelTransition(fadeIn, scaleIn);
        pt.play();
    }

    public void hide() {
        javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(200), menuPane);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> menuPane.setVisible(false));
        fadeOut.play();
        isVisible = false;
    }

    /**
     * Pausing the game
     * @param timer to stop the gameLoop
     */
    private void pauseGame(AnimationTimer timer) {
        if (timer != null) timer.stop();
        show();
        isVisible = true;
    }

    /**
     * Hiding the pauseMenu and starting gameLoop
     * @param timer to start the gameLoop
     */
    public void resumeGame(AnimationTimer timer) {
        hide();
        isVisible = false;
        if (timer != null) timer.start();
    }

    /**
     * Show and hide the pauseMenu
     * @param timer to start and stop gameLoop
     */
    public void togglePauseMenu(AnimationTimer timer) {
        if (isVisible()) {
            isVisible = false;
            resumeGame(timer);
        } else {
            isVisible = true;
            pauseGame(timer);
        }
    }
    public boolean isVisible() {return isVisible;}
}