package mod.emt.thaumicfracture.registry;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.*;
import mod.emt.thaumicfracture.config.ConfigParser;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import mod.emt.thaumicfracture.tiles.TileVoidCrystal;
import mod.emt.thaumicfracture.utils.misc.MaterialCopyWrapper;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.GameRegistry;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.blocks.BlocksTC;
import thaumcraft.common.blocks.world.ore.ShardType;

import java.util.ArrayList;
import java.util.List;

public class ModBlocksTF {
    public static Block AER_VOID_CRYSTAL;
    public static Block AQUA_VOID_CRYSTAL;
    public static Block ELDRITCH_PLATFORM_CENTER;
    public static Block ELDRITCH_PLATFORM;
    public static Block ELDRITCH_VOID_CRYSTAL;
    public static Block IGNIS_VOID_CRYSTAL;
    public static Block MIXED_VOID_CRYSTAL;
    public static Block ORDO_VOID_CRYSTAL;
    public static Block PERDITIO_VOID_CRYSTAL;
    public static Block PRIMAL_VOID_CRYSTAL;
    public static Block TERRA_VOID_CRYSTAL;
    public static Block VITIUM_VOID_CRYSTAL;
    public static Block WAYS_BETWEEN_STARFIELD;
    public static final List<Block> MOD_BLOCKS = new ArrayList<>();
    public static final List<BlockMaterialCopy> ORE_BLOCKS = new ArrayList<>();
    public static final List<BlockInfusedVoidStone> INFUSED_STONE = new ArrayList<>();

    public static void initBlocks() {
        MOD_BLOCKS.add(ELDRITCH_PLATFORM_CENTER = new BlockPortalFrameCenter("eldritch_platform_center"));
        MOD_BLOCKS.add(ELDRITCH_PLATFORM = new BlockPortalFrame("eldritch_platform"));
        MOD_BLOCKS.add(WAYS_BETWEEN_STARFIELD = new BlockStarfield("ways_between_starfield"));
        MOD_BLOCKS.add(AER_VOID_CRYSTAL = new BlockVoidCrystal("aer_void_crystal", 0xFFFF7E, 0L, false));
        MOD_BLOCKS.add(AQUA_VOID_CRYSTAL = new BlockVoidCrystal("aqua_void_crystal", 0x0090FF, 2L, false));
        MOD_BLOCKS.add(IGNIS_VOID_CRYSTAL = new BlockVoidCrystal("ignis_void_crystal", 0xFF3C01, 1L, false));
        MOD_BLOCKS.add(ORDO_VOID_CRYSTAL = new BlockVoidCrystal("ordo_void_crystal", 0xEECCFF, 4L, false));
        MOD_BLOCKS.add(PERDITIO_VOID_CRYSTAL = new BlockVoidCrystal("perditio_void_crystal", 0x555577, 5L, false));
        MOD_BLOCKS.add(TERRA_VOID_CRYSTAL = new BlockVoidCrystal("terra_void_crystal", 0x00A000, 3L, false));
        MOD_BLOCKS.add(VITIUM_VOID_CRYSTAL = new BlockVoidCrystal("vitium_void_crystal", 0xAA32FC, 7L, false));
        MOD_BLOCKS.add(MIXED_VOID_CRYSTAL = new BlockVoidMixedCrystal("mixed_void_crystal"));
        MOD_BLOCKS.add(ELDRITCH_VOID_CRYSTAL = new BlockVoidEldritchCrystal("eldritch_void_crystal", 0x140E21, 8L));
        MOD_BLOCKS.add(PRIMAL_VOID_CRYSTAL = new BlockVoidMixedCrystal());

        for (ShardType shardType : ShardType.values()) {
            addInfusedVoidStone(shardType);
        }

        addVoidOre("coal", Blocks.COAL_ORE, 0, "oreCoal");
        addVoidOre("iron", Blocks.IRON_ORE, 0, "oreIron");
        addVoidOre("gold", Blocks.GOLD_ORE, 0, "oreGold");
        addVoidOre("lapis_lazuli", Blocks.LAPIS_ORE, 0, "oreLapis");
        addVoidOre(new BlockVoidRedstone());
        addVoidOre("quartz", Blocks.QUARTZ_ORE, 0, "oreQuartz");
        addVoidOre("diamond", Blocks.DIAMOND_ORE, 0, "oreDiamond");
        addVoidOre("emerald", Blocks.EMERALD_ORE, 0, "oreEmerald");
        addVoidOre("amber", BlocksTC.oreAmber, 0, "oreAmber");
        addVoidOre("cinnabar", BlocksTC.oreCinnabar, 0, "oreCinnabar");

        for (MaterialCopyWrapper wrapper : ConfigParser.loadCopiedOreConfig()) {
            if (wrapper.shouldLoad(true)) {
                addVoidOre(wrapper.getTypeString(), wrapper.getCopiedBlock(), wrapper.getCopiedMeta(), wrapper.getOreDicts());
            }
        }
    }

    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEldritchPlatformCenter.class, new ResourceLocation(ThaumicFracture.MOD_ID, "eldritch_platform_keystone"));
        GameRegistry.registerTileEntity(TileVoidCrystal.class, new ResourceLocation(ThaumicFracture.MOD_ID, "void_crystal"));
    }

    public static void addInfusedVoidStone(Aspect aspect, ShardType shardType) {
        BlockInfusedVoidStone block = new BlockInfusedVoidStone(aspect, shardType);
        MOD_BLOCKS.add(block);
        INFUSED_STONE.add(block);
    }

    public static void addInfusedVoidStone(ShardType shardType) {
        addInfusedVoidStone(shardType.getAspect(), shardType);
    }

    public static void addInfusedVoidStone(Aspect aspect) {
        addInfusedVoidStone(aspect, null);
    }

    public static void addVoidOre(BlockMaterialCopy block) {
        MOD_BLOCKS.add(block);
        ORE_BLOCKS.add(block);
    }

    public static void addVoidOre(String type, Block toCopy, int metaToCopy, String... oreDicts) {
        addVoidOre((new BlockMaterialCopy("void_ore_" + type, toCopy, metaToCopy)).setOreDicts(oreDicts));
    }
}
