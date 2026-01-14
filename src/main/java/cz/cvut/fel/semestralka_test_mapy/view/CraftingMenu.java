package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.model.CraftingPattern;
import cz.cvut.fel.semestralka_test_mapy.model.CraftingResult;
import cz.cvut.fel.semestralka_test_mapy.model.Inventory;
import cz.cvut.fel.semestralka_test_mapy.model.InventorySlot;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Map;

public class CraftingMenu {
    private final Map<ItemsId, javafx.scene.image.Image> tileImages;
    private final double slotSize = 50;
    private final double padding = 5;

    private final InventoryRender inventoryRender;

    private final ItemsId[][] craftingGrid = new ItemsId[3][3];
    private CraftingResult craftingResult = null;

    private boolean visible = false;
    private double menuX = 0, menuY = 0;
    private double resultX = 0, resultY = 0;

    private int selectedGridRow = -1;
    private int selectedGridCol = -1;
    private boolean hasSelectedGridItem = false;

    public CraftingMenu(Map<ItemsId, javafx.scene.image.Image> tileImages, InventoryRender inventoryRender) {
        this.tileImages = tileImages;
        this.inventoryRender = inventoryRender;
    }

    public void render(GraphicsContext gc, Inventory inventory, double screenWidth, double screenHeight) {
        if (!visible) return;

        calculatePositions(screenWidth, screenHeight);

        drawBackground(gc, screenWidth, screenHeight);

        drawCraftingGrid(gc);

        drawResultSlot(gc);

        inventoryRender.render(gc, inventory, screenHeight);

        drawInstructions(gc, screenWidth, screenHeight);
    }

    private void calculatePositions(double screenWidth, double screenHeight) {
        double gridWidth = slotSize * 3 + padding * 2;
        double gridHeight = slotSize * 3 + padding * 2;

        menuX = (screenWidth - gridWidth) / 2;
        menuY = (screenHeight - gridHeight) / 2 - 50;

        resultX = menuX + gridWidth + padding * 2;
        resultY = menuY + gridHeight / 2 - slotSize / 2;
    }

    private void drawBackground(GraphicsContext gc, double screenWidth, double screenHeight) {
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(0, 0, screenWidth, screenHeight);

        double gridWidth = slotSize * 3 + padding * 2;
        double gridHeight = slotSize * 3 + padding * 2;
        gc.setFill(Color.rgb(70, 70, 70, 0.9));
        gc.fillRect(menuX - padding, menuY - padding, gridWidth + padding * 2, gridHeight + padding * 2);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        gc.fillText("Crafting", menuX, menuY - 10);
    }

    private void drawCraftingGrid(GraphicsContext gc) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                double slotX = menuX + col * (slotSize + padding);
                double slotY = menuY + row * (slotSize + padding);

