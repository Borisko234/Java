package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.view.Main;
import javafx.animation.AnimationTimer;
import javafx.geometry.BoundingBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.List;
import java.util.logging.Logger;


public class Player extends GameCharacter{
    private double speed;
    private Inventory inventory = new Inventory();
    private int hunger;
    private int thirst;
    private Chicken followingChicken;
    private boolean isHiding = false;
    private int rockHitDamage = 0, treeHitDamage = 0;

    private final static Logger logger = Logger.getLogger(Player.class.getName());

    public Player(double x, double y, double speed, double health, Background background, int hunger, int thirst) {
        super(x, y, health, background);
        this.speed = speed;
        this.hunger = hunger;
        this.thirst = thirst;
    }

    /**
     * Check all tiles around the player and based on their type, they can be added to inventory.
     */
    public void interactWithTile() {
        int centerX = (int) ((boundingBox().getMinX() + boundingBox().getWidth() / 2) / ItemsId.SIDE_LENGTH);
        int centerY = (int) ((boundingBox().getMinY() + boundingBox().getHeight() / 2) / ItemsId.SIDE_LENGTH);
        int damage = getAttackPower();
        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};

        for (int[] d : dirs) {
            int tx = centerX + d[0];
            int ty = centerY + d[1];

            if (tx >= 0 && ty >= 0 && tx < background.getWidth() && ty < background.getHeight()) {
                ItemsId tile = background.getTilemap()[ty][tx];
                if (tile == ItemsId.S) {
                    rockHitDamage += damage;
                    if(rockHitDamage >= 50) {
                        background.getTilemap()[ty][tx] = ItemsId.G;
                        inventory.add(tile);
                        rockHitDamage = 0;
                    }
                    break;
                }
                if (tile == ItemsId.T) {
                    treeHitDamage += damage;
                    if(treeHitDamage >= 50) {
                        background.getTilemap()[ty][tx] = ItemsId.G;
                        inventory.add(ItemsId.WOOD);
                        treeHitDamage = 0;
                    }
                    break;
                }
            }
        }
    }

    /**
     * Move to next position.
     * @param dx
     * @param dy
     */
    public void move(double dx, double dy) {
        double nextX = x + dx;
        double nextY = y + dy;
        if (nextX >= 0 && nextX + getPlayerWidth() <= background.getWidth() * ItemsId.SIDE_LENGTH) {
            x = nextX;
        }
        if (nextY >= 0 && nextY + getPlayerHeight() <= background.getHeight() * ItemsId.SIDE_LENGTH) {
            y = nextY;
        }
    }
    /**
     * Get the attack power and attack chicken.
     * If the player is friendly, the chicken will be set to following chicken, otherwise kill her.
     *
     * @param chickens List of chickens
     */
    public void tryAttack(List<Chicken> chickens) {
        for (int i = 0; i < chickens.size(); i++) {
            Chicken chicken = chickens.get(i);
            if (chicken.getHealth() > 0 && boundingBox().intersects(chicken.boundingBox(20))) {
                if (isFriendly()) {
                    if(getFollowingChicken() != null) {
                        break;
                    }
                        getInventory().getSlots()[0].count -= 1;
                    if (getInventory().getSlots()[0].count <= 0) {
                        getInventory().getSlots()[0] = null;
                    }
                    setFollowingChicken(chicken);
                }
                else {
                    int attackPower = getAttackPower();
                    chicken.takeDamage(attackPower);
                    logger.info("Attacked chicken");
                    if (chicken.getHealth() <= 0) {
                        logger.info("chicken killed");
                        if(chicken == getFollowingChicken()) {
                            setFollowingChicken(null);
                        }
                        getInventory().add(ItemsId.MEAT);
                    }
                }
                break;
            }
        }
    }

    /**
     * Getting attack power based on the first item in the inventory
     *
     * @return int attack power
     */
    @Override
    public int getAttackPower() {
        int damage = 1;
        InventorySlot[] slots = inventory.getSlots();
        if (slots[0] != null) {
            ItemsId item = slots[0].tile;
            switch (item) {
                case MEAT: damage -= 5; break;
                case S: damage += 2; break;
                case SHARP_ROCK: damage += 6; break;
                case PICKAXE: damage += 10; break;
            }
        }
        return damage;
    }

    /**
     * Method to feed the player.
     * If the first slot in inventory is meat, he will eat it.
     * If he is standing on a water, he will drink it.
     */
    public void feed() {
        if(thirst < Main.maxThirst || hunger < Main.maxHunger) {
            if (isFriendly()) {
                hunger = Math.min(hunger + 10, Main.maxHunger);
                getInventory().getSlots()[0].count -= 1;
                if (getInventory().getSlots()[0].count <= 0) {
                    getInventory().getSlots()[0] = null;
                }
            }
            ItemsId currentTile = getTile();
            if (currentTile == ItemsId.W) {
                thirst = Math.min(thirst + 10, Main.maxThirst);
            }
            if (currentTile == ItemsId.EGG) {
                replaceCurrentTile(ItemsId.G);
                hunger = Math.min(hunger + 5, Main.maxHunger);
            }
        }
    }

    /**
     * If the player is standing on T tile, set isHiding to true
     */
    public void hide(){
        ItemsId currentTile = getTile();
        if(currentTile == ItemsId.T){
            isHiding = true;
        }
        else {
            isHiding = false;
        }
    }
    public void show() {isHiding = false;}

    /**
     * Show player if he is hiding, hide if is not hiding
     */
    public void hiding() {
        if (isHiding) {
            show();
        } else {
            hide();
        }
    }

    /**
     * heal player if he has fire on first slot in inventory
     * @return true if healing
     */
    public boolean heal(){
        InventorySlot[] slots = getInventory().getSlots();
        if (slots != null && slots.length > 0 && slots[0] != null && slots[0].tile == ItemsId.FIRE) {
            return true;
        }
        return false;
    }

    /**
     * Slow down when going through water
     * @return current speed
     */
    public double getCurrentSpeed() {
        ItemsId currentTile = getTile();
        return currentTile == ItemsId.W ? speed / 3 : speed;
    }
    public double getBaseSpeed() {return speed;}
    /**
     * Check if players attack power is less than 0
     * @return true if the attack power is less then 0
     */
    public boolean isFriendly(){return getAttackPower() <= 0;}

    /**
     * @return ItemsId, the tile, where the player is standing.
     */
    private ItemsId getTile(){
        int tileX = (int) ((x + getPlayerWidth() / 2) / ItemsId.SIDE_LENGTH);
        int tileY = (int) ((y + getPlayerHeight() / 2) / ItemsId.SIDE_LENGTH);
        return background.getTilemap()[tileY][tileX];
    }
    private void replaceCurrentTile(ItemsId newTile) {
        int tileX = (int) ((x + getPlayerWidth() / 2) / ItemsId.SIDE_LENGTH);
        int tileY = (int) ((y + getPlayerHeight() / 2) / ItemsId.SIDE_LENGTH);
        background.getTilemap()[tileY][tileX] = newTile;
    }

    public void setFollowingChicken(Chicken chicken) {this.followingChicken = chicken;}
    public Chicken getFollowingChicken() {return followingChicken;}

    public BoundingBox futureX(double dx){return new BoundingBox(x + dx, y, getPlayerWidth(), getPlayerWidth());}
    public BoundingBox futureY(double dy){return new BoundingBox(x, y + dy, getPlayerWidth(), getPlayerWidth());}
    public BoundingBox boundingBox() {return new BoundingBox(x, y, getPlayerWidth(), getPlayerHeight());}

    public Inventory getInventory() {return inventory;}
    public double getPlayerWidth() {return 50;}
    public double getPlayerHeight() {return 50;}

    public double getSpeed() {return getCurrentSpeed();}
    public void setSpeed(double speed) {this.speed = speed;}

    public int getHunger() {return hunger;}
    public void setHunger(int hunger) {this.hunger = hunger;}

    public int getThirst() {return thirst;}
    public void setThirst(int thirst) {this.thirst = thirst;}

    public boolean isHiding() {return isHiding;}
    public void setHiding(boolean hiding) {isHiding = hiding;}
}