package rip.mine.brawl.listener;

import org.bukkit.metadata.FixedMetadataValue;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.kit.Kit;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.PlayerState;
import rip.mine.brawl.region.RegionUtil;
import rip.mine.brawl.region.select.Selection;
import rip.mine.brawl.timer.utils.PlayerTimer;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;

public class RegionListener implements Listener {

    @EventHandler
    public void onRegionMove(PlayerMoveEvent e) {
        Player player = e.getPlayer();
        KitPvPProfile kitPvPProfile = KitPvPProfile.getByUuid(player.getUniqueId());

        if(!RegionUtil.inSpawn(e.getTo())) {
            // Patch for kits that exploit Spawn - C0an
            Block block = player.getLocation().getBlock();
            if(player.hasMetadata("requireLand") && block != null && block.getRelative(BlockFace.DOWN) != null && block.getRelative(BlockFace.DOWN).getType() != Material.AIR) {
                player.removeMetadata("requireLand", Brawl.getInstance());
            }
        }

        if (e.getTo() != e.getFrom()) {
            if (RegionUtil.inSpawn(e.getTo()) && !RegionUtil.inSpawn(e.getFrom())) {
                if (PlayerTimer.isOnCooldown("pvpTag", player)) {
                    player.teleport(e.getFrom());
                    player.sendMessage(CC_SOUP.translate("&cYou cannot enter spawn while pvp-tagged."));
                    return;
                }

//                player.sendMessage(ChatColor.GOLD + "Entering: " + ChatColor.GREEN + "The Safezone");
                player.sendMessage((ChatColor.YELLOW + "Leaving:" + ChatColor.DARK_RED + " The Warzone" + ChatColor.YELLOW + ',' + ChatColor.YELLOW + " Entering: " + ChatColor.DARK_GREEN + "Safezone"));
                player.setMetadata("JumpDamage", new FixedMetadataValue(Brawl.getInstance(), null));
                kitPvPProfile.setPlayerState(PlayerState.SPAWN);
            } else if (RegionUtil.inSpawn(e.getFrom()) && !RegionUtil.inSpawn(e.getTo())) {
//                player.sendMessage(ChatColor.GOLD + "Entering: " + ChatColor.DARK_RED + "The Warzone");
                player.sendMessage(ChatColor.YELLOW + "Leaving:" + ChatColor.DARK_GREEN + " Safezone" + ChatColor.YELLOW + ',' + ChatColor.YELLOW + " Entering: " + ChatColor.DARK_RED + "The Warzone");
                kitPvPProfile.setPlayerState(PlayerState.FIGHTING);



                if (player.getGameMode() == GameMode.SURVIVAL) { //jump down & get kit if on survival
                    if (kitPvPProfile.getCurrentKit() == null) {
                        Kit kit;

                        player.sendMessage("previous kit -> " + (kitPvPProfile.getPreviousKit() == null ? "none" : kitPvPProfile.getPreviousKit().getName()));

                        if (kitPvPProfile.getPreviousKit() == null) {
                            kit = Brawl.getInstance().getKitHandler().getDefault();
                            player.sendMessage("using default kit lol");
                        } else {
                            kit = kitPvPProfile.getPreviousKit();
//                            kit = Brawl.getInstance().getKitHandler().getKitByName(kitPvPProfile.getPreviousKit().getName());
                            player.sendMessage("using good kit " + kit.getName());
                        }
                        kit.applyKit(player);
                        player.updateInventory();
                        kitPvPProfile.setCurrentKit(kit);
                    }
                }
            }
        }
    }


    @EventHandler
    public void onPlayerInteract(final PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        final ItemStack item = event.getItem();
        final Selection selection = Selection.createOrGetSelection(player);
        Block clicked = event.getClickedBlock();
        int location = 0;
        if (item != null && item.getType() == Selection.SELECTION_WAND.getType() && item.hasItemMeta() && item.getItemMeta().hasDisplayName() && item.getItemMeta().getDisplayName().contains("Selection Wand")) {
            if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                location = 2;
                selection.setPoint2(clicked.getLocation());
            } else if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
                location = 1;
                selection.setPoint1(clicked.getLocation());
            } else if (event.getAction() == Action.LEFT_CLICK_AIR) {
                location = 1;
                clicked = player.getEyeLocation().add(player.getLocation().getDirection()).getBlock();
            } else if (event.getAction() == Action.RIGHT_CLICK_AIR) {
                location = 2;
                clicked = player.getEyeLocation().add(player.getLocation().getDirection()).getBlock();
            }
            event.setCancelled(true);
            event.setUseItemInHand(Event.Result.DENY);
            event.setUseInteractedBlock(Event.Result.DENY);
            String message = ChatColor.YELLOW + ((location == 1) ? "First" : "Second") + " position set to " + ChatColor.LIGHT_PURPLE + "(" + clicked.getX() + ", " + clicked.getY() + ", " + clicked.getZ() + ")" + ChatColor.YELLOW + ".";
            if (selection.isFullObject()) {
                message = message + ChatColor.GRAY + " (" + selection.getCuboid().volume() + " blocks)";
            }
            player.sendMessage(message);
        }
    }
}
