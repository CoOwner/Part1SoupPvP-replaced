package rip.mine.brawl.region.select;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.region.Region;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.metadata.FixedMetadataValue;

import java.beans.ConstructorProperties;

public class Selection {
    public static final int MAX_SELECTION_AREA = 10000;
    public static final String SELECTION_METADATA_KEY = "_selection";
    public static final ItemStack SELECTION_WAND;
    private Location point1;
    private Location point2;

    private Selection() {
    }

    public void setPoint1(final Location point1) {
        this.point1 = point1;
    }

    public void setPoint2(final Location point2) {
        this.point2 = point2;
    }

    public boolean isFullObject() {
        return this.point1 != null && this.point2 != null;
    }

    public void clear() {
        this.point1 = null;
        this.point2 = null;
    }

    public Region getCuboid() {
        if (!this.isFullObject()) {
            return null;
        }
        return new Region(this.point1, this.point2);
    }

    public static Selection createOrGetSelection(final Player player) {
        if (player.hasMetadata(SELECTION_METADATA_KEY)) {
            return (Selection) player.getMetadata(SELECTION_METADATA_KEY).get(0).value();
        }
        final Selection selection = new Selection();
        player.setMetadata(SELECTION_METADATA_KEY, new FixedMetadataValue(Brawl.getInstance(), selection));
        return selection;
    }

    public Location getPoint1() {
        return this.point1;
    }

    public Location getPoint2() {
        return this.point2;
    }

    @ConstructorProperties({"point1", "point2"})
    public Selection(final Location point1, final Location point2) {
        if (point1 == null) {
            throw new NullPointerException("point1");
        }
        if (point2 == null) {
            throw new NullPointerException("point2");
        }
        this.point1 = point1;
        this.point2 = point2;
    }

    static {
        SELECTION_WAND = new ItemStack(Material.DIAMOND_HOE);
        final ItemMeta meta = Selection.SELECTION_WAND.getItemMeta();
        meta.setDisplayName("§dSelection Wand");
        Selection.SELECTION_WAND.setItemMeta(meta);
    }
}
