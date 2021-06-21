package rip.mine.brawl.game.states;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor @Getter
public enum GameState {

    STARTING("STARTING", 0),
    STARTED("STARTED", 1),
    ENDED("ENDED", 2),
    FINISHED("FINISHED", 3);

    private final String name;
    private final int id;
}