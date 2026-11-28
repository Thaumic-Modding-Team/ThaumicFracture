package mod.emt.thaumicfracture.registry;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.WaysBetweenProvider;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;

public class ModDimensionsTF {
    public static DimensionType WAYS_BETWEEN;

    public static void init() {
        registerDimensionTypes();
        registerDimensions();
    }

    private static void registerDimensionTypes() {
        WAYS_BETWEEN = DimensionType.register("ways_between", "_ways_between", ConfigHandlerTF.theWaysBetween.dimensionId, WaysBetweenProvider.class, false);
    }

    private static void registerDimensions() {
        DimensionManager.registerDimension(ConfigHandlerTF.theWaysBetween.dimensionId, WAYS_BETWEEN);
    }
}