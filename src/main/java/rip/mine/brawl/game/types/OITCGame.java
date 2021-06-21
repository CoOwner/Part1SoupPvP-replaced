package rip.mine.brawl.game.types;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.events.GameStartEvent;
import rip.mine.brawl.game.map.GameMap;
import rip.mine.brawl.game.map.GameMapHandler;
import rip.mine.brawl.game.states.GamePlayerState;
import rip.mine.brawl.game.states.GameState;
import rip.mine.brawl.util.PlayerUtil;
import lombok.Getter;
import net.minecraft.server.v1_7_R4.EntityLightning;
import net.minecraft.server.v1_7_R4.PacketPlayOutSpawnEntityWeather;
import org.bukkit.*;
import org.bukkit.craftbukkit.v1_7_R4.entity.CraftPlayer;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import rip.mine.spartan.util.PlayerUtils;
import rip.mine.spartan.util.TimeUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Getter
public class OITCGame extends Game {

    private GameState gameState;
    private HashMap<Player, Integer> killsMap;
    private HashMap<Player, Long> immunityMap;
    private int i;
    
    public OITCGame() {
        super("OITC", "One In The Chamber");
    }
    
    public void giveItems(Player player) {
        ItemStack item = new ItemStack(Material.BOW);
        ItemMeta meta = item.getItemMeta();
        meta.spigot().setUnbreakable(true);
        item.setItemMeta(meta);
        player.getInventory().addItem(item);
        item = new ItemStack(Material.WOOD_PICKAXE);
        meta = item.getItemMeta();
        meta.spigot().setUnbreakable(true);
        item.setItemMeta(meta);
        player.getInventory().addItem(item);
        player.getInventory().addItem(new ItemStack(Material.ARROW, 1));
        player.updateInventory();
    }
    
