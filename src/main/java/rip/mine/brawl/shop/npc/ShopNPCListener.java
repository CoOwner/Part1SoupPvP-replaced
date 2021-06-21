package rip.mine.brawl.shop.npc;

import rip.mine.brawl.Brawl;
import rip.mine.brawl.shop.menu.InitialShopMenu;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/1/2020.
 */
public class ShopNPCListener implements Listener {

    @EventHandler
    public void onNPCInteractEvent(NPCRightClickEvent event) {
        if (event.getNPC().getName().equalsIgnoreCase(ChatColor.DARK_RED + "ShopTeller")) {
            new InitialShopMenu().openMenu(event.getClicker());
        }
    }

    @EventHandler
    public void onChunk(ChunkUnloadEvent event) {
        if (Brawl.getInstance().getShopNPCHandler().getLocation() != null) {
            Location location = Brawl.getInstance().getShopNPCHandler().getLocation();
            int x = location.getChunk().getX(), z = location.getChunk().getZ();
            if (event.getChunk().getX() == x && event.getChunk().getZ() == z) {
                Brawl.getInstance().getLogger().info("[Blackmarket] Cancelled unloading chunk at " + event.getChunk().toString());
                event.setCancelled(true);
            }
        }
    }
}
