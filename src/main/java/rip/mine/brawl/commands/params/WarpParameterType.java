package rip.mine.brawl.commands.params;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.warps.Warp;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;
import rip.mine.spartan.command.ParameterType;

public class WarpParameterType implements ParameterType<Warp> {

    @Override
    public Warp transform(CommandSender commandSender, String s) {
        Warp warp = Brawl.getInstance().getWarpHandler().getWarp(s.replace(" ", "").toLowerCase());
        if(warp != null) {
            return warp;
        }

        commandSender.sendMessage(ChatColor.RED + "No warp '" + s + "' could be found.");
        return null;
    }

    @Override
    public List<String> tabComplete(Player player, Set<String> set, String s) {
        List<String> tab = new ArrayList<>();

        Brawl.getInstance().getWarpHandler().getWarps().keySet()
                .stream().filter(warp -> StringUtil.startsWithIgnoreCase(warp, s))
                .map(warp -> warp.replace(" ", ""))
                .collect(Collectors.toCollection(() -> tab));
        return tab;
    }
}
