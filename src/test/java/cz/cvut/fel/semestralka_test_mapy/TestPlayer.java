package cz.cvut.fel.semestralka_test_mapy;

import cz.cvut.fel.semestralka_test_mapy.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestPlayer {

    private Player player;
    private List<Chicken> chickens;
    private Background background;
    private Inventory inventory;

    @BeforeEach
    public void setUp() {
        background = new Background();
        inventory = new Inventory();
        ItemsId[][] tilemap = new ItemsId[10][10];
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                tilemap[y][x] = ItemsId.G;
            }
        }
        background.getTilemap();
        player = new Player(100, 100, 5, 100, background, 100, 100);
        chickens = new ArrayList<>();
        chickens.add(new Chicken(200, 200, 2, 2, 5, background));
        chickens.add(new Chicken(300, 300, -2, -2, 5, background));
    }
    @Test
    public void testPlayerMovement() {
        assertEquals(100, player.getX());
        assertEquals(100, player.getY());

        player.move(10, 0);
        assertEquals(110, player.getX());
        assertEquals(100, player.getY());
        player.move(0, 10);
        assertEquals(110, player.getX());
        assertEquals(110, player.getY());
    }

    @Test
    public void testPlayerCannotMoveOutsideMap() {
        player.setX(0);
        player.setY(0);
        player.move(-10, 0);
        assertEquals(0, player.getX());
        player.move(0, -10);
        assertEquals(0, player.getY());
    }

    @Test
    public void testPlayerAttackChicken() {
        player.setX(chickens.get(0).getX() - 10);
        player.setY(chickens.get(0).getY());
        player.getInventory().add(ItemsId.PICKAXE);
        player.tryAttack(chickens);
        assertEquals(ItemsId.MEAT, player.getInventory().getSlots()[1].tile);
    }
    @Test
    public void testPlayerBefriendChicken() {
        player.setX(chickens.get(0).getX() - 10);
        player.setY(chickens.get(0).getY());
        player.getInventory().add(ItemsId.MEAT);
        player.tryAttack(chickens);
        assertEquals(chickens.get(0), player.getFollowingChicken());
    }
    @Test
    public void testChickenFollowsPlayer() {
        player.setX(chickens.get(0).getX() - 10);
        player.setY(chickens.get(0).getY());
        player.getInventory().add(ItemsId.MEAT);
        player.tryAttack(chickens);
        double initialX = chickens.get(0).getX();
        double initialY = chickens.get(0).getY();
        player.setX(player.getX() + 100);
        player.setY(player.getY() + 100);
        chickens.get(0).followPlayer(player);
        assertTrue(chickens.get(0).getX() != initialX || chickens.get(0).getY() != initialY);
    }

    @Test
    public void testChickenAttackPlayer() {
        chickens.get(0).setX(player.getX() - 10);
        chickens.get(0).setY(player.getY());
        chickens.get(0).tryAttack(player);
        assertEquals(98, player.getHealth() - chickens.get(0).getAttackPower() );
    }

    @Test
    public void testPlayerChangingMap(){
        player.setX(0);
        player.setY(0);
        player.getInventory().add(ItemsId.PICKAXE);
        background.getTilemap()[0][1] = ItemsId.T;
        assertEquals(ItemsId.T, background.getTilemap()[0][1]);

        for (int i = 0; i < 5; i++) {player.interactWithTile();}
        assertEquals(ItemsId.G, background.getTilemap()[0][1]);
        assertEquals(ItemsId.WOOD, player.getInventory().getSlots()[1].tile);
    }
    @Test
    public void testPlayerHidingInTree() {
        background.getTilemap()[3][3] = ItemsId.T;

        double treeX = 3 * ItemsId.SIDE_LENGTH;
        double treeY = 3 * ItemsId.SIDE_LENGTH;
        player.setX(treeX);
        player.setY(treeY);
        assertFalse(player.isHiding());
        player.hiding();
        assertTrue(player.isHiding());
        player.hiding();
        assertFalse(player.isHiding());

        player.setX(treeX + ItemsId.SIDE_LENGTH);
        player.hiding();
        assertFalse(player.isHiding());
    }

    @Test
    public void testPlayerDrinkWater() {
        background.getTilemap()[2][2] = ItemsId.W;
        player.setThirst(50);
        double waterX = 2 * ItemsId.SIDE_LENGTH;
        double waterY = 2 * ItemsId.SIDE_LENGTH;

        player.setX(waterX);
        player.setY(waterY);
        player.feed();
        assertEquals(60, player.getThirst());
    }

    @Test
    public void testPlayerEatEgg() {
        background.getTilemap()[5][5] = ItemsId.EGG;
        player.setHunger(50);
        double eggX = 5 * ItemsId.SIDE_LENGTH;
        double eggY = 5 * ItemsId.SIDE_LENGTH;
        player.setX(eggX);
        player.setY(eggY);
        player.feed();
        assertEquals(ItemsId.G, background.getTilemap()[5][5]);
        assertEquals(55, player.getHunger());
    }

    @Test
    public void testPlayerInteractWithStone() {
        background.getTilemap()[4][4] = ItemsId.S;
        double stoneX = 4 * ItemsId.SIDE_LENGTH - ItemsId.SIDE_LENGTH;
        double stoneY = 4 * ItemsId.SIDE_LENGTH;

        player.setX(stoneX);
        player.setY(stoneY);
        player.getInventory().add(ItemsId.PICKAXE);
        for (int i = 0; i < 10; i++) {
            player.interactWithTile();
        }
        assertEquals(ItemsId.G, background.getTilemap()[4][4]);
        assertEquals(ItemsId.WOOD, player.getInventory().getSlots()[1].tile);
    }

    @Test
    public void testInventoryEmpty() {
        InventorySlot[] slots = inventory.getSlots();
        for (InventorySlot slot : slots) {
            assertEquals(null, slot);
        }
        inventory.add(ItemsId.PICKAXE);
        assertEquals(ItemsId.PICKAXE, inventory.getSlots()[0].tile);
        inventory.clear();
        for (InventorySlot slot : slots) {
            assertEquals(null, slot);
        }
    }
    @Test
    public void testInventorySwap() {
        InventorySlot[] slots = inventory.getSlots();
        inventory.add(ItemsId.PICKAXE);
        inventory.add(ItemsId.WOOD);
        assertEquals(ItemsId.PICKAXE, inventory.getSlots()[0].tile);
        assertEquals(ItemsId.WOOD, inventory.getSlots()[1].tile);
        inventory.swap(0, 1);
        assertEquals(ItemsId.WOOD, inventory.getSlots()[0].tile);
        assertEquals(ItemsId.PICKAXE, inventory.getSlots()[1].tile);
        inventory.swap(1, 2);
        assertEquals(null, inventory.getSlots()[1]);
        assertEquals(ItemsId.PICKAXE, inventory.getSlots()[2].tile);
    }
    @Test
    public void testInventoryMultipleItems() {
        inventory.add(ItemsId.PICKAXE);
        assertEquals(ItemsId.PICKAXE, inventory.getSlots()[0].tile);
        assertEquals(1, inventory.getSlots()[0].count);
        inventory.add(ItemsId.PICKAXE);
        assertEquals(2, inventory.getSlots()[0].count);
    }
}

