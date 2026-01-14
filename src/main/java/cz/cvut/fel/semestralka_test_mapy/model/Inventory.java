package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;

public class Inventory {
    private final InventorySlot[] slots = new InventorySlot[10];
    private int selectedSlot = 0;

    /**
     * Add to the inventory
     * If the item is in the inventory, increase its count
     * If the item is not in the inventory, add it to the first free spot
     *
     * @param tile to add to inventory
     */
    public void add(ItemsId tile) {
       addWithCount(tile, 1);
    }
    public void addWithCount(ItemsId tile, int count) {
      if (tile == null) return;
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null && slots[i].tile == tile) {
                slots[i].count += count;
                return;
            }
        }
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] == null) {
                slots[i] = new InventorySlot(tile, count);
                return;
            }
        }
    }


    /**
     * Swap slots in inventory
     *
     * @param from slot to swap from
     * @param to   slot to swap to
     */
    public void swap(int from, int to) {
        InventorySlot temp = slots[from];
        slots[from] = slots[to];
        slots[to] = temp;
    }

    /**
     * Clean inventory
     */
    public void clear() {
        for (int i = 0; i < slots.length; i++) slots[i] = null;
    }

    public InventorySlot[] getSlots() {return slots;}
    public int getSelectedSlot() {return selectedSlot;}
    public void setSelectedSlot(int index) {if (index >= 0 && index < slots.length) selectedSlot = index;}
}

