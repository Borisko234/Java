package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.model.Background;
import javafx.scene.layout.VBox;

public class WinScreen extends EndScreen {

    /**
     * Build win screen with buttons.
     * @param onRestart navigate to start game menu when clicked
     * @param onExit exit the game
     * @return VBox of the screen
     */
    public static VBox buildWinScreen(Runnable onRestart, Runnable onExit, Background background) {
        return buildEndScreen("🏆 You won! 🏆",
                onRestart, onExit, background);
    }

    /**
     * Apply win-specific animations to the title.
     * @param titleLabel the label to animate
     */
//    @Override
//    protected void applyAnimations(Label titleLabel) {
//        // Side-to-side move animation
//        TranslateTransition moveAnimation = new TranslateTransition(Duration.seconds(2), titleLabel);
//        moveAnimation.setFromX(-50);
//        moveAnimation.setToX(50);
//        moveAnimation.setAutoReverse(true);
//        moveAnimation.setCycleCount(Animation.INDEFINITE);
//        moveAnimation.setInterpolator(Interpolator.EASE_BOTH);
//        moveAnimation.play();
//
//        // Random spinning animation
//        Timeline spinTimeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
//            Random random = new Random();
//            if (random.nextInt() % 2 == 0) {
//                RotateTransition rotate = new RotateTransition(Duration.seconds(1), titleLabel);
//                rotate.setByAngle(360);
//                rotate.setCycleCount(1);
//                rotate.setInterpolator(Interpolator.EASE_BOTH);
//                rotate.play();
//            }
//        }));
//        spinTimeline.setCycleCount(Animation.INDEFINITE);
//        spinTimeline.play();
//    }
}

