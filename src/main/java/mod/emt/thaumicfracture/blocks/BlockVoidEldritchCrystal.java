package mod.emt.thaumicfracture.blocks;

import mod.emt.thaumicfracture.client.fx.FXVisSparkle;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.items.ItemsTC;
import thaumcraft.client.fx.FXDispatcher;
import thaumcraft.client.fx.ParticleEngine;

import java.util.Random;

public class BlockVoidEldritchCrystal extends BlockVoidCrystal {
    public BlockVoidEldritchCrystal(String unlocName, int color, long seed) {
        super(unlocName, color, seed);
        this.setHardness(10.0F);
        this.setResistance(2000.0F);
        this.setHarvestLevel("pickaxe", Item.ToolMaterial.DIAMOND.getHarvestLevel());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(@NotNull IBlockState state, World world, RayTraceResult target, @NotNull ParticleManager manager) {
        BlockPos pos = target.getBlockPos();
        Random rand = world.rand;
        int count = 3;

        switch (Minecraft.getMinecraft().gameSettings.particleSetting) {
            case 1:
                count = 2;
                break;
            case 2:
                count = 1;
                break;
        }

        for (int i = 0; i < count; i++) {
            double x = pos.getX() + rand.nextFloat();
            double y = pos.getY() + rand.nextFloat();
            double z = pos.getZ() + rand.nextFloat();
            FXVisSparkle fx = new FXVisSparkle(world, x, y, z, 0x593B91);
            fx.setScale(0.6F);
            ParticleEngine.addEffect(world, fx);
        }

        return super.addHitEffects(state, world, target, manager);
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        int count = Math.min(4, rand.nextInt(fortune + 1) + 1);
        for(int i = 0; i < count; i++) {
            drops.add(new ItemStack(ItemsTC.voidSeed, 1));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, Random random) {
        if (random.nextInt(2) == 0) {
            int color = 0x593B91;
            float r = ((color >> 16) & 255) / 255.0F;
            float g = ((color >> 8) & 255) / 255.0F;
            float b = (color & 255) / 255.0F;
            FXDispatcher.INSTANCE.spark(pos.getX() + 0.3D + world.rand.nextFloat() * 0.4F, pos.getY() + 0.3D + world.rand.nextFloat() * 0.4F, pos.getZ() + 0.3D + world.rand.nextFloat() * 0.4F,
                    2.0F + random.nextFloat(), r, g, b, 0.8F);
        }
    }
}