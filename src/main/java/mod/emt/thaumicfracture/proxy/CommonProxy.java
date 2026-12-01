package mod.emt.thaumicfracture.proxy;

import com.invadermonky.thaumicapi.utils.libs.ModIds;
import mod.emt.thaumicfracture.dimension.ambience.WaysBetweenSoundEventHandler;
import mod.emt.thaumicfracture.dimension.world.OreVeinGenerator;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraftforge.common.MinecraftForge;

public class CommonProxy {
    public void preInit() {
        // TODO: Configurable dimension?
        if (ModIds.thaumic_augmentation.isLoaded) {
            ModDimensionsTF.init();
        }
    }

    public void init() {
        // TODO: Configurable dimension?
        if (ModIds.thaumic_augmentation.isLoaded) {
            MinecraftForge.EVENT_BUS.register(new WaysBetweenSoundEventHandler());
            WaysBetweenSoundEventHandler.init();
        }
    }

    public void postInit() {
        OreVeinGenerator.loadOreGenSettingsFromConfig();
    }

    public void playKeystoneSound(TileEldritchPlatformCenter tile) {}
}
