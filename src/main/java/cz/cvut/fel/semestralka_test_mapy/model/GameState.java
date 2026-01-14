package cz.cvut.fel.semestralka_test_mapy.model;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    // Player state
    private double playerX;
    private double playerY;
    private double playerHealth;
    private int playerHunger;
    private int playerThirst;
    private double playerSpeed;

    //Current level
    private int currentLevel;
    private int timeOfLevel;
    private int numberOfChickens;

    // Inventory state
    private List<String> inventoryItems = new ArrayList<>();
    private int selectedSlot;

    // Map state
    private List<List<String>> tilemap = new ArrayList<>();

    public double getPlayerX() { return playerX; }
    public void setPlayerX(double playerX) { this.playerX = playerX; }

    public double getPlayerY() { return playerY; }
    public void setPlayerY(double playerY) { this.playerY = playerY; }

    public double getPlayerHealth() { return playerHealth; }
    public void setPlayerHealth(double playerHealth) { this.playerHealth = playerHealth; }

    public int getPlayerHunger() { return playerHunger; }
    public void setPlayerHunger(int playerHunger) { this.playerHunger = playerHunger; }

    public int getPlayerThirst() { return playerThirst; }
    public void setPlayerThirst(int playerThirst) { this.playerThirst = playerThirst; }

    public double getPlayerSpeed() { return playerSpeed; }
    public void setPlayerSpeed(double playerSpeed) { this.playerSpeed = playerSpeed; }

    public List<String> getInventoryItems() { return inventoryItems; }
    public void setInventoryItems(List<String> inventoryItems) { this.inventoryItems = inventoryItems; }

    public int getSelectedSlot() { return selectedSlot; }
    public void setSelectedSlot(int selectedSlot) { this.selectedSlot = selectedSlot; }

    public List<List<String>> getTilemap() { return tilemap; }
    public void setTilemap(List<List<String>> tilemap) { this.tilemap = tilemap; }

    public int getCurrentLevel() {return currentLevel;}
    public void setCurrentLevel(int currentLevel) {this.currentLevel = currentLevel;}

    public int getTimeOfLevel() {return timeOfLevel;}
    public void setTimeOfLevel(int timeOfLevel) {this.timeOfLevel = timeOfLevel;}

    public int getNumberOfChickens() {return numberOfChickens;}
    public void setNumberOfChickens(int numberOfChickens) {this.numberOfChickens = numberOfChickens;}
}