package mod.emt.thaumicfracture.blocks;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.items.ItemsTC;

public class BlockVoidEldritchCrystal extends BlockVoidCrystal {
    public BlockVoidEldritchCrystal(String unlocName, int color, long seed) {
        super(unlocName, color, seed);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        drops.add(new ItemStack(ItemsTC.voidSeed, 1));
    }
}