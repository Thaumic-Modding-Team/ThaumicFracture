package mod.emt.thaumicfracture.events;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.BlockInfusedVoidStone;
import mod.emt.thaumicfracture.blocks.BlockMaterialCopy;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import thaumcraft.common.entities.monster.EntityEldritchCrab;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType.UrnType;

@Mod.EventBusSubscriber(modid = ThaumicFracture.MOD_ID)
public class EventCrabSpawn {
    private static final float COMMON_URN_MOB_CHANCE = 0.15F;
    private static final float UNCOMMON_URN_MOB_CHANCE = 0.3F;
    private static final float RARE_URN_MOB_CHANCE = 0.5F;
    private static final float VOID_ORE_MOB_CHANCE = 0.05F;

    private static float getUrnMobSpawnChance(UrnType type) {
        switch (type) {
            case URN_RARE:
                return RARE_URN_MOB_CHANCE;
            case URN_UNCOMMON:
                return UNCOMMON_URN_MOB_CHANCE;
            default:
                return COMMON_URN_MOB_CHANCE;
        }
    }

    private static float getMobSpawnChance(IBlockState state) {
        if (state.getBlock() == TABlocks.URN) {
            return getUrnMobSpawnChance(state.getValue(IUrnType.URN_TYPE));
        }

        if (isVoidOre(state)) {
            return VOID_ORE_MOB_CHANCE;
        }

        return 0.0F;
    }

    private static boolean isVoidOre(IBlockState state) {
        return state.getBlock() instanceof BlockMaterialCopy || state.getBlock() instanceof BlockInfusedVoidStone;
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        if (world.isRemote || world.provider.getDimension() != ConfigHandlerTF.theWaysBetween.dimensionId || event.getPlayer().capabilities.isCreativeMode || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        float chance = getMobSpawnChance(event.getState());
        if (chance <= 0.0F || world.rand.nextFloat() >= chance) {
            return;
        }

        BlockPos pos = event.getPos();
        EntityEldritchCrab crab = new EntityEldritchCrab(world);

        crab.setPosition(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        crab.onInitialSpawn(world.getDifficultyForLocation(pos), null);

        if (world.spawnEntity(crab)) {
            crab.playLivingSound();
        }
    }
}
