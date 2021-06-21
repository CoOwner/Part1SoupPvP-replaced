package rip.mine.brawl.region;

public enum RegionDirection {
    NORTH("NORTH", 0),
    EASY("EASY", 1),
    SOUTH("SOUTH", 2),
    WEST("WEST", 3),
    UP("UP", 4),
    DOWN("DOWN", 5),
    HORIZONTAL("HORIZONTAL", 6),
    VERTICAL("VERTICAL", 7),
    BOTH("BOTH", 8),
    UNKNOWN("UNKNOWN", 9);

    RegionDirection(final String s, final int n) {
    }

    public RegionDirection opposite() {
        switch (this) {
            case NORTH: {
                return RegionDirection.SOUTH;
            }
            case EASY: {
                return RegionDirection.WEST;
            }
            case SOUTH: {
                return RegionDirection.NORTH;
            }
            case WEST: {
                return RegionDirection.EASY;
            }
            case HORIZONTAL: {
                return RegionDirection.VERTICAL;
            }
            case VERTICAL: {
                return RegionDirection.HORIZONTAL;
            }
            case UP: {
                return RegionDirection.DOWN;
            }
            case DOWN: {
                return RegionDirection.UP;
            }
            case BOTH: {
                return RegionDirection.BOTH;
            }
            default: {
                return RegionDirection.UNKNOWN;
            }
        }
    }
}
