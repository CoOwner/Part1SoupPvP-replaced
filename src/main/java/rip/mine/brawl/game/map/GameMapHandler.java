package rip.mine.brawl.game.map;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GameMapHandler
{
    private final Map<String, GameMap> gameMap;
    private final FileConfiguration config;
    
    public GameMapHandler() {
        this.gameMap = new HashMap<>();
        this.config = Brawl.getInstance().getConfig();
        this.loadGameMaps();
    }
    
    public void disable() {
        saveGameMaps();
    }
    
    public GameMap getGameMap(String gameName) {
        return getGameMap().get(gameName);
    }
    
    public GameMap createGameMap(String gameName) {
        GameMap arena = new GameMap(gameName, new ArrayList<>());
        getGameMap().put(gameName, arena);
        return arena;
    }
    
    public void destroyGameMap(String gameName) {
        getGameMap().remove(gameName);
    }
    
    public void loadGameMaps() {
        ConfigurationSection arenaSection = this.config.getConfigurationSection("games");
        if (arenaSection == null) return;

        for (String gameName : arenaSection.getKeys(false)) {
            List<String> serializedLocations = arenaSection.getStringList(gameName + ".locations");
            List<Location> locations = serializedLocations.stream().map(LocationUtil::deserialize).collect(Collectors.toList());
            GameMap arena = new GameMap(gameName, locations);
            getGameMap().put(gameName, arena);
        }
    }
    
    public void saveGameMaps() {
        this.config.set("games", null);
        for (Map.Entry<String, GameMap> arenaEntry : this.gameMap.entrySet()) {
            String gameName = arenaEntry.getKey();
            GameMap arena = arenaEntry.getValue();
            List<String> serializedLocations = new ArrayList<>();
            for (Location location : arena.getLocations()) {
                if (location == null) continue;
                serializedLocations.add(LocationUtil.serialize(location));
            }
            this.config.set("games." + gameName + ".locations", serializedLocations);
        }
        Brawl.getInstance().saveConfig();
    }
    
    public Map<String, GameMap> getGameMap() {
        return this.gameMap;
    }
}
