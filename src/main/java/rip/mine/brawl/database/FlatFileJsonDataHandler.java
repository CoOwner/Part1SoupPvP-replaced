package rip.mine.brawl.database;

import com.mongodb.BasicDBList;
import com.mongodb.BasicDBObject;
import rip.mine.brawl.Brawl;
import rip.mine.brawl.region.Region;
import net.minecraft.util.org.apache.commons.io.FileUtils;
import org.bson.json.JsonMode;
import org.bson.json.JsonWriterSettings;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FlatFileJsonDataHandler {
    private final Map<UUID, BasicDBObject> loaded;

    public FlatFileJsonDataHandler() {
        this.loaded = new HashMap<>();
    }

    public void loadRegions() {
        try {
            final File rg = this.getRegionFile();
            final String paylaod = FileUtils.readFileToString(rg);
            if (!paylaod.isEmpty()) {
                final BasicDBObject data = BasicDBObject.parse(paylaod);
                final BasicDBList list = (BasicDBList) data.get("regions");
                for (final Object obj : list) {
                    final Region reg = new Region((BasicDBObject) obj);
                    Brawl.getInstance().getRegionHandler().addRegion(reg);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void saveRegions() {
        try {
            final File rg = this.getRegionFile();
            final BasicDBObject regions = new BasicDBObject();
            final BasicDBList list = new BasicDBList();
            for (final Region reg : Brawl.getInstance().getRegionHandler().getRegions()) {
                (list).add(reg.toJSON());
            }
            FileUtils.writeStringToFile(rg, regions.append("regions", list).toJson(new JsonWriterSettings(JsonMode.SHELL, true)));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private File getRegionFile() throws IOException {
        final File dataFolder = new File("kitpvp_flatfile");
        dataFolder.mkdirs();
        final File regionsFile = new File(dataFolder + File.separator + "regions.json");
        if (!regionsFile.exists()) {
            regionsFile.createNewFile();
        }
        return regionsFile;
    }
}
