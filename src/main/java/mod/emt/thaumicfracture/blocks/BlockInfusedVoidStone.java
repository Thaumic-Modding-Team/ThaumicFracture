package mod.emt.thaumicfracture.blocks;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import thaumcraft.api.ThaumcraftApiHelper;
import thaumcraft.api.ThaumcraftMaterials;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.common.blocks.world.ore.ShardType;

import java.util.Random;

public class BlockInfusedVoidStone extends AbstractBlockBase {
    private final Aspect aspect;
    private final ShardType shardType;

    public BlockInfusedVoidStone(Aspect aspect, @Nullable ShardType shardType) {
        super("infused_void_stone_" + aspect.getTag(), ThaumcraftMaterials.MATERIAL_TAINT, MapColor.OBSIDIAN);
        this.setLightLevel(0.2f);
        this.setHarvestLevel("pickaxe", 1);
        this.aspect = aspect;
        this.shardType = shardType;
    }

    public BlockInfusedVoidStone(Aspect aspect) {
        this(aspect, null);
    }

    public Aspect getAspect() {
        return aspect;
    }

    public ItemStack getCrystalDrop(IBlockState state) {
        return ThaumcraftApiHelper.makeCrystal(this.getAspect());
    }

    public ItemStack getCrystalSeedDrop(IBlockState state) {
        return this.shardType != null ? new ItemStack(this.shardType.getOre()) : ItemStack.EMPTY;
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World)world).rand : RANDOM;

        ItemStack visCrystal = this.getCrystalDrop(state);
        ItemStack seedDrop = this.getCrystalSeedDrop(state);

        //Drops between 1 and 3 vis crystals
        int count = 1 + rand.nextInt(3) + Math.max(0, rand.nextInt(fortune + 2) - 1);
        for(int i = 0; i < count; i++) {
            drops.add(visCrystal.copy());
        }

        if(!seedDrop.isEmpty()) {
            //Crystal seeds have a 5% chance to drop
            for (int i = 0; i < fortune + 1; i++) {
                if (rand.nextInt(50) == 0) {
                    drops.add(seedDrop);
                    break;
                }
            }
        }
    }

    @Override
    public boolean canSilkHarvest(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull EntityPlayer player) {
        return true;
    }

    @SuppressWarnings("deprecation")
    @SideOnly(Side.CLIENT)
    @Override
    public int getPackedLightmapCoords(@NotNull IBlockState state, @NotNull IBlockAccess source, @NotNull BlockPos pos) {
        //TODO: Custom lightmap based on aspect?
        return super.getPackedLightmapCoords(state, source, pos);
    }
}
