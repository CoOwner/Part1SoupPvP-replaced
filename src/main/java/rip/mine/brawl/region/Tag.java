package rip.mine.brawl.region;

import rip.mine.brawl.Brawl;
import org.bukkit.Location;

import java.util.List;
import java.util.stream.Collectors;

public enum Tag {
    SPAWN("SPAWN", 0),
    ARENA("ARENA", 1),
    ARENA_SPAWNPOINTS("ARENA_SPAWNPOINTS", 2),
    EVENT_LOBBY("EVENT_LOBBY", 3),
    EVENT("EVENT", 4),
    EVENT_SPAWNS("EVENT_SPAWNS", 5),
    KOTH("KOTH", 6),
    DUEL_SPAWN("DUEL_SPAWN", 7),
    DUEL_LOBBY("DUEL_LOBBY", 8);

    Tag(final String s, final int n) {
    }

    public List<Region> getRegions() {
        return Brawl.getInstance().getRegionHandler().getRegions().stream().filter(r -> r.getType() == this).collect((Collectors.toList()));
    }

    public boolean isTagged(final Location location) {
        return this.getRegions().stream().anyMatch(d -> d.contains(location));
    }
}
