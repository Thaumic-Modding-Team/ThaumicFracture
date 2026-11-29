package mod.emt.thaumicfracture.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.config.objects.MaterialCopyObject;
import mod.emt.thaumicfracture.config.objects.OreGenObject;
import mod.emt.thaumicfracture.utils.helpers.FileHelper;
import mod.emt.thaumicfracture.utils.misc.MaterialCopyWrapper;
import mod.emt.thaumicfracture.utils.misc.OreGenObjectWrapper;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({"ResultOfMethodCallIgnored", "UnstableApiUsage"})
public class ConfigParser {
    public static File configDirectory;
    public static File oreGenConfig;
    public static File copiedOreConfig;

    private static final Gson GSON = new Gson();

    public static void setConfigDirectory(File directory) {
        configDirectory = new File(directory, ThaumicFracture.MOD_ID);
        configDirectory.mkdirs();

        oreGenConfig = new File(configDirectory, "ore_generation.json");
        copiedOreConfig = new File(configDirectory, "copied_ores.json");
    }

    public static void initConfig() {
        //TODO: Change to false before release to avoid regenerating config every reload
        createDefaultOreGenConfig(true);
        createDefaultCopiedOreConfig(true);
    }

    public static void createDefaultOreGenConfig(boolean deleteIfPresent) {
        try {
            if(deleteIfPresent) {
                oreGenConfig.delete();
            }
            if(oreGenConfig.createNewFile()) {
                FileHelper.writeFromResource("/assets/thaumicfracture/data/default_ore_generation.json", oreGenConfig);
            }
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error(e);
        }
    }

    public static void createDefaultCopiedOreConfig(boolean deleteIfPresent) {
        try {
            if(deleteIfPresent) {
                copiedOreConfig.delete();
            }
            if(copiedOreConfig.createNewFile()) {
                FileHelper.writeFromResource("/assets/thaumicfracture/data/default_copied_ores.json", copiedOreConfig);
            }
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error(e);
        }
    }

    public static List<OreGenObjectWrapper> loadOreGenConfig() {
        List<OreGenObjectWrapper> wrappers = new ArrayList<>();
        ThaumicFracture.LOGGER.info("Loading ore generation config json");
        try {
            JsonReader reader = new JsonReader(new FileReader(oreGenConfig));
            List<OreGenObject> entries = GSON.fromJson(reader, new TypeToken<List<OreGenObject>>(){}.getType());
            reader.close();

            for(OreGenObject object : entries) {
                if(object.validate()) {
                    wrappers.add(new OreGenObjectWrapper(object));
                }
            }

            ThaumicFracture.LOGGER.info("Finished loading eneration config json");
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("Error while processing eneration config json", e);
        }
        return wrappers;
    }

    public static List<MaterialCopyWrapper> loadCopiedOreConfig() {
        List<MaterialCopyWrapper> wrappers = new ArrayList<>();
        ThaumicFracture.LOGGER.info("Beginning loading copied ore config json");
        try {
            JsonReader reader = new JsonReader(new FileReader(copiedOreConfig));
            List<MaterialCopyObject> entries = GSON.fromJson(reader, new TypeToken<List<MaterialCopyObject>>(){}.getType());
            reader.close();

            for(MaterialCopyObject object : entries) {
                MaterialCopyWrapper wrapper = new MaterialCopyWrapper(object);
                if(wrapper.shouldLoad(false)) {
                    wrappers.add(wrapper);
                }
            }

            ThaumicFracture.LOGGER.info("Finished loading copied ore config json");
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("Error while processing copied ore config json", e);
        }
        return wrappers;
    }
}
