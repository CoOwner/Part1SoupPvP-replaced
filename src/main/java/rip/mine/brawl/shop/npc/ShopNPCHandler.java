package rip.mine.brawl.shop.npc;

import rip.mine.brawl.Brawl;
import lombok.Getter;
import lombok.Setter;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.event.DespawnReason;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;

/**
 * Created by ScoreBoardAPI devscoreboardapi@gmail.com on 11/1/2020.
 */
public class ShopNPCHandler {

    private NPC shopTeller;
    @Getter
    @Setter
    private Location location;


    public ShopNPCHandler(Brawl kitPvP) {
        kitPvP.getServer().getPluginManager().registerEvents(new ShopNPCListener(), kitPvP);
    }

    public void spawnShopTeller(Location location) {
        if (shopTeller != null && shopTeller.isSpawned()) {
            return;
        }

        Chunk chunk = location.getChunk();

        if (!chunk.isLoaded()) {
            chunk.load();
        }

        this.shopTeller = CitizensAPI.getNPCRegistry().createNPC(EntityType.PLAYER, "ShopTeller");
        this.shopTeller.setProtected(true);
        this.shopTeller.data().setPersistent(NPC.PLAYER_SKIN_UUID_METADATA, "dripgodbrady"); // get players name from nameMC
        //this.shopTeller.data().setPersistent(NPC.PLAYER_SKIN_USE_LATEST, false);
        this.shopTeller.setName(ChatColor.GOLD + "Shop Teller");
        this.shopTeller.spawn(location.add(0.5, 0, 0.5));
    }

    public void despawnShopTeller() {
        if (shopTeller == null || !shopTeller.isSpawned()) {
            return;
        }

        shopTeller.despawn(DespawnReason.REMOVAL);
        shopTeller.destroy();
    }
}
