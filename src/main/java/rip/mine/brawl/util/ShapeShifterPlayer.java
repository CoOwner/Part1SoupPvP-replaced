package rip.mine.brawl.util;


import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.UUID;

@Getter
public class ShapeShifterPlayer {

    private final UUID uuid;
    private final Material material;
    @Setter private byte blockData;
    @Setter
    private Block lastBlock;

    public ShapeShifterPlayer(UUID uuid, Material material, byte blockData) {
        this.uuid = uuid;
        this.material = material;
        this.blockData = blockData;
    }
}
