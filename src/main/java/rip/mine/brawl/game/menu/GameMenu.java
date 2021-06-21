package rip.mine.brawl.game.menu;

import rip.mine.spartan.menu.Button;
import rip.mine.spartan.menu.Menu;
import rip.mine.brawl.Brawl;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class GameMenu extends Menu {

    public GameMenu() {
        this.setAutoUpdate(true);
    }

    @Override
    public @NotNull String getTitle(@NotNull Player player) {
        return "Select a Game";
    }

    @Override
    public @NotNull Map<Integer, Button> getButtons(@NotNull Player player) {
        Map<Integer, Button> buttons = new HashMap<>();
        Brawl.getInstance().getGameHandler().getGames().forEach(game -> buttons.put(buttons.size(), new GameButton(game)));

        return buttons;
    }
}
