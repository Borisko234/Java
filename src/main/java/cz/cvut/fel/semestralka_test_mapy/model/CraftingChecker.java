package cz.cvut.fel.semestralka_test_mapy.model;

import cz.cvut.fel.semestralka_test_mapy.ItemsId;

public class CraftingChecker {
    private final ItemsId[][] pattern;
    private final ItemsId result;
    private final int resultCount;

    public CraftingChecker(ItemsId[][] pattern, ItemsId result, int resultCount) {
        this.pattern = pattern;
        this.result = result;
        this.resultCount = resultCount;
    }

    /**
     * Check if the grit matches with any crafting pattern
     * @param grid to check
     * @return true if they match
     */
    public boolean matches(ItemsId[][] grid) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (pattern[row][col] != null) {
                    if (grid[row][col] == null || !pattern[row][col].equals(grid[row][col])) {
                        return false;
                    }
                }
                else if (grid[row][col] != null) {
                    return false;
                }
            }
        }
        return true;
    }

    public ItemsId getResult() {return result;}
    public int getResultCount() {return resultCount;}
}


