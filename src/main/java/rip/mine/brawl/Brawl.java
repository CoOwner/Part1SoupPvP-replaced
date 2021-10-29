package rip.mine.brawl;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoCredential;
import com.mongodb.ServerAddress;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import rip.mine.brawl.bounties.BountyManager;
import rip.mine.brawl.commands.params.WarpParameterType;
import rip.mine.brawl.database.FlatFileJsonDataHandler;
import rip.mine.brawl.deathmessage.DeathMessageHandler;
import rip.mine.brawl.game.Game;
import rip.mine.brawl.game.GameHandler;
import rip.mine.brawl.game.parameter.GameParameter;
import rip.mine.brawl.killstreak.KillStreakManager;
import rip.mine.brawl.kit.KitHandler;
import rip.mine.brawl.koth.KothManager;
import rip.mine.brawl.leaderboards.LeaderboardManager;
import rip.mine.brawl.leaderboards.npc.NPCHandler;
import rip.mine.brawl.leaderboards.npc.NPCListeners;
import rip.mine.brawl.listener.*;
import rip.mine.brawl.nametags.KitPvPNametagProvider;
import rip.mine.brawl.profile.KitPvPProfile;
import rip.mine.brawl.profile.ProfileManager;
import rip.mine.brawl.rating.Elo;
import rip.mine.brawl.region.RegionHandler;
import rip.mine.brawl.scoreboard.KitPvPScoreboardConfiguration;
import rip.mine.brawl.scoreboard.ScoreboardAnimation;
import rip.mine.brawl.shop.npc.ShopNPCHandler;
import rip.mine.brawl.tab.TabProvider;
import rip.mine.brawl.timer.TimerManager;
import rip.mine.brawl.util.CC_SOUP;
import rip.mine.brawl.util.PlayerUtil;
import rip.mine.brawl.warps.Warp;
import rip.mine.brawl.warps.WarpHandler;
import rip.mine.spartan.command.FrozenCommandHandler;
import rip.mine.spartan.nametag.FrozenNametagHandler;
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
    private GameHandler gameHandler;
    private WarpHandler warpHandler;
    private KillStreakManager killStreakManager;
    private ScoreboardAnimation scoreboardAnimation;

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
        this.killStreakManager = new KillStreakManager(this);
        this.kothManager.loadKoths();
        this.npcHandler = new NPCHandler(this);
        this.gameHandler = new GameHandler();
        this.random = new Random();
        this.warpHandler = new WarpHandler(this);

        System.out.println("Loading!");

        this.scoreboardAnimation = new ScoreboardAnimation(this, 5L);

        System.out.println("Loaded animation!");

        Brawl.flatFileJsonDataHandler.loadRegions();

        //Clans.instance.setMetaFetcher(new KitPvPMetaFetcher());
        FrozenCommandHandler.registerAll(this);
        FrozenScoreboardHandler.setConfiguration(KitPvPScoreboardConfiguration.create());
        FrozenNametagHandler.registerProvider(new KitPvPNametagProvider());
//        FrozenTabHandler.setLayoutProvider(new TabProvider());
        FrozenCommandHandler.registerParameterType(Game.class, new GameParameter());
        FrozenCommandHandler.registerParameterType(Warp.class, new WarpParameterType());

        DeathMessageHandler.init();
        optimize();

//        new WaterTask().runTaskTimer(this, 1L, 1L);
        AtomicInteger alertIndex = new AtomicInteger(0);
