package mod.emt.thaumicfracture.dimension.world;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.util.Constants.BlockFlags;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType.UrnType;

import javax.annotation.Nullable;
import java.util.Random;

public class UrnGenerator extends WorldGenerator {
    // Min and Max Y for spawning
    private static final int MIN_Y = 1;
    private static final int MAX_Y = 192;

    // Urn Spawn Attempts
    private static final int MAX_ATTEMPTS = 4;

    // Urn Spawn Frequency
    private static final float URN_CHANCE = 0.5F;

    // Urn Rarity
    private static final float UNCOMMON_CHANCE = 0.17F;
    private static final float RARE_CHANCE = 0.03F;

    protected UrnType getRandomUrnType(Random rand) {
        float chance = rand.nextFloat();

        if (chance < RARE_CHANCE) {
            return UrnType.URN_RARE;
        }

        if (chance < RARE_CHANCE + UNCOMMON_CHANCE) {
            return UrnType.URN_UNCOMMON;
        }

        return UrnType.URN_COMMON;
    }

    @Nullable
    protected BlockPos findCave(World world, Random rand, int x, int z) {
        int maxY = Math.min(MAX_Y, world.getHeight() - 2);

        if (maxY < MIN_Y) {
            return null;
        }

        int heightRange = maxY - MIN_Y + 1;
        int start = rand.nextInt(heightRange);
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (int i = 0; i < heightRange; i++) {
            int y = MIN_Y + (start + i) % heightRange;

            mutable.setPos(x, y, z);

            if (!world.isAirBlock(mutable)) {
                continue;
            }

            if (!world.isAirBlock(mutable.up())) {
                continue;
            }

            if (!world.isSideSolid(mutable.down(), EnumFacing.UP)) {
                continue;
            }

            if (!TABlocks.URN.canPlaceBlockAt(world, mutable)) {
                continue;
            }

            return mutable.toImmutable();
        }

        return null;
    }

    @Override
    public boolean generate(@NotNull World world, @NotNull Random rand, @NotNull BlockPos position) {
        if (rand.nextFloat() >= URN_CHANCE) {
            return false;
        }

        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            int x = position.getX() + rand.nextInt(16) + 8;
            int z = position.getZ() + rand.nextInt(16) + 8;

            BlockPos urnPos = findCave(world, rand, x, z);
            if (urnPos == null) {
                continue;
            }

            IBlockState state = TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, getRandomUrnType(rand));
            if (world.setBlockState(urnPos, state, BlockFlags.SEND_TO_CLIENTS | BlockFlags.NO_OBSERVERS)) {
                return true;
            }
        }

        return false;
    }
}
