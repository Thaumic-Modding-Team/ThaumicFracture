package mod.emt.thaumicfracture.blocks;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.materials.MaterialCrystal;
import mod.emt.thaumicfracture.client.fx.FXVisSparkle;
import mod.emt.thaumicfracture.tiles.TileVoidCrystal;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import thaumcraft.api.crafting.IInfusionStabiliserExt;
import thaumcraft.client.fx.FXDispatcher;
import thaumcraft.client.fx.ParticleEngine;
import thaumcraft.common.lib.SoundsTC;
import thecodex6824.thaumicaugmentation.api.block.property.IDirectionalBlock;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Random;

public class BlockVoidCrystal extends Block implements IDirectionalBlock, IInfusionStabiliserExt {
    protected static final AxisAlignedBB DOWN_BOX = new AxisAlignedBB(0.125, 0.25, 0.125, 0.875, 1.0, 0.875);
    protected static final AxisAlignedBB UP_BOX = new AxisAlignedBB(0.125, 0.0, 0.125, 0.875, 0.75, 0.875);
    protected static final AxisAlignedBB NORTH_BOX = new AxisAlignedBB(0.125, 0.125, 0.25, 0.875, 0.875, 1.0);
    protected static final AxisAlignedBB SOUTH_BOX = new AxisAlignedBB(0.125, 0.125, 0.0, 0.875, 0.875, 0.75);
    protected static final AxisAlignedBB WEST_BOX = new AxisAlignedBB(0.25, 0.125, 0.125, 1.0, 0.875, 0.875);
    protected static final AxisAlignedBB EAST_BOX = new AxisAlignedBB(0.0, 0.125, 0.125, 0.75, 0.875, 0.875);

    private final int crystalColor;
    private final long crystalSeed;
    private final boolean needsSilkTouch;

    public BlockVoidCrystal(String unlocName, int color, long seed) {
        this(unlocName, color, seed, true);
    }

    public BlockVoidCrystal(String unlocName, int color, long seed, boolean needsSilkTouch) {
        super(MaterialCrystal.CRYSTAL);
        this.crystalColor = color;
        this.crystalSeed = seed;
        this.needsSilkTouch = needsSilkTouch;
        this.setRegistryName(ThaumicFracture.MOD_ID, unlocName);
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setHardness(2.0F);
        this.setResistance(1.0F);
        this.setLightLevel(0.5F);
        this.setLightOpacity(0);
        this.setHarvestLevel("pickaxe", Item.ToolMaterial.STONE.getHarvestLevel());
        this.setDefaultState(getDefaultState().withProperty(IDirectionalBlock.DIRECTION, EnumFacing.UP));
    }

    public int getCrystalColor() {
        return crystalColor;
    }

    // Primarily affects the inventory icon
    public long getCrystalSeed() {
        return crystalSeed;
    }

    public int getCrystalParticleColor(Random random) {
        return getCrystalColor();
    }

    public boolean isMixedCrystal() {
        return false;
    }

    public boolean isPrimalCrystal() {
        return false;
    }

    public boolean needsSilkTouch() {
        return this.needsSilkTouch;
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
            FXVisSparkle fx = new FXVisSparkle(world, x, y, z, this.getCrystalParticleColor(rand));
            fx.setScale(0.6F);
            ParticleEngine.addEffect(world, fx);
        }

