package mod.emt.thaumicfracture.proxy;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.dimension.world.OreVeinGenerator;
import mod.emt.thaumicfracture.network.PacketHandler;
import mod.emt.thaumicfracture.network.packets.PacketPortalFX;
import mod.emt.thaumicfracture.network.packets.PacketTeleportFX;
import mod.emt.thaumicfracture.registry.ModBlocksTF;
import mod.emt.thaumicfracture.registry.ModDimensionsTF;
import mod.emt.thaumicfracture.registry.RegistrarTF;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import mod.emt.thaumicfracture.utils.misc.ScanBlockMessage;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.research.ScanBlock;
import thaumcraft.api.research.ScanningManager;
import thecodex6824.thaumicaugmentation.api.TABlocks;

public class CommonProxy {
    public void preInit() {
        ModDimensionsTF.init();
        PacketHandler.init();
        registerResearch();
    }

    public void init() {
        RegistrarTF.registerOreDictionaries();
        registerScans();
    }

    public void postInit() {
        OreVeinGenerator.loadOreGenSettingsFromConfig();
    }

    private void registerResearch() {
        ThaumcraftApi.registerResearchLocation(new ResourceLocation(ThaumicFracture.MOD_ID, "research/the_ways_between"));
    }

    public static void registerScans() {
        ScanningManager.addScannableThing(new ScanBlockMessage("!TF_CRYSTAL_STRANGE", TABlocks.STRANGE_CRYSTAL, null, "chat.thaumicfracture:scanned_strange_crystal", TextFormatting.DARK_PURPLE));
        ScanningManager.addScannableThing(new ScanBlockMessage("!TF_CRYSTAL_PRIMAL", ModBlocksTF.PRIMAL_VOID_CRYSTAL, null, "chat.thaumicfracture:scanned_primal_crystal", TextFormatting.DARK_PURPLE));
        ScanningManager.addScannableThing(new ScanBlockMessage("!TF_CRYSTAL_VOID", ModBlocksTF.ELDRITCH_VOID_CRYSTAL, null, "chat.thaumicfracture:scanned_void_crystal", TextFormatting.DARK_PURPLE));
        ScanningManager.addScannableThing(new ScanBlock("TF_ELDRITCH_CRYSTALS", TABlocks.STRANGE_CRYSTAL, ModBlocksTF.ELDRITCH_VOID_CRYSTAL, ModBlocksTF.PRIMAL_VOID_CRYSTAL));
    }

    public void handlePortalFX(PacketPortalFX message) {
    }

    public void handleTeleportFX(PacketTeleportFX message) {
    }

    public void playKeystoneSound(TileEldritchPlatformCenter tile) {
    }
}
