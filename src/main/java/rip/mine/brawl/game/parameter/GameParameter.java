package rip.mine.brawl.game.parameter;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import rip.mine.spartan.command.ParameterType;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GameParameter implements ParameterType<Game> {

    @NotNull
    @Override
    public List<String> tabComplete(@NotNull Player player, @NotNull Set<String> set, @NotNull String s) {
        return Brawl.getInstance().getGameHandler().getGames().stream().map(Game::getName).collect(Collectors.toList());
    }

    @Override
    public Game transform(@NotNull CommandSender commandSender, @NotNull String s) {
        Game game = Brawl.getInstance().getGameHandler().getGameByName(s);
        if(game == null) commandSender.sendMessage(ChatColor.RED + "There is no such game by the name of \"" + s + "\".");
        return game;
    }
}
