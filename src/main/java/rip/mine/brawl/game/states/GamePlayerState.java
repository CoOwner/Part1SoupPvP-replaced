package rip.mine.brawl.game.states;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor @Getter
public enum GamePlayerState {
    ALIVE("ALIVE", 0),
    DEAD("DEAD", 1),
    SPECTATING("SPECTATING", 2),
    LEFT("LEFT", 3);

    private final String name;
    private final int id;
}
