package mod.emt.thaumicfracture.blocks;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.api.item.IOreDictProvider;
import mod.emt.thaumicfracture.api.item.IRecipeProvider;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import thaumcraft.api.ThaumcraftMaterials;

import java.util.List;
import java.util.Random;

public class BlockMaterialCopy extends AbstractBlockBase implements IOreDictProvider, IRecipeProvider {
    private IBlockState cachedState;
    private final Block toCopyBlock;
    private final int toCopyMeta;
    private String[] oreDicts;

    public BlockMaterialCopy(String unlocName, Block toCopyBlock, int toCopyMeta) {
        super(unlocName, ThaumcraftMaterials.MATERIAL_TAINT, MapColor.OBSIDIAN);
        this.toCopyBlock = toCopyBlock;
        this.toCopyMeta = toCopyMeta;
        this.oreDicts = null;
    }

    public BlockMaterialCopy setOreDicts(String... oreDicts) {
        this.oreDicts = oreDicts;
        return this;
    }

    @SuppressWarnings("deprecation")
    public IBlockState getCopiedState() {
        if(this.cachedState == null) {
            this.cachedState = this.toCopyBlock.getStateFromMeta(this.toCopyMeta);
        }
        return this.cachedState;
    }

    @SuppressWarnings("deprecation")
    @Override
    public float getBlockHardness(@NotNull IBlockState blockState, @NotNull World worldIn, @NotNull BlockPos pos) {
        try {
            return this.getCopiedState().getBlockHardness(worldIn, pos);
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return super.getBlockHardness(blockState, worldIn, pos);
        }
    }

    @Override
    public float getExplosionResistance(@NotNull World world, @NotNull BlockPos pos, @Nullable Entity exploder, @NotNull Explosion explosion) {
        try {
            return this.getCopiedState().getBlock().getExplosionResistance(world, pos, exploder, explosion);
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return super.getExplosionResistance(world, pos, exploder, explosion);
        }
    }

    @Override
    public int getHarvestLevel(@NotNull IBlockState state) {
        IBlockState copied = this.getCopiedState();
        return copied.getBlock().getHarvestLevel(copied);
    }

    @Override
    public @NotNull SoundType getSoundType(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, @Nullable Entity entity) {
        try {
            return this.getCopiedState().getBlock().getSoundType(state, world, pos, entity);
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return super.getSoundType(state, world, pos, entity);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public int getLightValue(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        try {
            return this.getCopiedState().getLightValue(world, pos);
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return this.getCopiedState().getLightValue();
        }
    }

    @Override
    public @NotNull Item getItemDropped(@NotNull IBlockState state, @NotNull Random rand, int fortune) {
        IBlockState copied = this.getCopiedState();
        Item item = copied.getBlock().getItemDropped(copied, rand, fortune);
        Item blockItem = Item.getItemFromBlock(copied.getBlock());
        return item != blockItem ? item : Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(@NotNull IBlockState state, int fortune, @NotNull Random random) {
        return this.getCopiedState().getBlock().quantityDropped(this.getCopiedState(), fortune, random);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull List<ItemStack> getDrops(@NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        NonNullList<ItemStack> list = NonNullList.create();
        this.getDrops(list, world, pos, state, fortune);
        return list;
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        try {
            Random rand = world instanceof World ? ((World) world).rand : new Random();
            IBlockState copied = this.getCopiedState();
            Item dropItem = copied.getBlock().getItemDropped(copied, rand, fortune);
            Item blockItem = Item.getItemFromBlock(copied.getBlock());
            if(dropItem != blockItem) {
                copied.getBlock().getDrops(drops, world, pos, copied, fortune);
            } else {
                drops.add(new ItemStack(this));
            }
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            drops.add(new ItemStack(this));
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean canSilkHarvest(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull EntityPlayer player) {
        try {
            IBlockState copied = this.getCopiedState();
            return copied.getBlock().canSilkHarvest(world, pos, copied, player);
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return super.canSilkHarvest(world, pos, state, player);
        }
    }

    @Override
    public int getExpDrop(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos, int fortune) {
        try {
            IBlockState copied = this.getCopiedState();
            return copied.getBlock().getExpDrop(copied, world, pos, fortune);
        }catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return super.getExpDrop(state, world, pos, fortune);
        }
    }

    @Override
    public @Nullable String getHarvestTool(@NotNull IBlockState state) {
        try {
            return this.getCopiedState().getBlock().getHarvestTool(state);
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error("An error has occurred processing copied block {}. Please report this issue to the Thaumic Fracture GitHub.", this.getRegistryName(), e);
            return super.getHarvestTool(state);
        }
    }

    @Override
    public boolean isToolEffective(@NotNull String type, @NotNull IBlockState state) {
        return this.getCopiedState().getBlock().isToolEffective(type, this.getCopiedState());
    }

    @Override
    public void registerOreDicts() {
        if(this.oreDicts == null) {
            ItemStack toCopyStack = new ItemStack(this.getCopiedState().getBlock(), 1, this.getCopiedState().getBlock().getMetaFromState(this.getCopiedState()));
            for (int oreId : OreDictionary.getOreIDs(toCopyStack)) {
                OreDictionary.registerOre(OreDictionary.getOreName(oreId), this);
            }
        } else {
            for (String oreDict : this.oreDicts) {
                OreDictionary.registerOre(oreDict, this);
            }
        }
    }

    @Override
    public void registerRecipe(IForgeRegistry<IRecipe> registry) {
        ItemStack thisOre = new ItemStack(this);
        IBlockState copied = this.getCopiedState();
        ItemStack copy = new ItemStack(copied.getBlock(), 1, copied.getBlock().damageDropped(copied));
        if(!copy.isEmpty()) {
            ItemStack result = FurnaceRecipes.instance().getSmeltingResult(copy);
            if(!result.isEmpty()) {
                FurnaceRecipes.instance().addSmeltingRecipe(thisOre, result, FurnaceRecipes.instance().getSmeltingExperience(copy));
            }
        }
    }
}
