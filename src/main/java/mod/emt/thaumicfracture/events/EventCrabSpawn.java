package mod.emt.thaumicfracture.events;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.world.UrnGenerator;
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
    private static final float URN_MULTIPLIER = 0.05F;
    private static final float DEPTH_MULTIPLIER = 0.4F;

    private static float getMobSpawnChance(IBlockState state, BlockPos pos) {
        if (state.getBlock() == TABlocks.URN) {
            UrnType type = state.getValue(IUrnType.URN_TYPE);
            //Using the maxY for the highest y-level spawning urn
            double maxY = UrnGenerator.getMaxY(UrnType.URN_COMMON);
            float urnChance = ((type.getMeta() + 1) * URN_MULTIPLIER);
            //Do not account for minY since we want the highest spawn chance closer to the bottom of the dimension
            float depthChance = (float) Math.max(0, (maxY - pos.getY()) / maxY) * DEPTH_MULTIPLIER;
            return urnChance + depthChance;
        }
        return 0.0F;
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        if (world.isRemote || world.provider.getDimension() != ConfigHandlerTF.theWaysBetween.dimensionId || event.getPlayer().capabilities.isCreativeMode || world.getDifficulty() == EnumDifficulty.PEACEFUL) {
            return;
        }

        float chance = getMobSpawnChance(event.getState(), event.getPos());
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
