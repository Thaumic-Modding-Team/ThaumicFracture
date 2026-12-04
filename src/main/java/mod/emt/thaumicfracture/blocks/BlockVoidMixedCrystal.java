package mod.emt.thaumicfracture.blocks;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.items.ItemsTC;
import thaumcraft.client.fx.FXDispatcher;

import java.util.Random;

public class BlockVoidMixedCrystal extends BlockVoidCrystal {
    private final boolean isPrimal;

    public BlockVoidMixedCrystal(String unlocName) {
        super(unlocName, 0xFFFFFF, 6L, false);
        this.isPrimal = false;
    }

    public BlockVoidMixedCrystal() {
        super("primal_void_crystal", 0xFFFFFF, 9L);
        this.setHardness(5.0F);
        this.setResistance(20.0F);
        this.setHarvestLevel("pickaxe", Item.ToolMaterial.DIAMOND.getHarvestLevel());
        this.isPrimal = true;
    }

    @Override
    public boolean isPrimalCrystal() {
        return this.isPrimal;
    }

    @Override
    public boolean isMixedCrystal() {
        return true;
    }

    @Override
    public int getCrystalParticleColor(Random random) {
        switch (random.nextInt(6)) {
            case 0:
                return 0xFFFF7E;
            case 1:
                return 0xFF3C01;
            case 2:
                return 0x0090FF;
            case 3:
                return 0x00A000;
            case 4:
                return 0xEECCFF;
            case 5:
                return 0x555577;
            default:
                return 0xFFFFFF;
        }
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        if (!this.isPrimalCrystal()) {
            super.getDrops(drops, world, pos, state, fortune);
            return;
        }
        drops.add(this.getPrimordialMote());
    }

    @Override
    protected @NotNull ItemStack getSilkTouchDrop(@NotNull IBlockState state) {
        if (!this.isPrimalCrystal()) {
            return super.getSilkTouchDrop(state);
        }
        return this.getPrimordialMote();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, Random random) {
        if (random.nextInt(this.isPrimalCrystal() ? 2 : 17) == 0) {
            int color = getCrystalParticleColor(random);
            float r = ((color >> 16) & 255) / 255.0F;
            float g = ((color >> 8) & 255) / 255.0F;
            float b = (color & 255) / 255.0F;
            FXDispatcher.INSTANCE.spark(pos.getX() + 0.3D + world.rand.nextFloat() * 0.4F, pos.getY() + 0.3D + world.rand.nextFloat() * 0.4F, pos.getZ() + 0.3D + world.rand.nextFloat() * 0.4F,
                    2.0F + random.nextFloat(), r, g, b, 0.8F);
        }
    }

    protected ItemStack getPrimordialMote() {
        ItemStack pearl = new ItemStack(ItemsTC.primordialPearl);
        pearl.setItemDamage(pearl.getMaxDamage());
        return pearl;
    }
}