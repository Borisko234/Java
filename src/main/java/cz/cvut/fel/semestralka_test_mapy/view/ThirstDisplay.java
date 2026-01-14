package cz.cvut.fel.semestralka_test_mapy.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class ThirstDisplay {
    private final Image thirstImg;
    private static final int thirstImgSize = 25;
    private static final int thirstSpacing = 5;
    private static final double thirstPerImage = 20.0;

    public ThirstDisplay() {
        thirstImg = new Image("dropOfWater.png", thirstImgSize, thirstImgSize, true, true);
    }
    /**
     * Display water based on the players thirst.
     *
     * @param gc to display the water indicator
     * @param hunger to display correct number of water drops
     * @param maxHunger to calculate correct number of drops
     */
    public void render(GraphicsContext gc, double hunger, double maxHunger) {
        int totalHunger = (int) Math.ceil(maxHunger / thirstPerImage);
        for (int i = 0; i < totalHunger; i++) {
            double actualHunger = hunger - (i * thirstPerImage);
            int x = 10 + i * (thirstImgSize + thirstSpacing);
            int y = 45;
            if (actualHunger > thirstPerImage) {
                gc.drawImage(thirstImg, x, y);
            }
            else {
                break;
            }
        }
    }
}
