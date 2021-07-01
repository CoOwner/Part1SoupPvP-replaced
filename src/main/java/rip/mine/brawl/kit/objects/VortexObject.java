package rip.mine.brawl.kit.objects;

import rip.mine.brawl.Brawl;
import org.bukkit.ChatColor;
import org.bukkit.Effect;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class VortexObject {
    private final Player owner;
    private final Location loc;
    private final Item i;
    private int clock;

    public VortexObject(final Player owner, final Location l, final Item i) {
        this.clock = 100;
        this.owner = owner;
        this.loc = l;
        this.i = i;
        new BukkitRunnable() {
            public void run() {
                VortexObject.this.tick();
                VortexObject.this.clock--;
                if (VortexObject.this.clock <= 0) {
                    this.cancel();
                }
            }
        }.runTaskTimer(Brawl.getInstance(), 2L, 2L);
    }

    private void tick() {
        this.loc.getWorld().spigot().playEffect(this.loc, Effect.LARGE_SMOKE, 0, 0, 0.35f, 0.35f, 0.35f, 0.0f, 20, 40);
        for (final Entity s : this.i.getNearbyEntities(4.0, 4.0, 4.0)) {
            if (!(s instanceof Player)) {
                continue;
            }

            /*
            Clan clan = Clans.instance.getClanHandler().getByPlayer(owner.getUniqueId());
            if (clan != null) {
                if (!clan.getMembers().containsKey(s.getUniqueId())) {
                    continue;
                }
            }*/

            if (((Player) s).getGameMode() == GameMode.CREATIVE) {
                continue;
            }

            if (s.getLocation().distance(this.loc) < 3.0) {
                continue;
            }
            if (this.owner.getUniqueId() == s.getUniqueId()) {
                continue;
            }
            s.setVelocity(this.i.getLocation().toVector().subtract(s.getLocation().toVector()).multiply(0.2).add(new Vector(0.0, 0.2, 0.0)));
            ((Player) s).sendMessage(ChatColor.DARK_GRAY + "You have been sucked into a black hole!");
            ((Player) s).addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 10, 10));
        }
        for (final Entity s : this.i.getNearbyEntities(1.0, 1.0, 1.0)) {
            if (this.owner.getUniqueId() != s.getUniqueId()) {
                if (!(s instanceof Damageable)) {
                    continue;
                }
                ((Damageable) s).damage(1.0);
            }
        }
    }
}
