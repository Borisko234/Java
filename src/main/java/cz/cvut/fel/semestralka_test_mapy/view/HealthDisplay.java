package cz.cvut.fel.semestralka_test_mapy.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class HealthDisplay {
    private final Image fullHeart;
    private final Image halfHeart;
    private final Image emptyHeart;
    private static final int heartImgSize = 25;
    private static final int heartSpacing = 5;
    private static final double healthPerHeart = 20.0;

    public HealthDisplay() {
        fullHeart = new Image("fullHeart.png", heartImgSize, heartImgSize, true, true);
        halfHeart = new Image("halfHeart.png", heartImgSize, heartImgSize, true, true);
        emptyHeart = new Image("emptyHeart.png", heartImgSize, heartImgSize, true, true);
    }

    /**
     * Display hearts based on the players health.
     *
     * @param gc to display the hearts
     * @param health to display correct number of hearts
     * @param maxHealth to calculate correct number of hearts
     */
    public void render(GraphicsContext gc, double health, double maxHealth) {
        int totalHearts = (int) Math.ceil(maxHealth / healthPerHeart);

        for (int i = 0; i < totalHearts; i++) {
            double heartHealth = health - (i * healthPerHeart);
            int x = 10 + i * (heartImgSize + heartSpacing);
            int y = 10;

            if (heartHealth >= healthPerHeart) {
                gc.drawImage(fullHeart, x, y);
            } else if (heartHealth > 0) {
                gc.drawImage(halfHeart, x, y);
            } else {
                gc.drawImage(emptyHeart, x, y);
            }
        }
    }
}