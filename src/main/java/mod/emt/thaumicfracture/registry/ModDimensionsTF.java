package mod.emt.thaumicfracture.registry;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.WaysBetweenProvider;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;
import thaumcraft.common.world.biomes.BiomeHandler;

public class ModDimensionsTF {
    public static DimensionType WAYS_BETWEEN;

    public static void init() {
        registerDimensionTypes();
        registerDimensions();
        BiomeHandler.addDimBlacklist(WAYS_BETWEEN.getId(), 0);
    }

    private static void registerDimensionTypes() {
        WAYS_BETWEEN = DimensionType.register("ways_between", "_ways_between", ConfigHandlerTF.settings.dimensionId, WaysBetweenProvider.class, false);
    }

    private static void registerDimensions() {
        DimensionManager.registerDimension(ConfigHandlerTF.settings.dimensionId, WAYS_BETWEEN);
    }
}