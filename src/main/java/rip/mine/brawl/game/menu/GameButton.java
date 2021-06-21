package rip.mine.brawl.game.menu;

import com.google.common.base.Strings;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.jetbrains.annotations.NotNull;
import rip.mine.spartan.menu.Button;
import rip.mine.spartan.util.TimeUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor @Getter
public class GameButton extends Button {

    private final Game game;

    @Override
    public String getName(Player player) {
        return (game.hasPermission(player) ? ChatColor.GREEN : ChatColor.RED) + ChatColor.BOLD.toString() + this.game.getLongName();
    }

    @Override
    public List<String> getDescription(Player player) {
        List<String> data = new ArrayList<>(Collections.singletonList(ChatColor.GRAY + game.getDescription()));
        data.add(0, String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        data.add("");
        if (Brawl.getInstance().getGameHandler().getCooldown().get(this.game) != null && Brawl.getInstance().getGameHandler().getCooldown().get(this.game) > 0L && Brawl.getInstance().getGameHandler().getCooldown().get(this.game) > System.currentTimeMillis()) {
            data.add(ChatColor.RED + "Cooldown: " + ChatColor.WHITE + TimeUtils.formatIntoDetailedString((int)TimeUnit.MILLISECONDS.toSeconds(Brawl.getInstance().getGameHandler().getCooldown().get(this.game) - System.currentTimeMillis())));
        }
        data.add(String.valueOf(ChatColor.GRAY.toString()) + ChatColor.STRIKETHROUGH + Strings.repeat("-", 30));
        return data;
    }

    @Override
    public Material getMaterial(Player player) {
        return this.game.getIcon();
    }

    @Override
    public byte getDamageValue(Player player) {
        return 0;
    }

    @Override
    public void clicked(@NotNull Player player, int slot, @NotNull ClickType clickType) {
        if (Brawl.getInstance().getGameHandler().getCooldown().get(this.game) != null && Brawl.getInstance().getGameHandler().getCooldown().get(this.game) > System.currentTimeMillis()) {
            player.sendMessage(ChatColor.RED + "This game cannot be hosted for another " + ChatColor.BOLD + TimeUtils.formatIntoDetailedString((int)TimeUnit.MILLISECONDS.toSeconds(Brawl.getInstance().getGameHandler().getCooldown().get(this.game) - System.currentTimeMillis())) + ChatColor.RED + "!");
            return;
        }

        if (!game.hasPermission(player)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to host this game!");
            return;
        }
        if (Brawl.getInstance().getGameHandler().getUpcomingGame() != null || Brawl.getInstance().getGameHandler().getRunningGame() != null) {
            player.sendMessage(ChatColor.RED + "There is already an active event!");
            return;
        }
        player.sendMessage(ChatColor.YELLOW + "Successfully queued " + game.getName() + " to start in 45 seconds!");
        Brawl.getInstance().getGameHandler().startGame(this.game, 45, player);
    }

}
