package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.model.Background;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.Random;

public abstract class EndScreen {

    /**
     * Build a game end screen with title and buttons.
     * @param onRestart navigate to start game menu when clicked
     * @param onExit exit the game
     * @param background the game background
     * @return VBox of the screen
     */
    protected static VBox buildEndScreen(String title,
                                         Runnable onRestart, Runnable onExit,
                                         Background background) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 40px; -fx-text-fill: white;");

        // Apply animations to the title (to be implemented by child classes)
        applyAnimations(titleLabel);

        Button restartBtn = createMenuButton("New game", onRestart);
        Button exitBtn = createMenuButton("Exit", onExit);

        VBox endScreenVbox = new VBox(20, titleLabel, restartBtn, exitBtn);
        endScreenVbox.setAlignment(Pos.CENTER);
        endScreenVbox.setStyle("-fx-background-color: rgba(40, 40, 40, 0.95); -fx-padding: 30px; " +
                "-fx-background-radius: 10px; -fx-border-color: white; " +
                "-fx-border-width: 2px; -fx-border-radius: 10px;");
        endScreenVbox.setMaxHeight((background.getWidth() * ItemsId.SIDE_LENGTH) / 4);
        endScreenVbox.setMaxWidth((background.getWidth() * ItemsId.SIDE_LENGTH));

        VBox vBox = new VBox(endScreenVbox);
        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-background-color: rgba(0,0,0,0.5); -fx-padding: 40px;");
        return vBox;
    }

    /**
     * Apply animations to the title label.
     * To be implemented by child classes.
     * @param titleLabel the label to animate
     */
    protected static void applyAnimations(Label titleLabel){
        // Side-to-side move animation
        TranslateTransition moveAnimation = new TranslateTransition(Duration.seconds(2), titleLabel);
        moveAnimation.setFromX(-50);
        moveAnimation.setToX(50);
        moveAnimation.setAutoReverse(true);
        moveAnimation.setCycleCount(Animation.INDEFINITE);
        moveAnimation.setInterpolator(Interpolator.EASE_BOTH);
        moveAnimation.play();

        // Random spinning animation
        Timeline spinTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            Random random = new Random();
            if (random.nextInt() % 2 == 0) {
                RotateTransition rotate = new RotateTransition(Duration.seconds(1), titleLabel);
                rotate.setByAngle(360);
                rotate.setCycleCount(1);
                rotate.setInterpolator(Interpolator.EASE_BOTH);
                rotate.play();
            }
        }));
        spinTimeline.setCycleCount(Animation.INDEFINITE);
        spinTimeline.play();

    };
        // Default implementation does nothing
        // Child classes will override this method


    /**
     * Create a styled menu button with hover effects.
     * @param text the button text
     * @param action the action to perform when clicked
     * @return the styled button
     */
    protected static Button createMenuButton(String text, Runnable action) {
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
}