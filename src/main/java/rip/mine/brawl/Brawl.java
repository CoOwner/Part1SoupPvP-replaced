package rip.mine.brawl;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoDatabase;
import rip.mine.brawl.bounties.BountyManager;
import rip.mine.brawl.commands.params.WarpParameterType;
import rip.mine.brawl.database.FlatFileJsonDataHandler;
import rip.mine.brawl.deathmessage.DeathMessageHandler;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.arena.ArenaHandler;
import rip.mine.brawl.game.parameter.GameParameter;
import rip.mine.brawl.kit.KitHandler;
import rip.mine.brawl.koth.KothManager;
import rip.mine.brawl.leaderboards.LeaderboardManager;
import rip.mine.brawl.leaderboards.npc.NPCHandler;
import rip.mine.brawl.leaderboards.npc.NPCListeners;
import rip.mine.brawl.listener.*;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.ProfileManager;
import rip.mine.brawl.rating.Elo;
import rip.mine.brawl.region.RegionHandler;
import rip.mine.brawl.scoreboard.KitPvPScoreboardConfiguration;
import rip.mine.brawl.shop.npc.ShopNPCHandler;
import rip.mine.brawl.tab.TabProvider;
import rip.mine.brawl.timer.TimerManager;
import rip.mine.brawl.util.CC;
import rip.mine.brawl.util.PlayerUtil;
import rip.mine.brawl.warps.Warp;
import rip.mine.brawl.warps.WarpHandler;
import lombok.Getter;
import mkremins.fanciful.FancyMessage;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import rip.mine.bridge.shared.profile.Profile;
import rip.mine.spartan.command.FrozenCommandHandler;
import rip.mine.spartan.scoreboard.FrozenScoreboardHandler;
import rip.mine.spartan.tab.FrozenTabHandler;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created by Chris
 * Date: 16/03/2020
 * Time: 22:29
 */
@Getter
public class Brawl extends JavaPlugin {

    @Getter private static Brawl instance;
    @Getter private static FlatFileJsonDataHandler flatFileJsonDataHandler;

    private MongoDatabase mongoDatabase;
    private ProfileManager profileManager;
    private Elo elo;
    private RegionHandler regionHandler;
    private NPCHandler npcHandler;
    private KothManager kothManager;
    private KitHandler kitHandler;
    private Random random;
    private ShopNPCHandler shopNPCHandler;
    private ArenaHandler arenaHandler;
    private GameHandler gameHandler;
    private WarpHandler warpHandler;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        loadMongo();

        for (Player player : Bukkit.getOnlinePlayers()) {
            new KitPvPProfile(player.getUniqueId());
        }

        this.profileManager = new ProfileManager();

        registerManagersAndBasics();

        this.elo = new Elo();
        this.regionHandler = new RegionHandler();
        this.kothManager = new KothManager(this);
        this.kitHandler = new KitHandler();
        this.kothManager.loadKoths();
        this.npcHandler = new NPCHandler(this);
        this.arenaHandler = new ArenaHandler();
        this.gameHandler = new GameHandler();
        this.random = new Random();
        this.warpHandler = new WarpHandler(this);

        Brawl.flatFileJsonDataHandler.loadRegions();

        //Clans.instance.setMetaFetcher(new KitPvPMetaFetcher());
        FrozenCommandHandler.registerAll(this);
        FrozenScoreboardHandler.setConfiguration(KitPvPScoreboardConfiguration.create());
//        FrozenNametagHandler.registerProvider(new KitPvPNametagProvider());
        FrozenTabHandler.setLayoutProvider(new TabProvider());
        FrozenCommandHandler.registerParameterType(Game.class, new GameParameter());
        FrozenCommandHandler.registerParameterType(Warp.class, new WarpParameterType());

        DeathMessageHandler.init();
        optimize();

//        new WaterTask().runTaskTimer(this, 1L, 1L);
        AtomicInteger index = new AtomicInteger(0);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            FancyMessage message = new FancyMessage("TIP: ").color(ChatColor.GOLD);

            if (index.get() == 0) {
                message.then("Don't like the server? Knockback sucks? ").color(ChatColor.GRAY)
                        .then("[Click Here]").color(ChatColor.GREEN).command("/showmethedoor").tooltip(ChatColor.GREEN + ":)");

                index.set(0);
            } else {
                message.then("Learn to stomp or disconnect.").color(ChatColor.GRAY);

                index.incrementAndGet();
            }