                if (row == selectedGridRow && col == selectedGridCol) {
                    gc.setFill(Color.rgb(120, 180, 120, 0.7));
                } else {
                    gc.setFill(Color.rgb(50, 50, 50, 0.7));
                }
                gc.fillRect(slotX, slotY, slotSize, slotSize);

                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1);
                gc.strokeRect(slotX, slotY, slotSize, slotSize);

                if (craftingGrid[row][col] != null) {
                    drawItem(gc, craftingGrid[row][col], 1, slotX, slotY);
                }
            }
        }
    }

    private void drawResultSlot(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        double arrowX = menuX + (slotSize * 3 + padding * 2) + padding;
        double arrowY = menuY + (slotSize * 3 + padding * 2) / 2 - 10;
        gc.fillText("→", arrowX, arrowY + 10);

        gc.setFill(Color.rgb(50, 50, 50, 0.7));
        gc.fillRect(resultX, resultY, slotSize, slotSize);

        gc.setStroke(Color.GOLD);
        gc.setLineWidth(2);
        gc.strokeRect(resultX, resultY, slotSize, slotSize);

        if (craftingResult != null) {
            drawItem(gc, craftingResult.item(), craftingResult.count(), resultX, resultY);
        }
    }

    private void drawItem(GraphicsContext gc, ItemsId tile, int count, double x, double y) {
        gc.drawImage(tileImages.get(tile), x + 5, y + 5, slotSize - 10, slotSize - 10);

        if (count > 1) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            gc.fillText(String.valueOf(count), x + slotSize - 15, y + slotSize - 5);
        }
    }

    private void drawInstructions(GraphicsContext gc, double screenWidth, double screenHeight) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 14));
        gc.fillText("Select an item from inventory, then click on crafting grid to place",
                (screenWidth - 450) / 2, screenHeight - 120);
        gc.fillText("Right-click on crafting grid to return item to inventory",
                (screenWidth - 350) / 2, screenHeight - 100);
    }

    /**
     * Handles mouse press
     * @param event mouse press
     * @param inventory Inventory to display at the bottom of the screen
     * @return true if the click was interesting
     */
    public boolean handleMousePressed(MouseEvent event, Inventory inventory) {
        if (!visible) return false;
        double mouseX = event.getX();
        double mouseY = event.getY();

        if (hasSelectedGridItem && handleMoveSelectedGridItem(mouseX, mouseY, inventory)) {return true;}
        if (isCraftingGridClicked(mouseX, mouseY, inventory, event.isSecondaryButtonDown())) {return true;}
        if (isResultSlotClicked(mouseX, mouseY, inventory)) {return true;}
        if (inventoryRender.handleMousePressed(event, inventory) && inventoryRender.hasSelectedItem()) {return true;}
        return false;
    }

    /**
     * If the player right-clicked on the item on crafting grid, add it to inventory.
     *
     * @param event
     * @param inventory
     * @return true if clicked
     */
    public boolean handleRightClick(MouseEvent event, Inventory inventory) {
        if (!visible) return false;
        double mouseX = event.getX();
        double mouseY = event.getY();

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                double slotX = menuX + col * (slotSize + padding);
                double slotY = menuY + row * (slotSize + padding);

                if (mouseX >= slotX && mouseX <= slotX + slotSize &&
                        mouseY >= slotY && mouseY <= slotY + slotSize) {
                    if (craftingGrid[row][col] != null) {
                        inventory.add(craftingGrid[row][col]);
                        craftingGrid[row][col] = null;
                        updateCraftingResult();
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isCraftingGridClicked(double mouseX, double mouseY, Inventory inventory, boolean isRightClick) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                double slotX = menuX + col * (slotSize + padding);
                double slotY = menuY + row * (slotSize + padding);

                if (mouseX >= slotX && mouseX <= slotX + slotSize &&
                    mouseY >= slotY && mouseY <= slotY + slotSize) {
                    // handle adding item from inventory to crafting grid
                        if (inventoryRender.hasSelectedItem()) {
                            int selectedSlot = inventoryRender.getSelectedItemIndex();
                            InventorySlot[] slots = inventory.getSlots();

                            if (selectedSlot >= 0 && selectedSlot < slots.length && slots[selectedSlot] != null) {
                                craftingGrid[row][col] = slots[selectedSlot].tile;
                                slots[selectedSlot].count--;
                                if (slots[selectedSlot].count <= 0) {
                                    slots[selectedSlot] = null;
                                }
                                inventoryRender.clearSelection();

                                updateCraftingResult();
                                return true;
                            }
                        // handle clicking on crafting grid, selecting something
                        } else if (craftingGrid[row][col] != null) {
                            selectedGridRow = row;
                            selectedGridCol = col;
                            hasSelectedGridItem = true;
                            return true;
                        }
                    return true;
                }
            }
        }

        //return to the inventory selected item, when clicking outside the crafting grid
        if (selectedGridRow != -1 && selectedGridCol != -1 &&
                !isMouseOverCraftingGrid(mouseX, mouseY)) {

            inventory.add(craftingGrid[selectedGridRow][selectedGridCol]);
            craftingGrid[selectedGridRow][selectedGridCol] = null;
            selectedGridRow = -1;
            selectedGridCol = -1;
            updateCraftingResult();
            return true;
        }

        return false;
    }

    /**
     * Handle result slot click
     * If result != null -> add to inventory and clean the box
     * Else return false
     */
    private boolean isResultSlotClicked(double mouseX, double mouseY, Inventory inventory) {
        if (mouseX >= resultX && mouseX <= resultX + slotSize &&
                mouseY >= resultY && mouseY <= resultY + slotSize) {

            if (craftingResult != null) {
                inventory.add(craftingResult.item());

                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        craftingGrid[row][col] = null;}
                }

                craftingResult = null;
                selectedGridRow = -1;
                selectedGridCol = -1;
                return true;
            }
        }
        return false;
    }

    private boolean isMouseOverCraftingGrid(double mouseX, double mouseY) {
        double gridWidth = slotSize * 3 + padding * 2;
        double gridHeight = slotSize * 3 + padding * 2;

        return mouseX >= menuX && mouseX <= menuX + gridWidth &&
                mouseY >= menuY && mouseY <= menuY + gridHeight;
    }

    /**
     * Handle clicking on the crafting grid
     */
    private boolean handleMoveSelectedGridItem(double mouseX, double mouseY, Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                double slotX = menuX + col * (slotSize + padding);
                double slotY = menuY + row * (slotSize + padding);
                if (mouseX >= slotX && mouseX <= slotX + slotSize &&
                        mouseY >= slotY && mouseY <= slotY + slotSize) {
                    //if click on the same as selected return true
                    if (row == selectedGridRow && col == selectedGridCol) {return true;}
                    // Perform SWAP
                    ItemsId temp = craftingGrid[row][col];
                    craftingGrid[row][col] = craftingGrid[selectedGridRow][selectedGridCol];
                    craftingGrid[selectedGridRow][selectedGridCol] = temp;
                    // Clear selection
                    selectedGridRow = -1;
                    selectedGridCol = -1;
                    hasSelectedGridItem = false;

                    updateCraftingResult();
                    return true;
                }
            }
        }

        // If click outside grid, return item to inventory
        if (selectedGridRow != -1 && selectedGridCol != -1) {
            inventory.add(craftingGrid[selectedGridRow][selectedGridCol]);
            craftingGrid[selectedGridRow][selectedGridCol] = null;
            selectedGridRow = -1;
            selectedGridCol = -1;
            hasSelectedGridItem = false;
            updateCraftingResult();
        }
        return false;
    }

    /**
     * Check crafting grid with crafting pattern
     */
    private void updateCraftingResult() {craftingResult = CraftingPattern.checkRecipes(craftingGrid);}
    /**
     * Display the crafting menu
     */
    public void toggleVisibility() {
        visible = !visible;
        selectedGridRow = -1;
        selectedGridCol = -1;
        inventoryRender.clearSelection();
    }
    public boolean isVisible() {return visible;}
}