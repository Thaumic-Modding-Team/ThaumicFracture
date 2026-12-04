package mod.emt.thaumicfracture.dimension.world;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.util.Constants.BlockFlags;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType;
import thecodex6824.thaumicaugmentation.api.block.property.IUrnType.UrnType;

import javax.annotation.Nullable;
import java.util.Random;

public class UrnGenerator extends WorldGenerator {
    private static final IBlockState VOID_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, ITAStoneType.StoneType.STONE_VOID);

    // Min and Max Y for spawning
    private static final int COMMON_MIN_Y = ConfigHandlerTF.decorations.urns.urnsCommonMinY;
    private static final int COMMON_MAX_Y = ConfigHandlerTF.decorations.urns.urnsCommonMaxY;

    private static final int UNCOMMON_MIN_Y = ConfigHandlerTF.decorations.urns.urnsUncommonMinY;
    private static final int UNCOMMON_MAX_Y = ConfigHandlerTF.decorations.urns.urnsUncommonMaxY;

    private static final int RARE_MIN_Y = ConfigHandlerTF.decorations.urns.urnsRareMinY;
    private static final int RARE_MAX_Y = ConfigHandlerTF.decorations.urns.urnsRareMaxY;

    // Urn Spawn Attempts
    private static final int MAX_ATTEMPTS = 6;

    // Urn Spawn Frequency
    private static final double URN_TYPE_CHANCE = ConfigHandlerTF.decorations.urns.urnsCommonFrequency;
    private static final double MAX_DEPTH_BONUS = ConfigHandlerTF.decorations.urns.urnsCommonFrequencyDepthBonus;

    // Urn Rarity
    private static final float UNCOMMON_CHANCE = (float) ConfigHandlerTF.decorations.urns.urnsUncommonFrequency;
    private static final float RARE_CHANCE = (float) ConfigHandlerTF.decorations.urns.urnsRareFrequency;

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

    public static int getMinY(UrnType type) {
        switch (type) {
            case URN_RARE:
                return RARE_MIN_Y;
            case URN_UNCOMMON:
                return UNCOMMON_MIN_Y;
            default:
                return COMMON_MIN_Y;
        }
    }

    public static int getMaxY(UrnType type) {
        switch (type) {
            case URN_RARE:
                return RARE_MAX_Y;
            case URN_UNCOMMON:
                return UNCOMMON_MAX_Y;
            default:
                return COMMON_MAX_Y;
        }
    }

    protected double getSpawnChance(UrnType type, int y) {
        int minY = getMinY(type);
        int maxY = getMaxY(type);

        if (y < minY || y > maxY) {
            return 0.0D;
        }

        double depth = (maxY - y) / (double) (maxY - minY);
        return ((type.ordinal() + 1) * URN_TYPE_CHANCE) + (depth * MAX_DEPTH_BONUS);
    }

    @Nullable
    protected BlockPos findCave(World world, Random rand, int x, int z, UrnType type) {
        int minY = getMinY(type);
        int maxY = Math.min(getMaxY(type), world.getHeight() - 2);

        if (maxY < minY) {
            return null;
        }

        int heightRange = maxY - minY + 1;
        int start = rand.nextInt(heightRange);
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (int i = 0; i < heightRange; i++) {
            int y = minY + (start + i) % heightRange;
            mutable.setPos(x, y, z);

            if (!world.isAirBlock(mutable)) {
                continue;
            }

            if (!world.isAirBlock(mutable.up())) {
                continue;
            }

            if (!world.getBlockState(mutable.down()).equals(VOID_STONE)) {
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
        UrnType type = getRandomUrnType(rand);

        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            int x = position.getX() + rand.nextInt(16) + 8;
            int z = position.getZ() + rand.nextInt(16) + 8;

            BlockPos urnPos = findCave(world, rand, x, z, type);
            if (urnPos == null) {
                continue;
            }

            if (rand.nextDouble() >= getSpawnChance(type, urnPos.getY())) {
                return false;
            }

            IBlockState state = TABlocks.URN.getDefaultState().withProperty(IUrnType.URN_TYPE, type);
            if (world.setBlockState(urnPos, state, BlockFlags.SEND_TO_CLIENTS | BlockFlags.NO_OBSERVERS)) {
                return true;
            }
        }

        return false;
    }
}
