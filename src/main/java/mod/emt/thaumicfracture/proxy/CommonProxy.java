package mod.emt.thaumicfracture.proxy;

import com.invadermonky.thaumicapi.utils.libs.ModIds;
import mod.emt.thaumicfracture.dimension.ambience.WaysBetweenSoundEventHandler;
import mod.emt.thaumicfracture.dimension.world.OreVeinGenerator;
import mod.emt.thaumicfracture.network.PacketHandler;
import mod.emt.thaumicfracture.network.packets.PacketPortalFX;
import mod.emt.thaumicfracture.network.packets.PacketTeleportFX;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraftforge.common.MinecraftForge;

public class CommonProxy {
    public void preInit() {
        // TODO: Configurable dimension?
        if (ModIds.thaumic_augmentation.isLoaded) {
            ModDimensionsTF.init();
            PacketHandler.init();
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

    public void handlePortalFX(PacketPortalFX message) {
    }

    public void handleTeleportFX(PacketTeleportFX message) {
    }

    public void playKeystoneSound(TileEldritchPlatformCenter tile) {
    }
}