    @Override
    public void start() {
        this.gameState = GameState.STARTING;
        for (Chunk chunk : Brawl.getInstance().getRegionHandler().getRegion("event_oitc").getChunks()) {
            chunk.load();
        }
        this.killsMap = new HashMap<>();
        this.immunityMap = new HashMap<>();
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player = entry.getKey();
            player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
            if (entry.getValue() == GamePlayerState.ALIVE) {
                this.killsMap.put(player, 0);
                this.immunityMap.put(player, 0L);
                entry.getKey().getInventory().clear();
                this.giveItems(entry.getKey());
            }
        }
        this.i = 5;
        new BukkitRunnable() {
            public void run() {
                if (i == 0) {
                    startGame();
                    this.cancel();
                }
                switch (i) {
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5: {
                        for (Map.Entry<Player, GamePlayerState> entry : getPlayers().entrySet()) {
                            entry.getKey().playSound(entry.getKey().getLocation(), Sound.NOTE_PIANO, 1.0f, 1.0f);
                        }
                        broadcast(GameHandler.getPrefix() + ChatColor.YELLOW + "Event starting in " + ChatColor.LIGHT_PURPLE + TimeUtils.formatIntoDetailedString(i) + ChatColor.YELLOW + "...");
                        break;
                    }
                }
                i = i - 1;
            }
        }.runTaskTimer(Brawl.getInstance(), 20L, 20L);
    }
    
    public void startGame() {
        this.gameState = GameState.STARTED;
    }
    
    public void checkForWinner() {
        for (Map.Entry<Player, Integer> entry : this.killsMap.entrySet()) {
            Player entryPlayer = entry.getKey();
            Integer entryKills = entry.getValue();
            if (entryKills >= 20) {
                this.finish(entryPlayer);
            }
        }
    }
    
    public void respawn(Player player) {
        this.checkForWinner();
        if (this.gameState != GameState.STARTED) {
            return;
        }
        if (this.getPlayers().get(player) != GamePlayerState.ALIVE) {
            return;
        }
        Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
            if (this.getPlayers().get(player) == GamePlayerState.ALIVE) {
                player.getInventory().clear();
                player.teleport(this.getLocation());
                player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 60, 0));
                Bukkit.getScheduler().runTaskLater(Brawl.getInstance(), () -> {
                    if(this.getPlayers().get(player) == GamePlayerState.ALIVE) this.giveItems(player);
                }, 60L);
                this.immunityMap.put(player, System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(3L));
            }
        }, 4L);
    }
    
    @Override
    public void finish(Player player) {
        if (this.gameState == GameState.FINISHED) {
            return;
        }
        this.gameState = GameState.FINISHED;
        if (player != null) {
            this.winner = player;
            Bukkit.broadcastMessage(GameHandler.getPrefix() + player.getName() + ChatColor.YELLOW + " has won the event.");
        }
        else {
            Bukkit.broadcastMessage(GameHandler.getPrefix()+ ChatColor.RED + "Failed to find a winner.");
        }
        for (Map.Entry<Player, GamePlayerState> entry : this.getPlayers().entrySet()) {
            Player player2 = entry.getKey();
            if (entry.getValue() == GamePlayerState.ALIVE) {
                player2.getInventory().clear();
            }
            if (entry.getValue() == GamePlayerState.LEFT) {
                continue;
            }
            PlayerUtil.reset(player2);
            if (!Brawl.getInstance().getGameHandler().inSpectator(player2)) {
                continue;
            }
            Brawl.getInstance().getGameHandler().removeEventSpectator(player2);
        }
        this.getPlayers().clear();
        Brawl.getInstance().getGameHandler().destroy();
    }
    
    @Override
    public String getDescription() {
        return "One Shot, One Kill. Last man standing wins!";
    }
    
    @Override
    public List<String> getScoreboardEntries(Player player) {
        List<String> lines = new ArrayList<>();
        lines.add("&cEvent: &f" + this.getName());
        lines.add("&cPlayers: &f" + this.getPlayers(GamePlayerState.ALIVE).size() + "/" + this.getPlayers().size());
        if (this.i > 0) lines.add("&cStarting: &f" + this.i + "s");
        HashMap<Player, Integer> kills = new HashMap<>();
        for (Map.Entry<Player, Integer> entry : this.killsMap.entrySet()) {
            kills.put(entry.getKey(), entry.getValue());
        }
        LinkedHashMap<Player, Integer> sortedPlayerCount = sortByValues(kills);
        int index = 0;
        lines.add("&d&m");
        for (Map.Entry<Player, Integer> teamEntry : sortedPlayerCount.entrySet()) {
            if (++index > 5) break;
            lines.add(ChatColor.RED.toString() + index + ". " + teamEntry.getKey().getDisplayName() + "&c: &f" + teamEntry.getValue());
        }
        return lines;
    }
    
    private static LinkedHashMap<Player, Integer> sortByValues(HashMap<Player, Integer> map) {
        LinkedList<Map.Entry<Player, Integer>> list = new LinkedList<>(map.entrySet());
        list.sort((o1, o2) -> o2.getValue().compareTo(o1.getValue()));
        LinkedHashMap<Player, Integer> sortedHashMap = new LinkedHashMap<>();
        for (Map.Entry<Player, Integer> entry : list) {
            sortedHashMap.put(entry.getKey(), entry.getValue());
        }
        return sortedHashMap;
    }
    
    @Override
    public Integer getMaxPlayers() {
        return 50;
    }

    @Override
    public Material getIcon() {
        return Material.BOW;
    }
    
    @Override
    public boolean hasPermission(Player player) {
        return player.hasPermission("command.host");
    }

    @Override
    public boolean isTeamsGame() {
        return false;
    }

    @Override
    public Integer getTeamSize() {
        return null;
    }


    @Override
    public Location getLocation() {
        GameMapHandler gm = Brawl.getInstance().getGameHandler().getMapHandler();
        GameMap map = gm.getGameMap(this.getName().toUpperCase());
        return map.getLocations().get(Brawl.getInstance().getRandom().nextInt(map.getLocations().size()));
    }
    
    @Override
    public void spectator(Player player) {
        player.teleport(this.getLocation().add(0.0, 1.0, 0.0));
        this.getPlayers().put(player, GamePlayerState.SPECTATING);
    }
    
    @EventHandler
    public void onPlayerDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player)event.getEntity();
            Game game = Brawl.getInstance().getGameHandler().getRunningGame();
            if (game instanceof OITCGame && this.getPlayers().containsKey(player)) {
                Player damager = null;
                if (event.getDamager() instanceof Player) {
                    damager = (Player)event.getDamager();
                }
                else if (event.getDamager() instanceof Projectile) {
                    if (!(((Projectile)event.getDamager()).getShooter() instanceof Player)) {
                        return;
                    }
                    damager = (Player)((Projectile)event.getDamager()).getShooter();
                }
                if (this.gameState == GameState.FINISHED) {
                    event.setCancelled(true);
                }
                else if (event.getEntity() == damager) {
                    event.setCancelled(true);
                }
                else if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
                    event.setCancelled(true);
                }
                else if (this.getImmunityMap().get(player) > System.currentTimeMillis()) {
                    event.setCancelled(true);
                    if (event.getDamager() instanceof Player) {
                        ((Player)event.getDamager()).sendMessage(ChatColor.RED + player.getName() + " is still invincible.");
                    }
                }
                else if (event.getDamager() instanceof Player && this.getImmunityMap().get(event.getDamager()) > System.currentTimeMillis()) {
                    event.setCancelled(true);
                    ((Player)event.getDamager()).sendMessage(ChatColor.RED + "You cannot damage as invincibility is still enabled.");
                }
                else if (this.i > 0) {
                    event.setCancelled(true);
                }
                else if (event.getDamager() instanceof Arrow && ((Arrow)event.getDamager()).getShooter() instanceof Player) {
                    Player shooter = (Player)((Arrow)event.getDamager()).getShooter();
                    if (this.getImmunityMap().get(shooter) > System.currentTimeMillis()) {
                        shooter.sendMessage(ChatColor.RED + "You still have invincibility!");
                        event.setCancelled(true);
                    }
                    else if (event.getEntity() instanceof Player && this.getImmunityMap().get(player) > System.currentTimeMillis()) {
                        ((Player)event.getDamager()).sendMessage(ChatColor.RED + player.getName() + " is still invincible.");
                        event.setCancelled(true);
                    }
                    else {
                        event.setDamage(100.0);
                    }
                }
            }
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Game game = Brawl.getInstance().getGameHandler().getRunningGame();
        if (game instanceof OITCGame) {
            if (this.getPlayers().get(event.getEntity()) == GamePlayerState.DEAD) {
                return;
            }
            if (this.getPlayers().get(event.getEntity()) == GamePlayerState.LEFT) {
                return;
            }
            if (this.getPlayers(GamePlayerState.ALIVE).contains(event.getEntity()) && this.gameState == GameState.STARTED) {
                event.getDrops().clear();
                if (event.getEntity().getKiller() != null) {
                    this.addKill(event.getEntity().getKiller());
                    event.getEntity().getKiller().getInventory().addItem(new ItemStack(Material.ARROW));
                    event.getEntity().getKiller().updateInventory();
                    if (event.getEntity() instanceof CraftPlayer) {
                        PacketPlayOutSpawnEntityWeather entityWeather = new PacketPlayOutSpawnEntityWeather(new EntityLightning(((CraftPlayer)event.getEntity()).getHandle().getWorld(), event.getEntity().getLocation().getX(), event.getEntity().getLocation().getY(), event.getEntity().getLocation().getZ(), true));
                        Brawl.getInstance().getServer().getOnlinePlayers().stream().filter(p -> this.getPlayers().containsKey(event.getEntity()) && !this.getPlayers(GamePlayerState.LEFT).contains(event.getEntity())).forEach(p -> {
                            ((CraftPlayer)p).getHandle().playerConnection.sendPacket(entityWeather);
                        });
                    }
                    this.broadcast(GameHandler.getPrefix() + ChatColor.LIGHT_PURPLE + event.getEntity().getName() + ChatColor.GRAY + "[" + this.getKills(event.getEntity()) + ChatColor.GRAY + "]" + ChatColor.YELLOW + " killed by " + ChatColor.LIGHT_PURPLE + event.getEntity().getKiller().getName() + ChatColor.GRAY + "[" + this.getKills(event.getEntity().getKiller()) + ChatColor.GRAY + "]" + ChatColor.YELLOW + ".");
                }
                this.respawn(event.getEntity());
            }
        }
    }
    
    public void addKill(Player player) {
        this.killsMap.put(player, ((this.killsMap.get(player) != null) ? this.killsMap.get(player) : 0) + 1);
    }
    
    public void removeKill(Player player) {
        this.killsMap.put(player, (this.killsMap.get(player) > 0) ? (this.killsMap.get(player) - 1) : 0);
    }
    
    public int getKills(Player player) {
        return (this.killsMap.get(player) != null) ? this.killsMap.get(player) : 0;
    }

    @EventHandler
    public void onPlayerDeath(PlayerRespawnEvent event) {
        if (this.getPlayers(GamePlayerState.ALIVE).contains(event.getPlayer())) {
            event.setRespawnLocation(this.getLocation().add(0.0, 1.0, 0.0));
        }
    }
    
    @EventHandler
    public void onGameStart(GameStartEvent event) {
        if (event.getGame().getName() != this.getName()) {
            return;
        }
        for (Player player : event.getPlayers()) {
            if (player != null) {
                PlayerUtils.resetInventory(player, GameMode.SURVIVAL);
                this.getPlayers().put(player, GamePlayerState.ALIVE);
            }
        }
        this.start();
    }
    
    public boolean isWinner() {
        int players = this.getPlayers(GamePlayerState.ALIVE).size();
        return players <= 1;
    }
    
    @Override
    public void eliminate(Player player) {
        if (this.getPlayers(GamePlayerState.DEAD).contains(player)) {
            return;
        }
        if (this.gameState == GameState.ENDED) {
            return;
        }
        this.getPlayers().put(player, GamePlayerState.DEAD);
        this.broadcast(GameHandler.getPrefix() + player.getDisplayName() + ChatColor.YELLOW + " has been disqualified.");
        if (this.isWinner()) {
            this.finish(this.getPlayers(GamePlayerState.ALIVE).get(0));
        }
        else {
            this.eliminated(player);
            player.teleport(this.getLocation());
        }
    }

}
