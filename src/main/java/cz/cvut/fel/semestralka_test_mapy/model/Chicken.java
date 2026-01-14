package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import javafx.geometry.BoundingBox;
import javafx.scene.image.Image;

import java.util.List;

public class Chicken extends GameCharacter {
    private double dx, dy;
    private final double width = 50, height = 50;

    public Chicken(double x, double y, double dx, double dy, double health, Background background) {
        super(x, y, health, background);
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Attack the object that intersects with boundingBox
     * @param target Targer that will take damage
     */
    @Override
    public void tryAttack(GameCharacter target) {
        if (this.boundingBox(0).intersects(target.boundingBox())) {
            target.takeDamage(this.getAttackPower());
            update();
        }
    }

    /**
     * Updates chickens position if it can move to the next position
     * Reverses direction if hits a wall or edge of the map
     */
    public void update() {
        double nextX = x + dx;
        double nextY = y + dy;
        if (!checkCollision(futureX(dx)) || nextX < 0 || nextX + width > background.getWidth() * ItemsId.SIDE_LENGTH) {
            dx *= -1;
        } else {
            x = nextX;
        }
        if (!checkCollision(futureY(dy)) || nextY < 0 || nextY + height > background.getHeight() * ItemsId.SIDE_LENGTH) {
            dy *= -1;
        } else {
            y = nextY;
        }
    }

    /**
     * Follow the players steps
     * @param player to follow
     */
    public void followPlayer(Player player) {
        double dirX = player.getX() - getX();
        double dirY = player.getY() - getY();
        double distance = Math.sqrt(dirX * dirX + dirY * dirY);
        // Dont get closer than this number
        if (distance > 60) {
            dirX /= distance;
            dirY /= distance;

            // set how fast it follows the player
            setDx(dirX * 4);
            setDy(dirY * 4);
        }
        else {
            setDx(0);
            setDy(0);
        }
        update();
    }

    /**
     * Before spawning new chicken on the random spot, check if it's safe.
     * @param chickens List of chickens
     * @param chickenImages List of images for chickens
     */
    public void safeSpawn(List<Chicken> chickens, List<Image> chickenImages) {
        boolean spawned = false;
        while (!spawned) {
            double randX = Math.random() * (background.getWidth() * ItemsId.SIDE_LENGTH - width);
            double randY = Math.random() * (background.getHeight() * ItemsId.SIDE_LENGTH - height);

            int tileX1 = (int) (randX / ItemsId.SIDE_LENGTH);
            int tileY1 = (int) (randY / ItemsId.SIDE_LENGTH);
            int tileX2 = (int) ((randX + width - 1) / ItemsId.SIDE_LENGTH);
            int tileY2 = (int) ((randY + height - 1) / ItemsId.SIDE_LENGTH);

            if (tileX1 >= 0 && tileY1 >= 0 && tileX2 < background.getWidth() && tileY2 < background.getHeight()) {
                if (background.getTilemap()[tileY1][tileX1] != ItemsId.S &&
                        background.getTilemap()[tileY1][tileX2] != ItemsId.S &&
                        background.getTilemap()[tileY2][tileX1] != ItemsId.S &&
                        background.getTilemap()[tileY2][tileX2] != ItemsId.S) {

                    Chicken newChicken = new Chicken(randX, randY, 4, 4, 2, background);
                    chickens.add(newChicken);
                    chickenImages.add(new Image("Chicken.png", newChicken.getWidth(), newChicken.getHeight(), true, true));
                    spawned = true;
                }
            }
        }
    }

    /**
     * Create Bounding box, with optional padding
     * @param padding to create bigger bounding box
     * @return BoundingBox
     */
    public BoundingBox boundingBox(double padding) {return new BoundingBox(x - padding/2, y - padding/2,  width + padding,  height + padding);}

    @Override
    public int getAttackPower() {return 1;}

    public BoundingBox futureX(double dx){return new BoundingBox(x + dx, y, getWidth(), getWidth());}
    public BoundingBox futureY(double dy){return new BoundingBox(x, y + dy, getWidth(), getWidth());}


    public double getDx() {return dx;}
    public void setDx(double dx) {this.dx = dx;}

    public double getDy() {return dy;}
    public void setDy(double dy) {this.dy = dy;}

    public double getWidth() { return width; }
    public double getHeight() { return height; }
}
