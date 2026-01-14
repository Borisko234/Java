package cz.cvut.fel.semestralka_test_mapy.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.fel.semestralka_test_mapy.ItemsId;
import cz.cvut.fel.semestralka_test_mapy.view.Main;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class LevelManager {
    private final ObjectMapper mapper = new ObjectMapper();

    public GameState loadLevel(int level) throws IOException {
        File levelFile = new File("Levels/level" + level + ".json");
        if (!levelFile.exists()) {
            throw new IOException("No level file found blablabla");
        }
        return mapper.readValue(levelFile, GameState.class);
    }

    public boolean levelExists(int level) {
        File saveFile = new File("Levels/level" + level + ".json");
        return saveFile.exists();
    }

    public void applyState(GameState state, Player player, Background background, int level, Main main, Inventory inventory) {
        // Apply player state
        player.setX(state.getPlayerX());
        player.setY(state.getPlayerY());
        player.setHealth(state.getPlayerHealth());
        player.setHunger(state.getPlayerHunger());
        player.setThirst(state.getPlayerThirst());
        player.setSpeed(state.getPlayerSpeed());


        //player inventory, with adding special objects from json for some levels
        for (int i = 0; i < inventory.getSlots().length; i++) {
            InventorySlot currentSlot = inventory.getSlots()[i];
            if(currentSlot != null) {
                player.getInventory().getSlots()[i] = new InventorySlot(inventory.getSlots()[i].tile, inventory.getSlots()[i].count);
            }
        }
        List<String> items = state.getInventoryItems();
        for (int i = 0; i < items.size() && i < inventory.getSlots().length; i++) {
            String item = items.get(i);
            if (item != null && !item.equals("EMPTY")) {
                // Split "PICKAXE:1" into 2 strings "PICKAXE" -> itemsID and "1" -> parsed into int and passed as count
                String[] parts = item.split(":");
                ItemsId itemsId = ItemsId.valueOf(parts[0]);
                int count = Integer.parseInt(parts[1]);
                player.getInventory().addWithCount(itemsId, count);
            }
        }
        if (state.getTilemap() != null && !state.getTilemap().isEmpty()) {
            ItemsId[][] map = background.getTilemap();
            List<List<String>> savedMap = state.getTilemap();
            for (int i = 0; i < map.length && i < savedMap.size(); i++) {
                for (int j = 0; j < map[i].length && j < savedMap.get(i).size(); j++) {
                    // Apply saved background
                    map[i][j] = ItemsId.valueOf(savedMap.get(i).get(j));
                }
            }
            background.setTilemap(map);
        }
        main.initChickens(level * 15);
    }
}
