package rip.mine.brawl.kit.timer;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.UUID;

@Getter
public class TimerType {

    public String ability = "";
    public UUID player;
    public long time;
    @Setter
    public boolean xp;
    private final boolean announce;

    public HashMap<String, TimerType> timerMap = new HashMap<>();

    public TimerType(UUID UUID, long time, boolean announce) {
        this.player = UUID;
        this.time = time;
        this.announce = announce;
    }
}