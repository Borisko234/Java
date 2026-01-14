package cz.cvut.fel.semestralka_test_mapy.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class HungerDisplay {
    private final Image hungerImg;
    private static final int hungerSize = 25;
    private static final int hungerSpacing = 5;
    private static final double hungerPerImage = 20.0;

    public HungerDisplay() {
        hungerImg = new Image("meat.png", hungerSize, hungerSize, true, true);
    }
    /**
     * Display hunger based on the players hunger.
     *
     * @param gc to display the hunger indicator
     * @param hunger to display correct number of hunger
     * @param maxHunger to calculate correct number of hunger
     */
    public void render(GraphicsContext gc, double hunger, double maxHunger) {
        int totalHunger = (int) Math.ceil(maxHunger / hungerPerImage);

        for (int i = 0; i < totalHunger; i++) {
            double actualHunger = hunger - (i * hungerPerImage);
            int x = 10 + i * (hungerSize + hungerSpacing);
            int y = 25;
            if (actualHunger > hungerPerImage) {
                gc.drawImage(hungerImg, x, y);
            }
            else {
                break;
            }
        }
}
}