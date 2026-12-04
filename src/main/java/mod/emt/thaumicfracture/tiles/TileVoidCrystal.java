package mod.emt.thaumicfracture.tiles;

import mod.emt.thaumicfracture.blocks.BlockVoidCrystal;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.block.property.IDirectionalBlock;

public class TileVoidCrystal extends TileEntity {
    public int getCrystalColor() {
        if (world != null) {
            Block block = world.getBlockState(pos).getBlock();

            if (block instanceof BlockVoidCrystal) {
                return ((BlockVoidCrystal) block).getCrystalColor();
            }
        }

        return 0xFFFFFF;
    }

    // Primarily affects the inventory icon
    public long getCrystalSeed() {
        if (world != null) {
            Block block = world.getBlockState(pos).getBlock();
            if (block instanceof BlockVoidCrystal) {
                return ((BlockVoidCrystal) block).getCrystalSeed();
            }
        }
        return 0L;
    }

    public EnumFacing getFacing() {
        if (world == null) {
            return EnumFacing.UP;
        }

        IBlockState state = world.getBlockState(pos);
        return state.getPropertyKeys().contains(IDirectionalBlock.DIRECTION) ? state.getValue(IDirectionalBlock.DIRECTION) : EnumFacing.UP;
    }

    public boolean isMixedCrystal() {
        if (world != null) {
            Block block = world.getBlockState(pos).getBlock();
            if (block instanceof BlockVoidCrystal) {
                return ((BlockVoidCrystal) block).isMixedCrystal();
            }
        }

        return false;
    }

    public boolean isPrimalCrystal() {
        if (world != null) {
            Block block = world.getBlockState(pos).getBlock();

            if (block instanceof BlockVoidCrystal) {
                return ((BlockVoidCrystal) block).isPrimalCrystal();
            }
        }

        return false;
    }

    @Override
    public boolean shouldRefresh(@NotNull World world, @NotNull BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }
}