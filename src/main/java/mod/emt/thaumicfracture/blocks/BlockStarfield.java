package mod.emt.thaumicfracture.blocks;

import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.api.block.property.IStarfieldGlassType;
import thecodex6824.thaumicaugmentation.common.block.BlockStarfieldGlass;

import java.util.Objects;

public class BlockStarfield extends BlockStarfieldGlass {
    public BlockStarfield(String name) {
        super();
        this.setRegistryName(ThaumicFracture.MOD_ID, name);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setDefaultState(getDefaultState().withProperty(IStarfieldGlassType.GLASS_TYPE, GlassType.GLASS_RIFT));
        this.setResistance(6000000.0F);
        this.setBlockUnbreakable();
    }

    @Override
    public @NotNull EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull MapColor getMapColor(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return MapColor.BLACK;
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    @Override
    public @NotNull IBlockState getStateFromMeta(int meta) {
        return getDefaultState();
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (tab == ThaumicFracture.tabTF || tab == CreativeTabs.SEARCH) {
            items.add(new ItemStack(this));
        }
    }
}