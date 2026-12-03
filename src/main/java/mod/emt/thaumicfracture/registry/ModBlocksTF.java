package mod.emt.thaumicfracture.registry;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.*;
import mod.emt.thaumicfracture.config.ConfigParser;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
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
    public static Block ELDRITCH_PLATFORM_CENTER;
    public static Block ELDRITCH_PLATFORM;
    public static Block WAYS_BETWEEN_STARFIELD;
    public static final List<Block> MOD_BLOCKS = new ArrayList<>();
    public static final List<BlockMaterialCopy> ORE_BLOCKS = new ArrayList<>();
    public static final List<BlockInfusedVoidStone> INFUSED_STONE = new ArrayList<>();

    public static void initBlocks() {
        MOD_BLOCKS.add(ELDRITCH_PLATFORM_CENTER = new BlockPortalFrameCenter("eldritch_platform_center"));
        MOD_BLOCKS.add(ELDRITCH_PLATFORM = new BlockPortalFrame("eldritch_platform"));
        MOD_BLOCKS.add(WAYS_BETWEEN_STARFIELD = new BlockStarfield("ways_between_starfield"));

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
        //TODO: Need to figure out what information is needed for the ore blocks so it can be stored here.
        ORE_BLOCKS.add(block);
    }

    public static void addVoidOre(String type, Block toCopy, int metaToCopy, String... oreDicts) {
        addVoidOre((new BlockMaterialCopy("void_ore_" + type, toCopy, metaToCopy)).setOreDicts(oreDicts));
    }
}
