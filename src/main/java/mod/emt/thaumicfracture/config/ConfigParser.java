package mod.emt.thaumicfracture.config;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.stream.JsonReader;
import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.config.objects.BlockObject;
import mod.emt.thaumicfracture.config.objects.MaterialCopyObject;
import mod.emt.thaumicfracture.config.objects.OreGenObject;
import mod.emt.thaumicfracture.utils.helpers.FileHelper;
import mod.emt.thaumicfracture.utils.misc.MaterialCopyWrapper;
import mod.emt.thaumicfracture.utils.misc.OreGenObjectWrapper;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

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

        loadOreGenConfig();
        loadCopiedOreConfig();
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

    @SuppressWarnings("UnstableApiUsage")
    public static void loadOreGenConfig() {
        ThaumicFracture.LOGGER.info("Loading ore generation config json");
        try {
            JsonReader reader = new JsonReader(new FileReader(oreGenConfig));
            List<OreGenObject> entries = GSON.fromJson(reader, new TypeToken<List<OreGenObject>>(){}.getType());
            reader.close();

            List<OreGenObjectWrapper> wrappers = new ArrayList<>();
            for(OreGenObject object : entries) {
                wrappers.add(new OreGenObjectWrapper(object));
            }


            //TODO: Pass wrappers somewhere the ore generation registry can access it.


            ThaumicFracture.LOGGER.info("Finished loading eneration config json");
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("Error while processing eneration config json", e);
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void loadCopiedOreConfig() {
        ThaumicFracture.LOGGER.info("Beginning loading copied ore config json");
        try {
            JsonReader reader = new JsonReader(new FileReader(copiedOreConfig));
            List<MaterialCopyObject> entries = GSON.fromJson(reader, new TypeToken<List<MaterialCopyObject>>(){}.getType());
            reader.close();

            List<MaterialCopyWrapper> wrappers = new ArrayList<>();
            for(MaterialCopyObject object : entries) {
                MaterialCopyWrapper wrapper = new MaterialCopyWrapper(object);
                if(wrapper.shouldLoad(false)) {
                    wrappers.add(wrapper);
                }
            }


            //TODO: Pass wrappers somewhere the block registry can access it.


            ThaumicFracture.LOGGER.info("Finished loading copied ore config json");
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("Error while processing copied ore config json", e);
        }
    }

    @SuppressWarnings("deprecation")
    public static IBlockState getBlockFromObject(BlockObject object) {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(object.block));
        if(block != null && block != Blocks.AIR) {
            return block.getStateFromMeta(object.meta);
        }
        return Blocks.AIR.getDefaultState();
    }
}
