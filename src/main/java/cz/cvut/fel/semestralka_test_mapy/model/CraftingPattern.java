package cz.cvut.fel.semestralka_test_mapy.model;
import cz.cvut.fel.semestralka_test_mapy.ItemsId;

import java.util.HashMap;
import java.util.Map;

public class CraftingPattern {
    private static final Map<String, CraftingChecker> recipes = new HashMap<>();

    static {
        initializeRecipes();
    }
    // All crafting patterns
    private static void initializeRecipes() {
        ItemsId[][] sharpRockPattern = new ItemsId[3][3];
        sharpRockPattern[0][0] = ItemsId.S;
        sharpRockPattern[0][1] = ItemsId.S;
        sharpRockPattern[0][2] = ItemsId.S;
        recipes.put("sharp_rock", new CraftingChecker(sharpRockPattern, ItemsId.SHARP_ROCK, 1));

        ItemsId[][] pickaxePattern = new ItemsId[3][3];
        pickaxePattern[0][0] = ItemsId.S;
        pickaxePattern[0][1] = ItemsId.S;
        pickaxePattern[0][2] = ItemsId.S;
        pickaxePattern[1][1] = ItemsId.WOOD;
        pickaxePattern[2][1] = ItemsId.WOOD;
        recipes.put("pickaxe", new CraftingChecker(pickaxePattern, ItemsId.PICKAXE, 1));

        ItemsId[][] bucketPattern = new ItemsId[3][3];
        bucketPattern[0][0] = ItemsId.S;
        bucketPattern[0][1] = ItemsId.S;
        bucketPattern[0][2] = ItemsId.S;
        bucketPattern[1][0] = ItemsId.S;
        bucketPattern[1][1] = ItemsId.WOOD;
        bucketPattern[1][2] = ItemsId.S;
        bucketPattern[2][0] = ItemsId.S;
        bucketPattern[2][1] = ItemsId.S;
        bucketPattern[2][2] = ItemsId.S;
        recipes.put("water_bucket", new CraftingChecker(bucketPattern, ItemsId.FIRE, 1));
    }

    /**
     * Check whether the crafting grid matches any crafting pattern.
     * Iterates through all crafting recipes.
     * @param grid The current grid, that is in the crafting menu
     * @return CraftingResult, object that holds ItemsId and count.
     */
    public static CraftingResult checkRecipes(ItemsId[][] grid) {
        for (CraftingChecker recipe : recipes.values()) {
            if (recipe.matches(grid)) {
                return new CraftingResult(recipe.getResult(), recipe.getResultCount());
            }
        }
        return null;
    }
}
