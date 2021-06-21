package rip.mine.brawl.deathmessage;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.deathmessage.listeners.DamageListener;
import rip.mine.brawl.deathmessage.objects.Damage;
import rip.mine.brawl.deathmessage.trackers.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeathMessageHandler {

    private static final Map<String, List<Damage>> damage = new HashMap<>();

    public static void init() {
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new DamageListener(), Brawl.getInstance());

        Brawl.getInstance().getServer().getPluginManager().registerEvents(new GeneralTracker(), Brawl.getInstance());
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new PVPTracker(), Brawl.getInstance());
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new EntityTracker(), Brawl.getInstance());
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new FallTracker(), Brawl.getInstance());
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new ArrowTracker(), Brawl.getInstance());
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new VoidTracker(), Brawl.getInstance());
        Brawl.getInstance().getServer().getPluginManager().registerEvents(new BurnTracker(), Brawl.getInstance());
    }

    public static List<Damage> getDamage(Player player) {
        return (damage.get(player.getName()));
    }

    public static void addDamage(Player player, Damage addedDamage) {
        if (!damage.containsKey(player.getName())) {
            damage.put(player.getName(), new ArrayList<>());
        }

        List<Damage> damageList = damage.get(player.getName());

        while (damageList.size() > 30) {
            damageList.remove(0);
        }

        damageList.add(addedDamage);
    }

    public static void clearDamage(Player player) {
        damage.remove(player.getName());
    }
}