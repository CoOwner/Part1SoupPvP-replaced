package rip.mine.brawl.game.map;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.bukkit.Location;

import java.util.List;

@AllArgsConstructor @Data
public class GameMap {

    private String game;
    private List<Location> locations;

}
