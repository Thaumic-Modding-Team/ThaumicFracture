package mod.emt.thaumicfracture.blocks;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.items.ItemsTC;

import java.util.Random;

public class BlockVoidEldritchCrystal extends BlockVoidCrystal {
    public BlockVoidEldritchCrystal(String unlocName, int color, long seed) {
        super(unlocName, color, seed);
        this.setHardness(10.0F);
        this.setResistance(2000.0F);
        this.setHarvestLevel("pickaxe", Item.ToolMaterial.DIAMOND.getHarvestLevel());
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        int count = Math.min(4, rand.nextInt(fortune) + 1);
        for(int i = 0; i < count; i++) {
            drops.add(new ItemStack(ItemsTC.voidSeed, 1));
        }
    }

    @Override
    public boolean canSilkHarvest(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull EntityPlayer player) {
        return false;
    }
}