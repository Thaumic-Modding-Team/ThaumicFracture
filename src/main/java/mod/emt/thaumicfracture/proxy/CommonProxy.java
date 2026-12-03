package mod.emt.thaumicfracture.proxy;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.dimension.ambience.WaysBetweenSoundEventHandler;
import mod.emt.thaumicfracture.dimension.world.OreVeinGenerator;
import mod.emt.thaumicfracture.network.PacketHandler;
import mod.emt.thaumicfracture.network.packets.PacketPortalFX;
import mod.emt.thaumicfracture.network.packets.PacketTeleportFX;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import thaumcraft.api.ThaumcraftApi;

public class CommonProxy {
    public void preInit() {
        ModDimensionsTF.init();
        PacketHandler.init();
        registerResearch();
    }

    public void init() {
        MinecraftForge.EVENT_BUS.register(new WaysBetweenSoundEventHandler());
        WaysBetweenSoundEventHandler.init();
    }

    public void postInit() {
        OreVeinGenerator.loadOreGenSettingsFromConfig();
    }

    private void registerResearch() {
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(ThaumicFracture.MOD_ID, "research/the_ways_between"));
    }

    public void handlePortalFX(PacketPortalFX message) {
    }

    public void handleTeleportFX(PacketTeleportFX message) {
    }

    public void playKeystoneSound(TileEldritchPlatformCenter tile) {
    }
}