        return super.addHitEffects(state, world, target, manager);
    }

    @Override
    protected @NotNull BlockStateContainer createBlockState() {
        return new BlockStateContainer.Builder(this).add(DIRECTION).build();
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(DIRECTION, EnumFacing.byIndex(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(DIRECTION).getIndex();
    }

    @Override
    public @NotNull IBlockState getStateForPlacement(@NotNull World world, @NotNull BlockPos pos, @NotNull EnumFacing facing, float hitX, float hitY, float hitZ, int meta, @NotNull EntityLivingBase placer, @NotNull EnumHand hand) {
        return getDefaultState().withProperty(DIRECTION, facing);
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side) {
        BlockPos support = pos.offset(side.getOpposite());
        return world.isSideSolid(support, side);
    }

    @Override
    public boolean canPlaceBlockAt(@NotNull World world, @NotNull BlockPos pos) {
        if (!super.canPlaceBlockAt(world, pos)) {
            return false;
        }

        for (EnumFacing facing : EnumFacing.values()) {
            if (canPlaceBlockOnSide(world, pos, facing)) {
                return true;
            }
        }

        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void neighborChanged(@NotNull IBlockState state, World world, @NotNull BlockPos pos, @NotNull Block block, @NotNull BlockPos fromPos) {
        if (world.isRemote) {
            return;
        }

        EnumFacing facing = state.getValue(DIRECTION);
        BlockPos support = pos.offset(facing.getOpposite());

        if (!world.isSideSolid(support, facing)) {
            dropBlockAsItem(world, pos, state, 0);
            world.setBlockToAir(pos);
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull AxisAlignedBB getBoundingBox(IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        switch (state.getValue(DIRECTION)) {
            case DOWN:
                return DOWN_BOX;
            case NORTH:
                return NORTH_BOX;
            case SOUTH:
                return SOUTH_BOX;
            case WEST:
                return WEST_BOX;
            case EAST:
                return EAST_BOX;
            case UP:
            default:
                return UP_BOX;
        }
    }

    @SuppressWarnings("deprecation")
    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return NULL_AABB;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(DIRECTION, rotation.rotate(state.getValue(DIRECTION)));
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(DIRECTION)));
    }

    @Override
    public boolean hasTileEntity(@NotNull IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(@NotNull World world, @NotNull IBlockState state) {
        return new TileVoidCrystal();
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumBlockRenderType getRenderType(@NotNull IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isOpaqueCube(@NotNull IBlockState state) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullCube(@NotNull IBlockState state) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isFullBlock(@NotNull IBlockState state) {
        return false;
    }

    @Override
    public boolean isNormalCube(@NotNull IBlockState state, @NotNull IBlockAccess world, @NotNull BlockPos pos) {
        return false;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean isTranslucent(@NotNull IBlockState state) {
        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockFaceShape getBlockFaceShape(@NotNull IBlockAccess world, @NotNull IBlockState state, @NotNull BlockPos pos, @NotNull EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull EnumPushReaction getPushReaction(@NotNull IBlockState state) {
        return EnumPushReaction.DESTROY;
    }

    @Override
    public @NotNull SoundType getSoundType(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, @Nullable Entity entity) {
        return SoundsTC.CRYSTAL;
    }

    @Override
    public void getDrops(@NotNull NonNullList<ItemStack> drops, @NotNull IBlockAccess world, @NotNull BlockPos pos, @NotNull IBlockState state, int fortune) {
        //No drops if broken without silk touch
        if (!this.needsSilkTouch()) {
            drops.add(new ItemStack(this, 1, 0));
        }
    }

    @Override
    public boolean canSilkHarvest(@NotNull World world, @NotNull BlockPos pos, @NotNull IBlockState state, @NotNull EntityPlayer player) {
        return true;
    }

    @Override
    protected @NotNull ItemStack getSilkTouchDrop(@NotNull IBlockState state) {
        return new ItemStack(this, 1, 0);
    }
    @Override
    public boolean canStabaliseInfusion(World world, BlockPos pos) {
        return true;
    }

    @Override
    public float getStabilizationAmount(World world, BlockPos blockPos) {
        return 0.25F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(@NotNull IBlockState state, @NotNull World world, @NotNull BlockPos pos, Random random) {
        if (random.nextInt(17) == 0) {
            int color = getCrystalParticleColor(random);
            float r = ((color >> 16) & 255) / 255.0F;
            float g = ((color >> 8) & 255) / 255.0F;
            float b = (color & 255) / 255.0F;
            FXDispatcher.INSTANCE.spark(pos.getX() + 0.3D + world.rand.nextFloat() * 0.4F, pos.getY() + 0.3D + world.rand.nextFloat() * 0.4F, pos.getZ() + 0.3D + world.rand.nextFloat() * 0.4F,
                    2.0F + random.nextFloat(), r, g, b, 0.8F);
        }
    }
}