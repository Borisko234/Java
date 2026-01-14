package cz.cvut.fel.semestralka_test_mapy.view;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.model.Inventory;
import cz.cvut.fel.semestralka_test_mapy.model.InventorySlot;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Map;

public class InventoryRender {

    private final Map<ItemsId, javafx.scene.image.Image> tileImages;
    private final double slotSize = 50;
    private final double padding = 5;
    private final double bottomMargin = 10;

    private double lastInventoryX = 0;
    private double lastInventoryY = 0;
    private double lastCanvasWidth = 0;
    private double lastScreenHeight = 0;

    private int selectedSlotIndex = -1;

    public InventoryRender(Map<ItemsId, javafx.scene.image.Image> tileImages) {
        this.tileImages = tileImages;
    }

    /**
     * Render the inventory on the correct position on the screen.
     * @param gc to draw the inventory
     * @param inventory
     * @param screenHeight
     */
    public void render(GraphicsContext gc, Inventory inventory, double screenHeight) {
        double canvasWidth = gc.getCanvas().getWidth();
        double totalWidth = (slotSize + padding) * 10 + padding;
        double inventoryX = (canvasWidth - totalWidth) / 2.0;
        double inventoryY = screenHeight - slotSize - padding * 2 - bottomMargin;

        lastInventoryX = inventoryX;
        lastInventoryY = inventoryY;
        lastCanvasWidth = canvasWidth;
        lastScreenHeight = screenHeight;

        gc.setFill(Color.rgb(50, 50, 50, 0.8));
        gc.fillRect(inventoryX, inventoryY, totalWidth, slotSize + padding * 2);

        InventorySlot[] slots = inventory.getSlots();
        for (int i = 0; i < slots.length; i++) {
            double slotX = inventoryX + padding + i * (slotSize + padding);
            double slotY = inventoryY + padding;

            if (i == selectedSlotIndex) {
                gc.setFill(Color.rgb(120, 120, 200, 0.0));
            } else if (selectedSlotIndex != -1 && slots[i] == null) {
                gc.setFill(Color.rgb(100, 180, 100, 0.7));
            } else if (i == inventory.getSelectedSlot()) {
                gc.setFill(Color.rgb(100, 100, 100, 0.7));
            } else {
                gc.setFill(Color.rgb(70, 70, 70, 0.7));
            }
            gc.fillRect(slotX, slotY, slotSize, slotSize);

            if (i == selectedSlotIndex) {
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(2);
            } else if (selectedSlotIndex != -1 && slots[i] != null) {
                gc.setStroke(Color.ORANGE);
                gc.setLineWidth(2);
            } else {
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(1);
            }
            gc.strokeRect(slotX, slotY, slotSize, slotSize);

            if (slots[i] != null) {
                drawItem(gc, slots[i].tile, slots[i].count, slotX, slotY);
            }
            if (slots[i] != null && i == 0) {
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(2);
                gc.strokeRect(slotX + 2, slotY + 2, slotSize - 4, slotSize - 4);
            }
        }

        if (slots[0] != null) {
            String effectText = getEffectText(slots[0].tile);
            gc.setFill(Color.WHITE);
            gc.fillText(effectText, inventoryX, inventoryY - 5);
        }
        if (selectedSlotIndex != -1) {
            gc.setFill(Color.WHITE);
            gc.fillText("Click on a slot to move the item", inventoryX, inventoryY - 20);
        }
    }

    private void drawItem(GraphicsContext gc, ItemsId tile, int count, double x, double y) {
        gc.drawImage(tileImages.get(tile), x + 5, y + 5, slotSize - 10, slotSize - 10);

        if (count >= 1) {
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
            if(count >= 10){
                gc.fillText(String.valueOf(count), x + slotSize - 20, y + slotSize - 6);
                return;
            }
            gc.fillText(String.valueOf(count), x + slotSize - 15, y + slotSize - 6);
        }
    }

    /**
     * Handle the mouse click on the inventory.
     *
     * @param event Mouse-click
     * @param inventory
     * @return
     */
    public boolean handleMousePressed(MouseEvent event, Inventory inventory) {
        double mouseX = event.getX();
        double mouseY = event.getY();

        if (lastCanvasWidth == 0 || lastScreenHeight == 0) {return false;}

        double inventoryX = lastInventoryX;
        double inventoryY = lastInventoryY;

        if (mouseY >= inventoryY && mouseY <= inventoryY + slotSize + padding * 2) {
            for (int i = 0; i < inventory.getSlots().length; i++) {
                double slotX = inventoryX + padding + i * (slotSize + padding);
                double slotY = inventoryY + padding;

                if (mouseX >= slotX && mouseX <= slotX + slotSize &&
                        mouseY >= slotY && mouseY <= slotY + slotSize) {

                    //select some slot
                    if (selectedSlotIndex == -1) {
                        if (inventory.getSlots()[i] != null) {
                            selectedSlotIndex = i;
                            return true;
                        }
                    }
                    else {
                        //unselect the selected slot when click again
                        if (i == selectedSlotIndex) {
                            selectedSlotIndex = -1;
                            return true;
                        }
                        //swap slots in inventory
                        inventory.swap(selectedSlotIndex, i);
                        boolean firstSlotChanged = (selectedSlotIndex == 0 || i == 0);
                        selectedSlotIndex = -1;
                        return firstSlotChanged;
                    }
                }
            }
        } else if (selectedSlotIndex != -1) {
            selectedSlotIndex = -1;
            return true;
        }
        return false;
    }

    private String getEffectText(ItemsId tile) {
        switch (tile) {
            case MEAT: return "Effect: Player is friendly, you can feed the chicken";
            case S: return "Effect: +2 damage";
            case SHARP_ROCK: return "Effect: +6 damage";
            case PICKAXE: return "Effect: +10 damage";
            default: return "Effect: None";
        }
    }
    public boolean hasSelectedItem() {return selectedSlotIndex != -1;}
    public int getSelectedItemIndex() {return selectedSlotIndex;}
    public void clearSelection() {selectedSlotIndex = -1;}
}
