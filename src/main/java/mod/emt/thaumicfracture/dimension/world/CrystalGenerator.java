
package mod.emt.thaumicfracture.dimension.world;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.registry.ModBlocksTF;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.util.Constants.BlockFlags;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.TABlocks;
import thecodex6824.thaumicaugmentation.api.block.property.IDirectionalBlock;
import thecodex6824.thaumicaugmentation.api.block.property.ITAStoneType;

import javax.annotation.Nullable;
import java.util.Random;

public class CrystalGenerator extends WorldGenerator {
    private static final IBlockState VOID_STONE = TABlocks.STONE.getDefaultState().withProperty(ITAStoneType.STONE_TYPE, ITAStoneType.StoneType.STONE_VOID);

    // Min and Max Y for spawning
    private static final int MIN_Y = ConfigHandlerTF.decorations.crystalClusters.crystalsMinY;
    private static final int MAX_Y = ConfigHandlerTF.decorations.crystalClusters.crystalsMaxY;

    // Crystal Spawn Frequency
    private static final int MIN_CLUSTERS = ConfigHandlerTF.decorations.crystalClusters.crystalsMinClusters;
    private static final int MAX_CLUSTERS = ConfigHandlerTF.decorations.crystalClusters.crystalsMaxClusters;

    // Amount of crystals per gen
    private static final int MIN_RADIUS = ConfigHandlerTF.decorations.crystalClusters.crystalsMinRadius;
    private static final int MAX_RADIUS = ConfigHandlerTF.decorations.crystalClusters.crystalsMaxRadius;

    // Eldritch/Primal Crystal Generation
    private static final int ELDRITCH_MAX_Y = ConfigHandlerTF.decorations.crystalClusters.crystalsEldritchMaxY;
    private static final float ELDRITCH_CHANCE = (float) ConfigHandlerTF.decorations.crystalClusters.crystalsEldritchFrequency;
    private static final float PRIMAL_CHANCE = (float) ConfigHandlerTF.decorations.crystalClusters.crystalsPrimordialFrequency;

    private static final EnumFacing[] FACES = EnumFacing.values();

    @Override
    protected void setBlockAndNotifyAdequately(World world, @NotNull BlockPos pos, @NotNull IBlockState state) {
        world.setBlockState(pos, state, BlockFlags.SEND_TO_CLIENTS | BlockFlags.NO_OBSERVERS);
    }

    @Nullable
    protected EnumFacing getValidFacing(World world, BlockPos pos, Block crystal, Random rand) {
        int start = rand.nextInt(FACES.length);
        for (int i = 0; i < FACES.length; i++) {
            EnumFacing facing = FACES[(start + i) % FACES.length];
            BlockPos supportPos = pos.offset(facing.getOpposite());
            IBlockState supportState = world.getBlockState(supportPos);

            if (!supportState.equals(VOID_STONE)) {
                continue;
            }

            if (crystal.canPlaceBlockOnSide(world, pos, facing)) {
                return facing;
            }
        }

        return null;
    }

    protected int getClusterCount(BlockPos position, Random rand) {
        double distance = Math.hypot(position.getX() + 8.0, position.getZ() + 8.0);
        double progress = (distance - 256.0) / (4096.0 - 256.0);

        progress = Math.max(0.0, Math.min(1.0, progress));
        progress = progress * progress * (3.0 - 2.0 * progress);

        int baseClusters = MIN_CLUSTERS + rand.nextInt(MAX_CLUSTERS - MIN_CLUSTERS + 1);
        double additionalClusters = (12 - MAX_CLUSTERS) * progress;
        int extra = (int) additionalClusters;

        if (rand.nextDouble() < additionalClusters - extra) {
            extra++;
        }

        return baseClusters + extra;
    }

    @Override
    public boolean generate(World world, @NotNull Random rand, @NotNull BlockPos position) {
        boolean generated = false;
        int maxY = Math.min(MAX_Y, world.getHeight() - 2);

        if (maxY < MIN_Y) {
            return false;
        }

        Block crystal = TABlocks.STRANGE_CRYSTAL;
        Block eldritchCrystal = ModBlocksTF.ELDRITCH_VOID_CRYSTAL;
        Block primalCrystal = ModBlocksTF.PRIMAL_VOID_CRYSTAL;
        IBlockState crystalState = crystal.getDefaultState();
        IBlockState eldritchState = eldritchCrystal.getDefaultState();
        IBlockState primalState = primalCrystal.getDefaultState();
        int clusters = getClusterCount(position, rand);
        MutableBlockPos mutable = new MutableBlockPos();

        for (int i = 0; i < clusters; i++) {
            boolean primalGenerated = false;
            int radius = MIN_RADIUS + rand.nextInt(MAX_RADIUS - MIN_RADIUS + 1);
            BlockPos center = position.add(rand.nextInt(16) + 8, MIN_Y + rand.nextInt(maxY - MIN_Y + 1), rand.nextInt(16) + 8);

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    for (int y = -radius; y <= radius; y++) {
                        int worldY = center.getY() + y;
                        if (worldY < MIN_Y || worldY > maxY) {
                            continue;
                        }

                        int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
                        if (distance > radius + 1) {
                            continue;
                        }

                        if (distance == radius + 1 && !rand.nextBoolean()) {
                            continue;
                        }

                        mutable.setPos(center.getX() + x, worldY, center.getZ() + z);
                        if (!world.isAirBlock(mutable)) {
                            continue;
                        }

                        EnumFacing facing = getValidFacing(world, mutable, crystal, rand);
                        if (facing == null) {
                            continue;
                        }

                        IBlockState state = crystalState;

                        if (worldY <= ELDRITCH_MAX_Y && rand.nextFloat() < ELDRITCH_CHANCE) {
                            if (eldritchCrystal.canPlaceBlockOnSide(world, mutable, facing)) {
                                state = eldritchState;

                                if (!primalGenerated && rand.nextFloat() < PRIMAL_CHANCE) {
                                    if (primalCrystal.canPlaceBlockOnSide(world, mutable, facing)) {
                                        state = primalState;
                                    }
                                }
                            }
                        }

                        this.setBlockAndNotifyAdequately(world, mutable, state.withProperty(IDirectionalBlock.DIRECTION, facing));

                        if (state == primalState && world.getBlockState(mutable).getBlock() == primalCrystal) {
                            primalGenerated = true;
                        }

                        generated = true;
                    }
                }
            }
        }

        return generated;
    }
}