            for (Player player : Bukkit.getOnlinePlayers()) {
                message.send(player);
            }
        }, 5 * 60 * 20L, 5 * 60 * 20L);

        Bukkit.getScheduler().scheduleAsyncRepeatingTask(Brawl.getInstance(), () -> {
            long start = System.currentTimeMillis();

            PlayerUtil.getOnlinePlayers().forEach(player -> {
                profileManager.getProfile(player.getUniqueId()).save();
                KitPvPProfile.getByPlayer(player).save();

            });

            long finish = System.currentTimeMillis() - start;
            Bukkit.broadcastMessage(CC.translate("&e&l[MineRIP] &eSaved &d" + KitPvPProfile.getProfiles().size() + " &estats to Mongo database in &d" + finish + "ms&e."));
        }, 20 * 200L, 20 * 200L);

        if (getConfig().getBoolean("shop.enabled", false)) {
            this.shopNPCHandler = new ShopNPCHandler(this);
            String[] location = getConfig().getString("shop.location").split(",");
            Double[] locationNumbers = Arrays.stream(location).map(Double::parseDouble).toArray(Double[]::new);
            this.shopNPCHandler.setLocation(new Location(getServer().getWorld("world"), locationNumbers[0], locationNumbers[1], locationNumbers[2]));
        }
    }


    @Override
    public void onDisable() {
        for (KitPvPProfile kitPvPProfile : KitPvPProfile.getProfiles()) {
            kitPvPProfile.save();
        }

        this.kothManager.saveKoths();

        Brawl.flatFileJsonDataHandler.saveRegions();

        //instance = null;
        warpHandler.save();
        clearEntities();
    }

    private void registerManagersAndBasics() {
        new LeaderboardManager(this);
        new BountyManager(this);
        new TimerManager(this);
        registerListeners();
    }

    private void clearEntities() {
        int removed = 0;

        for (World world : getServer().getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Player || entity instanceof Hanging) {
                    continue;
                }

                entity.getLocation().getChunk().load();
                entity.remove();
                removed++;
            }
        }

        getLogger().info("Removed " + removed + " entities.");
    }

    private void registerListeners() {
        PluginManager pm = this.getServer().getPluginManager();
        pm.registerEvents(new ConnectListener(), this);
        pm.registerEvents(new SpawnListener(), this);
        pm.registerEvents(new DeathListener(), this);
        //pm.registerEvents(new KillStreakListener(), this);
        pm.registerEvents(new BountyListener(), this);
        pm.registerEvents(new StrengthNerfListener(), this);
        pm.registerEvents(new PreventionListener(), this);
        pm.registerEvents(new RegionListener(), this);
        pm.registerEvents(new GlobalListeners(), this);
        pm.registerEvents(new NPCListeners(this), this);
        pm.registerEvents(new RefillSignListener(), this);
        pm.registerEvents(new ElevatorSignListener(), this);
        pm.registerEvents(new LaunchPadListener(), this);
        pm.registerEvents(new ResetInventoryListener(), this);
        pm.registerEvents(new RepairSignListener(), this);
        pm.registerEvents(new KitListener(), this);
        pm.registerEvents(new GameListener(), this);
        pm.registerEvents(new VoidGlitchFixListener(), this);
    }

    private void optimize() {
        Bukkit.getWorlds().get(0).setDifficulty(Difficulty.EASY);
//        Bukkit.getWorlds().get(0).setGameRuleValue("doMobSpawning", "false");

//        Arrays.asList("sumo").forEach(name -> {
//            if(Bukkit.getWorld(name) == null) {
//                WorldCreator creator = new WorldCreator(name);
//                creator.type(WorldType.FLAT);
//                creator.generator("2;0;1;");
//
//                World world = creator.createWorld();
//                world.setGameRuleValue("doMobSpawning", "false");
//                world.setDifficulty(Difficulty.EASY);
//            }
//            else {
//                Bukkit.unloadWorld(name, false);
//                Bukkit.getScheduler().runTaskLater(this, () ->
//                        {
//                            try {
//                                FileUtils.deleteDirectory(Bukkit.getWorld(name).getWorldFolder());
//                            } catch (IOException e) {
//                                e.printStackTrace();
//                            }
//                        }, 40L);
//            }
//        });

        Bukkit.getWorlds().forEach(world -> world.getEntities().forEach(Entity::remove));

    }

    private void loadMongo() {
        if (getConfig().getBoolean("MONGO.AUTHENTICATION.ENABLED")) {
            mongoDatabase = new MongoClient(
                    new ServerAddress(
                            getConfig().getString("MONGO.HOST"),
                            getConfig().getInt("MONGO.PORT")
                    ),
                    MongoCredential.createCredential(
                            getConfig().getString("MONGO.AUTHENTICATION.USERNAME"),
                            "admin", getConfig().getString("MONGO.AUTHENTICATION.PASSWORD").toCharArray()
                    ),
                    MongoClientOptions.builder().build()
            ).getDatabase("KitPvP");
        } else {
            mongoDatabase = new MongoClient(getConfig().getString("MONGO.HOST"), getConfig().getInt("MONGO.PORT"))
                    .getDatabase("KitPvP");
        }
    }

    static {
        Brawl.flatFileJsonDataHandler = new FlatFileJsonDataHandler();
    }
}
