package mod.emt.thaumicfracture.blocks;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.items.ItemsTC;
import thaumcraft.client.fx.FXDispatcher;
import thecodex6824.thaumicaugmentation.common.entity.EntityPrimalWisp;

import java.util.Random;

public class BlockVoidMixedCrystal extends BlockVoidCrystal {
    private final boolean isPrimal;

    public BlockVoidMixedCrystal(String unlocName) {
        super(unlocName, 0xFFFFFF, 6L);
        this.isPrimal = false;
    }

    public BlockVoidMixedCrystal() {
        super("primal_void_crystal", 0xFFFFFF, 9L);
        this.setHardness(5.0f);
        this.setResistance(20.0f);
        this.setHarvestLevel("pickaxe", Item.ToolMaterial.DIAMOND.getHarvestLevel());
        this.isPrimal = true;
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onBlockHarvested(BlockEvent.HarvestDropsEvent event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        IBlockState state = event.getState();
        if(!world.isRemote && !event.isSilkTouching() && state.getBlock() instanceof BlockVoidCrystal && ((BlockVoidCrystal) state.getBlock()).isPrimalCrystal() && !event.getHarvester().isCreative()) {
            EntityPrimalWisp wisp = new EntityPrimalWisp(world);
            wisp.setLocationAndAngles(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0);
            wisp.onInitialSpawn(world.getDifficultyForLocation(pos), null);
            wisp.setRevengeTarget(event.getHarvester());
            world.spawnEntity(wisp);
        }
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
    protected @NotNull ItemStack getSilkTouchDrop(@NotNull IBlockState state) {
        ItemStack pearl = new ItemStack(ItemsTC.primordialPearl);
        int damage = ItemsTC.primordialPearl.getMaxDamage(pearl) - new Random().nextInt(3);
        pearl.setItemDamage(damage);
        return pearl;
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
}