package rip.mine.brawl.kit;

import rip.mine.brawl.Brawl;
import rip.mine.spartan.util.ClassUtils;
import rip.mine.brawl.kit.type.defaults.PvP;
import lombok.Getter;
import org.bukkit.Bukkit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KitHandler {
    @Getter
    private final List<Kit> kits = new ArrayList<>();

    public KitHandler() {
        loadKits();
    }

    @SuppressWarnings("unchecked")
    public void loadKits() {
        try {
            for (Class kitClass : ClassUtils.getClassesInPackage(Brawl.getInstance(), "rip.mine.brawl.kit.type.defaults")) {
                if (Kit.class.isAssignableFrom(kitClass)) {
                    Kit kit = (Kit) kitClass.newInstance();
                    kit.setup();

                    kits.add(kit);

                    Bukkit.getPluginManager().registerEvents(kit, Brawl.getInstance());
                }
            }
            Collections.sort(kits);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        try {
            for (Class kitClass : ClassUtils.getClassesInPackage(Brawl.getInstance(), "rip.mine.brawl.kit.type.additions")) {
                if (Kit.class.isAssignableFrom(kitClass)) {
                    Kit kit = (Kit) kitClass.newInstance();
                    kit.setup();

                    kits.add(kit);

                    Bukkit.getPluginManager().registerEvents(kit, Brawl.getInstance());
                }
            }
            Collections.sort(kits);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public Kit getById(int id) {
        return kits.stream().filter(k -> k.getId() == id).findAny().orElse(null);
    }

    public Kit getKitByName(String string) {
        return kits.stream().filter(k -> k.getName().equalsIgnoreCase(string)).findAny().orElse(null);
    }

    public Kit getKitByClass(Class<? extends Kit> clazz) {
        return kits.stream().filter(kit -> clazz.isAssignableFrom(kit.getClass())).findAny().orElse(null);
    }

    public Kit getDefault() {
        return getKitByClass(PvP.class);
    }
}