//        Bukkit.getScheduler().runTaskTimer(this, () -> {
//            FancyMessage message = new FancyMessage("")
//                    .then("").color(ChatColor.GRAY);
//
//            if (alertIndex.get() == 0) {
//                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Use ").color(ChatColor.YELLOW)
//                        .then("/crew").color(ChatColor.GOLD).suggest("/crew").formattedTooltip(new FancyMessage("Click to view crew help").color(ChatColor.YELLOW))
//                        .then(" to create a crew and chat with your friends across servers!").color(ChatColor.YELLOW);
//
//                alertIndex.incrementAndGet();
//            } else if (alertIndex.get() == 1) {
//                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Need help? Use ").color(ChatColor.YELLOW)
//                        .then("/request").color(ChatColor.GOLD).suggest("/request").formattedTooltip(new FancyMessage("Click to request help").color(ChatColor.YELLOW))
//                        .then(" or connect to ").color(ChatColor.YELLOW)
//                        .then("discord.mine.rip").color(ChatColor.GOLD)
//                        .then("!").color(ChatColor.YELLOW);
//
//                alertIndex.incrementAndGet();
//            } else if (alertIndex.get() == 2) {
//                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Use ").color(ChatColor.YELLOW)
//                        .then("/report").color(ChatColor.GOLD).suggest("/report").formattedTooltip(new FancyMessage("Click to report a player").color(ChatColor.YELLOW))
//                        .then(" to report players breaking the rules!").color(ChatColor.YELLOW);
//
//                alertIndex.incrementAndGet();
//            } else if (alertIndex.get() == 3) {
//                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Do you think you can compete with the best? Check out our leaderboards on ").color(ChatColor.YELLOW)
//                        .then("mine.rip").color(ChatColor.GOLD).link("https://www.mine.rip").formattedTooltip(new FancyMessage("Click to view our website").color(ChatColor.YELLOW))
//                        .then(" or in spawn!").color(ChatColor.YELLOW);
//
//                alertIndex.incrementAndGet();
//            } else if (alertIndex.get() == 4) {
//                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Follow our twitter for server updates and giveaways ").color(ChatColor.YELLOW)
//                        .then("@MineRIPNET").color(ChatColor.GOLD).link("https://www.twitter.com/PlayMineRIP").formattedTooltip(new FancyMessage("Click to view our twitter").color(ChatColor.YELLOW));
//
//                alertIndex.incrementAndGet();
//            } else if (alertIndex.get() == 5) {
//                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Join our discord for server announcements and giveaways: ").color(ChatColor.YELLOW)
//                        .then("https://discord.gg/8Bw8xMruYW").color(ChatColor.GOLD).link("https://discord.gg/8Bw8xMruYW").formattedTooltip(new FancyMessage("Click to join our discord").color(ChatColor.YELLOW));
//
//                alertIndex.incrementAndGet();
//
////            } else if (alertIndex.get() == 6) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Learn to pot or disconnect!").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 7) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Useful commands: /shop, settings, /tpm, /ks, /stats, /top10, /report").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 8) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Join our discord for server announcements and giveaways: ").color(ChatColor.YELLOW)
////                        .then("https://discord.gg/8Bw8xMruYW").color(ChatColor.GOLD).link("https://discord.gg/8Bw8xMruYW").formattedTooltip(new FancyMessage("Click to join our discord").color(ChatColor.YELLOW));
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 9) {
////                message.then("TIP: ").color(ChatColor.GOLD).then("Use").color(ChatColor.YELLOW).then(" /warps ").color(ChatColor.WHITE).then("to see a list of warps").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 10) {
////                message.then("TIP: ").color(ChatColor.GOLD).then("Join our teamspeak:").color(ChatColor.YELLOW).then(" ts.mine.rip").color(ChatColor.WHITE);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 11) {
////                message.then("TIP: ").color(ChatColor.GOLD).then("PRO").color(ChatColor.YELLOW).then(" and ").color(ChatColor.WHITE).then("Epic ").color(ChatColor.WHITE).then(" rank have the ability to host events").color(ChatColor.WHITE);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 12) {
////                message.then("[").color(ChatColor.GRAY).then("$").color(ChatColor.GREEN).then("] ").color(ChatColor.GRAY).then("Donate for Private Warps, Kits, and more @").color(ChatColor.YELLOW).then(" store.mine.rip").color(ChatColor.GREEN);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 13) {
////                message.then("WARNING!").color(ChatColor.RED).then(" Butterfly clicking is at ").color(ChatColor.YELLOW).then("YOUR OWN").color(ChatColor.RED).then(" risk. Punishments are a possibility").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 14) {
////                message.then("TIP: ").color(ChatColor.GOLD).then("Vortex way too OP? Learn how to counter it or disconnect").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 15) {
////                message.then("TIP: ").color(ChatColor.GOLD).then("Learn how to stomp or disconnect.").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 16) {
////                message.then("NEW WARPS! ").color(ChatColor.GREEN).then("FPS, 1v1,").color(ChatColor.AQUA).then(" Come test!").color(ChatColor.GRAY);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 17) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Use ").color(ChatColor.YELLOW).then(" /kits ").color(ChatColor.GREEN).then("for a list of kits and their abilities").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 18) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Soups heal").color(ChatColor.YELLOW).then(" 3.5 ").color(ChatColor.RED).then("hearts").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 19) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("You can spend your credits in the").color(ChatColor.YELLOW).then(" /shop").color(ChatColor.LIGHT_PURPLE).color(ChatColor.ITALIC);
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 20) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Use").color(ChatColor.YELLOW).then(" /chest ").color(ChatColor.LIGHT_PURPLE).color(ChatColor.ITALIC).then("to store your killstreak and shop items!").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
////
////
////            } else if (alertIndex.get() == 21) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Tired of FFA? Join 1v1 warps by doing ").then(" /warp (name)").color(ChatColor.GRAY).color(ChatColor.ITALIC); //it's supposed to be "Tired of FFA? Join /1v1
////
////                alertIndex.incrementAndGet();
////
////            } else if (alertIndex.get() == 22) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Freezing your minecraft in or out of events is ").then("bannable").color(ChatColor.RED).then(".").color(ChatColor.GRAY);
////
////                alertIndex.incrementAndGet();
////
////
////            } else if (alertIndex.get() == 24) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("Our forums are now up, type").color(ChatColor.YELLOW).then(" /register ").color(ChatColor.DARK_AQUA).then("to join!").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
//
//
////            } else if (alertIndex.get() == 25) {
////                message.then("[").color(ChatColor.GRAY).then("TIP").color(ChatColor.GOLD).then("] ").color(ChatColor.GRAY).then("You can use the items in your hotbar to duel people in /1v1!").color(ChatColor.YELLOW);
////
////                alertIndex.incrementAndGet();
//            } else {
//                message.then("Want to support the server? Buy a rank and get cool perks on ").color(ChatColor.YELLOW)
//                        .then("store.mine.rip").color(ChatColor.GOLD).link("https://store.mine.rip").formattedTooltip(new FancyMessage("Click to view our store").color(ChatColor.YELLOW))
//                        .then("!").color(ChatColor.YELLOW);
//
//                alertIndex.set(0);
//            }
//
//            for (Player player : Bukkit.getOnlinePlayers()) {
//                player.sendMessage("");
//                message.send(player);
//                player.sendMessage("");
//            }
//        }, 2 * 60 * 20L, 2 * 60 * 20L);

        Bukkit.getScheduler().scheduleAsyncRepeatingTask(Brawl.getInstance(), () -> {
            //long start = System.currentTimeMillis();

            PlayerUtil.getOnlinePlayers().forEach(player -> {
                //profileManager.getProfile(player.getUniqueId()).save();
                KitPvPProfile.getByPlayer(player).save();

            });

            //long finish = System.currentTimeMillis() - start;
            //Bukkit.broadcastMessage(CC_SOUP.translate("&e&l[MineRIP] &eSaved &d" + KitPvPProfile.getProfiles().size() + " &estats to database in &d" + finish + "ms&e."));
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
        this.kothManager.saveKoths();

        Brawl.flatFileJsonDataHandler.saveRegions();

        instance = null;
        warpHandler.save();
        clearEntities();

        for (KitPvPProfile kitPvPProfile : KitPvPProfile.getProfiles()) {
            kitPvPProfile.save();
        }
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
        pm.registerEvents(new SpawnListener(), this);
        //pm.registerEvents(new KillStreakListener(), this); // NO MORE CAUSE MOVED TO DEATHLISTENER!
        pm.registerEvents(new BountyListener(), this);
        pm.registerEvents(new StrengthNerfListener(), this);
        pm.registerEvents(new PreventionListener(), this);
        pm.registerEvents(new DeathListener(), this);
        pm.registerEvents(new RegionListener(), this);
        pm.registerEvents(new GlobalListeners(), this);
        pm.registerEvents(new NPCListeners(this), this);
        pm.registerEvents(new RefillSignListener(), this);
//        pm.registerEvents(new SecurityListener(), this);
        pm.registerEvents(new ElevatorSignListener(), this);
        pm.registerEvents(new LaunchPadListener(), this);
        pm.registerEvents(new ResetInventoryListener(), this);
        pm.registerEvents(new RepairSignListener(), this);
        pm.registerEvents(new KitListener(), this);
        pm.registerEvents(new GameListener(), this);
        pm.registerEvents(new VoidGlitchFixListener(), this);
        pm.registerEvents(new ConnectListener(), this);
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
