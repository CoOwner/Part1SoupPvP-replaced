package rip.mine.brawl.region;

import rip.mine.brawl.Brawl;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public class RegionHandler {
    private final List<Region> regions;

    public RegionHandler() {
        this.regions = new ArrayList<Region>();
    }

    public void addRegion(final Region region) {
        this.regions.add(region);
    }

    public void deleteRegion(final String name) {
        this.regions.removeIf(rg -> rg.getName().equalsIgnoreCase(name));
    }

    public Region getRegion(final Location loc) {
        for (final Region reg : this.regions) {
            if (reg.contains(loc)) {
                return reg;
            }
        }
        return null;
    }

    public Region getRegion(final String name) {
        for (final Region reg : this.regions) {
            if (reg.getName().equalsIgnoreCase(name)) {
                return reg;
            }
        }
        return null;
    }

    public List<Region> getRegionsByName(final String name) {
        final List<Region> list = new ArrayList<Region>();
        for (final Region reg : this.regions) {
            if (reg.getName().contains(name)) {
                list.add(reg);
            }
        }
        return list;
    }

    public List<Region> getRegionsByNameAndTag(final String name, final Tag tag) {
        final List<Region> list = new ArrayList<Region>();
        for (final Region reg : this.regions) {
            if (reg.getType() == tag && reg.getName().startsWith(name)) {
                list.add(reg);
            }
        }
        return list;
    }

    public Region getRandomRegionByNameAndTag(final String name, final Tag tag) {
        final List<Region> list = new ArrayList<Region>();
        for (final Region reg : this.regions) {
            if (reg.getType() == tag && reg.getName().contains(name)) {
                list.add(reg);
            }
        }
        final Region region = list.get(Brawl.getInstance().getRandom().nextInt(list.size()));
        return region;
    }

    public List<Region> getRegions() {
        return this.regions;
    }
}
