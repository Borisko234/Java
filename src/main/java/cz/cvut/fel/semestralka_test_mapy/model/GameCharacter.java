package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import javafx.geometry.BoundingBox;

public abstract class GameCharacter {
    protected double x, y;
    protected double health;
    protected int attackPower;
    protected Background background;

    public GameCharacter(double x, double y, double health, Background background) {
        this.x = x;
        this.y = y;
        this.health = health;
        this.background = background;
    }

    public boolean checkCollision(BoundingBox box) {
        int x1 = (int) (box.getMinX() / ItemsId.SIDE_LENGTH);
        int y1 = (int) (box.getMinY() / ItemsId.SIDE_LENGTH);
        int x2 = (int) ((box.getMaxX() - 1) / ItemsId.SIDE_LENGTH);
        int y2 = (int) ((box.getMaxY() - 1) / ItemsId.SIDE_LENGTH);

        if (x1 < 0 || y1 < 0 || x2 >= background.getWidth() || y2 >= background.getHeight())
            return false;

        for (int y = y1; y <= y2; y++) {
            for (int x = x1; x <= x2; x++) {
                if (background.getTilemap()[y][x] == ItemsId.S)
                    return false;
            }
        }
        return true;
    }

    /**
     * Check if the bounding boxes intersects
     * If they do, the target will take damage
     * @param target to take damage
     */
    public void tryAttack(GameCharacter target) {
        if (this.boundingBox().intersects(target.boundingBox())) {
            target.takeDamage(this.getAttackPower());
        }
    }

    /**
     * Target takes damage
     * @param dmg that will target take
     */
    public void takeDamage(double dmg) {
        this.health -= dmg;
        if (this.health < 0) this.health = 0;
    }

    public BoundingBox boundingBox() {return null;}

    public void setX(double x) {this.x = x;}
    public double getX() {return x;}

    public void setY(double y) {this.y = y;}
    public double getY() {return y;}

    public void setHealth(double health) {this.health = health;}
    public double getHealth() {return health;}
    public int getAttackPower() {return attackPower;}
    public void setAttackPower(int attackPower) { this.attackPower = attackPower; }
}
