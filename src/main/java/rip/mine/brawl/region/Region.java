package rip.mine.brawl.region;

import com.mongodb.BasicDBObject;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Region implements Iterable<Location> {
    private String worldName;
    private int x1;
    private int y1;
    private int z1;
    private int x2;
    private int y2;
    private int z2;
    private Tag type;
    private String name;

    public Region(final Location l1, final Location l2) {
        this(l1.getWorld().getName(), l1.getBlockX(), l1.getBlockY(), l1.getBlockZ(), l2.getBlockX(), l2.getBlockY(), l2.getBlockZ());
    }

    public Region(final World world, final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        this(world.getName(), x1, y1, z1, x2, y2, z2);
    }

    public Region(final String worldName, final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
        this.worldName = worldName;
        this.x1 = Math.min(x1, x2);
        this.x2 = Math.max(x1, x2);
        this.y1 = Math.min(y1, y2);
        this.y2 = Math.max(y1, y2);
        this.z1 = Math.min(z1, z2);
        this.z2 = Math.max(z1, z2);
    }

    public Region(final BasicDBObject dbo) {
        this.worldName = dbo.getString("worldName");
        this.x1 = dbo.getInt("x1");
        this.x2 = dbo.getInt("x2");
        this.y1 = dbo.getInt("y1");
        this.y2 = dbo.getInt("y2");
        this.z1 = dbo.getInt("z1");
        this.z2 = dbo.getInt("z2");
        this.name = dbo.getString("name");
        this.type = Tag.valueOf(dbo.getString("type"));
    }

    public boolean containsPlayer(final Player player) {
        return this.contains(player.getLocation().getBlockX(), player.getLocation().getBlockZ());
    }

    public Location getLowerCorner() {
        return new Location(this.getWorld(), this.x1, this.y1, this.z1);
    }

    public Location getUpperCorner() {
        return new Location(this.getWorld(), this.x2, this.y2, this.z2);
    }

    public Location getCenter() {
        return new Location(this.getWorld(), this.x1 + (this.x2 - this.x1) / 2, this.y1 + (this.y2 - this.y1) / 2, this.z1 + (this.z2 - this.z1) / 2);
    }

    public World getWorld() {
        final World world = Bukkit.getWorld(this.worldName);
        if (world == null) {
            throw new IllegalStateException("world '" + this.worldName + "' is not loaded");
        }
        return world;
    }

    public int getSizeX() {
        return this.x2 - this.x1 + 1;
    }

    public int getSizeY() {
        return this.y2 - this.y1 + 1;
    }

    public int getSizeZ() {
        return this.z2 - this.z1 + 1;
    }

    public Location[] getCorners() {
        final Location[] res = new Location[4];
        final World w = this.getWorld();
        res[0] = new Location(w, this.x1, 0.0, this.z1);
        res[1] = new Location(w, this.x2, 0.0, this.z1);
        res[2] = new Location(w, this.x2, 0.0, this.z2);
        res[3] = new Location(w, this.x1, 0.0, this.z2);
        return res;
    }

    public Region expand(final RegionDirection dir, final int amount) {
        switch (dir) {
            case NORTH: {
                return new Region(this.worldName, this.x1 - amount, this.y1, this.z1, this.x2, this.y2, this.z2);
            }
            case SOUTH: {
                return new Region(this.worldName, this.x1, this.y1, this.z1, this.x2 + amount, this.y2, this.z2);
            }
            case EASY: {
                return new Region(this.worldName, this.x1, this.y1, this.z1 - amount, this.x2, this.y2, this.z2);
            }
            case WEST: {
                return new Region(this.worldName, this.x1, this.y1, this.z1, this.x2, this.y2, this.z2 + amount);
            }
            case DOWN: {
                return new Region(this.worldName, this.x1, this.y1 - amount, this.z1, this.x2, this.y2, this.z2);
            }
            case UP: {
                return new Region(this.worldName, this.x1, this.y1, this.z1, this.x2, this.y2 + amount, this.z2);
            }
            default: {
                throw new IllegalArgumentException("invalid direction " + dir);
            }
        }
    }

    public Region shift(final RegionDirection dir, final int amount) {
        return this.expand(dir, amount).expand(dir.opposite(), -amount);
    }

    public Region outset(final RegionDirection dir, final int amount) {
        Region c = null;
        switch (dir) {
            case HORIZONTAL: {
                c = this.expand(RegionDirection.NORTH, amount).expand(RegionDirection.SOUTH, amount).expand(RegionDirection.EASY, amount).expand(RegionDirection.WEST, amount);
                break;
            }
            case VERTICAL: {
                c = this.expand(RegionDirection.DOWN, amount).expand(RegionDirection.UP, amount);
                break;
            }
            case BOTH: {
                c = this.outset(RegionDirection.HORIZONTAL, amount).outset(RegionDirection.VERTICAL, amount);
                break;
            }
            default: {
                throw new IllegalArgumentException("invalid direction " + dir);
            }
        }
        return c;
    }

    public Region inset(final RegionDirection dir, final int amount) {
        return this.outset(dir, -amount);
    }

    public boolean contains(final int x, final int y, final int z) {
        return x >= this.x1 && x <= this.x2 && y >= this.y1 && y <= this.y2 && z >= this.z1 && z <= this.z2;
    }

    public boolean contains(final int x, final int z) {
        return x >= this.x1 && x <= this.x2 && z >= this.z1 && z <= this.z2;
    }

    public boolean contains(final Location l) {
        return this.worldName.equals(l.getWorld().getName()) && this.contains(l.getBlockX(), l.getBlockY(), l.getBlockZ());
    }

    public boolean contains(final Block b) {
        return this.contains(b.getLocation());
    }

    public int volume() {
        return this.getSizeX() * this.getSizeY() * this.getSizeZ();
    }

    public Region getFace(final RegionDirection dir) {
        switch (dir) {
            case DOWN: {
                return new Region(this.worldName, this.x1, this.y1, this.z1, this.x2, this.y1, this.z2);
            }
            case UP: {
                return new Region(this.worldName, this.x1, this.y2, this.z1, this.x2, this.y2, this.z2);
            }
            case NORTH: {
                return new Region(this.worldName, this.x1, this.y1, this.z1, this.x1, this.y2, this.z2);
            }
            case SOUTH: {
                return new Region(this.worldName, this.x2, this.y1, this.z1, this.x2, this.y2, this.z2);
            }
            case EASY: {
                return new Region(this.worldName, this.x1, this.y1, this.z1, this.x2, this.y2, this.z1);
            }
            case WEST: {
                return new Region(this.worldName, this.x1, this.y1, this.z2, this.x2, this.y2, this.z2);
            }
            default: {
                throw new IllegalArgumentException("Invalid direction " + dir);
            }
        }
    }

    public Region getBoundingRegion(final Region other) {
        if (other == null) {
            return this;
        }
        final int xMin = Math.min(this.x1, other.x1);
        final int yMin = Math.min(this.y1, other.y1);
        final int zMin = Math.min(this.z1, other.z1);
        final int xMax = Math.max(this.x2, other.x1);
        final int yMax = Math.max(this.y2, other.y1);
        final int zMax = Math.max(this.z2, other.z1);
        return new Region(this.worldName, xMin, yMin, zMin, xMax, yMax, zMax);
    }

    public Block getRelativeBlock(final int x, final int y, final int z) {
        return this.getWorld().getBlockAt(this.x1 + x, this.y1 + y, this.z1 + z);
    }

    public Block getRelativeBlock(final World w, final int x, final int y, final int z) {
        return w.getBlockAt(this.x1 + x, this.y1 + y, this.z1 + z);
    }

    public List<Chunk> getChunks() {
        final List<Chunk> chunks = new ArrayList<Chunk>();
        final World w = this.getWorld();
        final int x1 = this.x1 & 0xFFFFFFF0;
        final int x2 = this.x2 & 0xFFFFFFF0;
        final int z1 = this.z1 & 0xFFFFFFF0;
        final int z2 = this.z2 & 0xFFFFFFF0;
        for (int x3 = x1; x3 <= x2; x3 += 16) {
            for (int z3 = z1; z3 <= z2; z3 += 16) {
                chunks.add(w.getChunkAt(x3 >> 4, z3 >> 4));
            }
        }
        return chunks;
    }

    public BasicDBObject toJSON() {
        return new BasicDBObject("worldName", this.worldName).append("x1", this.x1).append("x2", this.x2).append("y1", this.y1).append("y2", this.y2).append("z1", this.z1).append("z2", this.z2).append("name", this.name).append("type", this.type.name());
    }

    public Region[] getWalls() {
        return new Region[]{this.getFace(RegionDirection.NORTH), this.getFace(RegionDirection.SOUTH), this.getFace(RegionDirection.WEST), this.getFace(RegionDirection.EASY)};
    }

    @Override
    public Iterator<Location> iterator() {
        return new LocationRegionIterator(this.getWorld(), this.x1, this.y1, this.z1, this.x2, this.y2, this.z2);
    }

    @Override
    public String toString() {
        return "Region: " + this.worldName + "," + this.x1 + "," + this.y1 + "," + this.z1 + "=>" + this.x2 + "," + this.y2 + "," + this.z2;
    }

    public String getWorldName() {
        return this.worldName;
    }

    public int getX1() {
        return this.x1;
    }

    public int getY1() {
        return this.y1;
    }

    public int getZ1() {
        return this.z1;
    }

    public int getX2() {
        return this.x2;
    }

    public int getY2() {
        return this.y2;
    }

    public int getZ2() {
        return this.z2;
    }

    public Tag getType() {
        return this.type;
    }

    public String getName() {
        return this.name;
    }

    public void setWorldName(final String worldName) {
        this.worldName = worldName;
    }

    public void setX1(final int x1) {
        this.x1 = x1;
    }

    public void setY1(final int y1) {
        this.y1 = y1;
    }

    public void setZ1(final int z1) {
        this.z1 = z1;
    }

    public void setX2(final int x2) {
        this.x2 = x2;
    }

    public void setY2(final int y2) {
        this.y2 = y2;
    }

    public void setZ2(final int z2) {
        this.z2 = z2;
    }

    public void setType(final Tag type) {
        this.type = type;
    }

    public void setName(final String name) {
        this.name = name;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Region)) {
            return false;
        }
        final Region other = (Region) o;
        if (!other.canEqual(this)) {
            return false;
        }
        final Object this$worldName = this.getWorldName();
        final Object other$worldName = other.getWorldName();
        Label_0068:
        {
            if (this$worldName == null) {
                if (other$worldName == null) {
                    break Label_0068;
                }
            } else if (this$worldName.equals(other$worldName)) {
                break Label_0068;
            }
            return false;
        }
        if (this.getX1() != other.getX1()) {
            return false;
        }
        if (this.getY1() != other.getY1()) {
            return false;
        }
        if (this.getZ1() != other.getZ1()) {
            return false;
        }
        if (this.getX2() != other.getX2()) {
            return false;
        }
        if (this.getY2() != other.getY2()) {
            return false;
        }
        if (this.getZ2() != other.getZ2()) {
            return false;
        }
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        Label_0186:
        {
            if (this$type == null) {
                if (other$type == null) {
                    break Label_0186;
                }
            } else if (this$type.equals(other$type)) {
                break Label_0186;
            }
            return false;
        }
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null) {
            return other$name == null;
        } else return this$name.equals(other$name);
    }

    protected boolean canEqual(final Object other) {
        return other instanceof Region;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $worldName = this.getWorldName();
        result = result * 59 + (($worldName == null) ? 43 : $worldName.hashCode());
        result = result * 59 + this.getX1();
        result = result * 59 + this.getY1();
        result = result * 59 + this.getZ1();
        result = result * 59 + this.getX2();
        result = result * 59 + this.getY2();
        result = result * 59 + this.getZ2();
        final Object $type = this.getType();
        result = result * 59 + (($type == null) ? 43 : $type.hashCode());
        final Object $name = this.getName();
        result = result * 59 + (($name == null) ? 43 : $name.hashCode());
        return result;
    }

    public class LocationRegionIterator implements Iterator<Location> {
        private final World w;
        private final int baseX;
        private final int baseY;
        private final int baseZ;
        private int x;
        private int y;
        private int z;
        private final int sizeX;
        private final int sizeY;
        private final int sizeZ;

        public LocationRegionIterator(final World w, final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
            this.w = w;
            this.baseX = x1;
            this.baseY = y1;
            this.baseZ = z1;
            this.sizeX = Math.abs(x2 - x1) + 1;
            this.sizeY = Math.abs(y2 - y1) + 1;
            this.sizeZ = Math.abs(z2 - z1) + 1;
            final int x3 = 0;
            this.z = 0;
            this.y = 0;
            this.x = 0;
        }

        @Override
        public boolean hasNext() {
            return this.x < this.sizeX && this.y < this.sizeY && this.z < this.sizeZ;
        }

        @Override
        public Location next() {
            final Location b = new Location(this.w, this.baseX + this.x, this.baseY + this.y, this.baseZ + this.z);
            if (++this.x >= this.sizeX) {
                this.x = 0;
                if (++this.y >= this.sizeY) {
                    this.y = 0;
                    ++this.z;
                }
            }
            return b;
        }

        @Override
        public void remove() {
        }
    }
}
