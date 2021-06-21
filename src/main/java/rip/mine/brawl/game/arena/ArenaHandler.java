package rip.mine.brawl.game.arena;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class    ArenaHandler
{
    private final Map<String, Arena> arenaMap;
    private final FileConfiguration config;
    
    public ArenaHandler() {
        this.arenaMap = new HashMap<>();
        this.config = Brawl.getInstance().getConfig();
        this.loadArenas();
    }
    
    public void disable() {
        this.saveArenas();
    }
    
    public Arena getArena(final String arenaName) {
        return this.getArenaMap().get(arenaName);
    }
    
    public Arena createArena(final String arenaName) {
        final Arena arena = new Arena(arenaName, null, null);
        this.arenaMap.put(arenaName, arena);
        return arena;
    }
    
    public void destroyArena(final String arenaName) {
        this.arenaMap.remove(arenaName);
    }
    
    public void loadArenas() {
        final ConfigurationSection arenaSection = this.config.getConfigurationSection("arenas");
        if (arenaSection == null) {
            return;
        }
        for (final String arenaName : arenaSection.getKeys(false)) {
            final String serializedFirstTeamLocation = arenaSection.getString(arenaName + ".firstTeamLocation");
            final String serializedSecondTeamLocation = arenaSection.getString(arenaName + ".secondTeamLocation");
            final boolean enabled = arenaSection.getBoolean(arenaName + ".enabled");
            final boolean sumo = arenaSection.getBoolean(arenaName + ".sumo");
            final boolean event = arenaSection.getBoolean(arenaName + ".event");
            final Location firstTeamLocation = LocationUtil.deserialize(serializedFirstTeamLocation);
            final Location secondTeamLocation = LocationUtil.deserialize(serializedSecondTeamLocation);
            final Arena arena = new Arena(arenaName, firstTeamLocation, secondTeamLocation);
            arena.setEnabled(enabled);
            arena.setSumo(sumo);
            arena.setEvent(event);
            this.arenaMap.put(arenaName, arena);
        }
    }
    
    public void saveArenas() {
        this.config.set("arenas", null);
        for (final Map.Entry<String, Arena> arenaEntry : this.arenaMap.entrySet()) {
            final String arenaName = arenaEntry.getKey();
            final Arena arena = arenaEntry.getValue();
            if (arena.getFirstTeamLocation() != null) {
                if (arena.getSecondTeamLocation() == null) {
                    continue;
                }
                final boolean enabled = arena.isEnabled();
                final boolean sumo = arena.isSumo();
                final boolean event = arena.isEvent();
                final String serializedFirstTeamLocation = LocationUtil.serialize(arena.getFirstTeamLocation());
                final String serializedSecondTeamLocation = LocationUtil.serialize(arena.getSecondTeamLocation());
                this.config.set("arenas." + arenaName + ".firstTeamLocation", serializedFirstTeamLocation);
                this.config.set("arenas." + arenaName + ".secondTeamLocation", serializedSecondTeamLocation);
                this.config.set("arenas." + arenaName + ".enabled", enabled);
                this.config.set("arenas." + arenaName + ".sumo", sumo);
                this.config.set("arenas." + arenaName + ".event", event);
            }
        }
        Brawl.getInstance().saveConfig();
    }
    
    public Arena getRandomSumoArena() {
        final List<Arena> arenas = this.arenaMap.values().stream().filter(Arena::isEnabled).filter(Arena::isSumo).collect(Collectors.toList());
        return arenas.get(Brawl.getInstance().getRandom().nextInt(arenas.size()));
    }
    
    public Arena getRandomArena() {
        final List<Arena> arenas = this.arenaMap.values().stream().filter(Arena::isEnabled).filter(Arena::isNotSumo).collect(Collectors.toList());
        return arenas.get(Brawl.getInstance().getRandom().nextInt(arenas.size()));
    }
    
    public Map<String, Arena> getArenaMap() {
        return this.arenaMap;
    }
}
