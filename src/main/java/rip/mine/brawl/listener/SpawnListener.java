package rip.mine.brawl.listener;

import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.commands.GameCommand;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.kit.randomizer.KitRandomizerMenu;
import rip.mine.brawl.leaderboards.menu.LeaderboardCategories;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.stats.StatsMenu;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.shop.menu.InitialShopMenu;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.Items;

/**
 * Created by Chris
 * Date: 22/03/2020
 * Time: 14:16
 */
public class SpawnListener implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Player p = e.getPlayer();
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(p.getUniqueId());
        ItemStack item = e.getItem();
        // Wrap a if statement to see if they're in spawn just around the item checks

        if (item != null) {
            if (item.equals(Items.getKitSelector())) {
                new KitRandomizerMenu(p).openMenu(p);
                //new KitSelectMenu().openMenu(p);
            } else if (item.equals(Items.getStats(p))) {
                new StatsMenu(KitPvPProfile.getByUuid(p.getUniqueId())).openMenu(p);
            } else if (item.equals(Items.getLeaderboards())) {
                new LeaderboardCategories().openMenu(p);
            } else if (item.equals(Items.getShop())) {
                new InitialShopMenu().openMenu(p);
            } else if (item.equals(Items.getPrivateVault())) {
                p.openInventory(p.getEnderChest());
            } else if (item.equals(Items.getPreviousKit(p))) {
                if (kitPvPProfile.getPreviousKit() != null) {
                    Kit kit = Brawl.getInstance().getKitHandler().getKitByName(kitPvPProfile.getPreviousKit().getName());
                    kit.applyKit(p);
                    p.updateInventory();
                    kitPvPProfile.setCurrentKit(kit);
                }
            } else if (item.equals(Items.getEventHost())) {
                if (!p.hasPermission("command.host")) {
                    p.sendMessage(ChatColor.RED + "You don't have access, purchase this at store.mine.rip");
                    return;
                }
                GameCommand.game(p);
            }
        }
    }

    @EventHandler
    public void onEnderchestInteract(final PlayerInteractEvent e) {
        final Player p = e.getPlayer();
        if (e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getClickedBlock().getType() == Material.ENDER_CHEST) {
            if (!p.hasPermission("kitpvp.enderchest")) {
                e.setCancelled(true);
                p.sendMessage(CC_SOUP.translate("&cPurchase the enderchest perk via /shop."));
            }
        }
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e) {
        if(e.getWhoClicked().getGameMode() != GameMode.CREATIVE && e.getClickedInventory() instanceof CraftingInventory) {
            e.setCancelled(true);
            return;
        }

        ItemStack item = e.getCurrentItem();
        boolean inSpawn = RegionUtil.inSpawn(e.getWhoClicked().getLocation());
        if (inSpawn) {
            if (e.getInventory() != null && item != null) {
                if (item.equals(Items.getKitSelector()) || item.equals(Items.getPreviousKit((Player) e.getWhoClicked())) || item.equals(Items.getStats((Player) e.getWhoClicked())) || item.equals(Items.getLeaderboards()) || item.equals(Items.getEventHost()) || item.equals(Items.getShop()) || item.equals(Items.getPrivateVault())) {
                    e.setCancelled(true);
                }
            }
        }
    }

    @EventHandler
    public void onItemDrop(PlayerDropItemEvent e) {
        Item item = e.getItemDrop();

        if (item != null) {
            if (item.equals(Items.getKitSelector()) || item.equals(Items.getPreviousKit(e.getPlayer())) || item.equals(Items.getStats(e.getPlayer())) || item.equals(Items.getLeaderboards()) || item.equals(Items.getEventHost()) || item.equals(Items.getShop())) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onPlayerFall(EntityDamageEvent event) {
        boolean inSpawn = RegionUtil.inSpawn(event.getEntity().getLocation());

        if (inSpawn) {
            event.setCancelled(true);
            return;
        }

        if (event.getCause() == EntityDamageEvent.DamageCause.FALL && event.getEntity().hasMetadata("JumpDamage")) {
            event.setCancelled(true);
            event.getEntity().removeMetadata("JumpDamage", Brawl.getInstance());
        }
    }
}
