package mod.emt.thaumicfracture.items;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.BlockPortalFrame;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.TeleporterWaysBetween;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import mod.emt.thaumicfracture.utils.helpers.PlayerHelper;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.block.BlockEndPortal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.IRarity;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import thaumcraft.common.entities.EntityFluxRift;

import java.util.List;
import java.util.Objects;

// TODO: Remove when the way to get to the dimension becomes finalized
public class ItemFractureKnife extends Item {
    public ItemFractureKnife() {
        this.setRegistryName(ThaumicFracture.MOD_ID, "fracture_knife");
        this.setTranslationKey(Objects.requireNonNull(this.getRegistryName()).toString());
        this.setCreativeTab(ThaumicFracture.tabTF);
        this.setMaxStackSize(1);
    }

    @Override
    public @NotNull ActionResult<ItemStack> onItemRightClick(@NotNull World world, @NotNull EntityPlayer player, @NotNull EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if(!world.isRemote && player instanceof EntityPlayerMP && !(player instanceof FakePlayer)) {
            int currDimension = world.provider.getDimension();
            int waysBetweenId = ConfigHandlerTF.theWaysBetween.dimensionId;

            if(player.isCreative() && player.isSneaking()) {
                //Creative teleporting
                if(currDimension == waysBetweenId) {
                    BlockPos portalPos = this.getPortalPosition(stack);
                    TileEntity tile = world.getTileEntity(portalPos);

                    if (tile instanceof TileEldritchPlatformCenter) {
                        SerializablePosition position = ((TileEldritchPlatformCenter) tile).getSavedPosition(player);
                        PlayerHelper.teleportPlayer(player, position, false);
                    } else {
                        World targetWorld = WorldHelper.getWorldObject(0, true);
                        SerializablePosition position = new SerializablePosition(targetWorld, player.getBedLocation(0));
                        PlayerHelper.teleportPlayer(player, position, false);
                    }
                } else {
                    this.teleportToTheWaysBetween(world, player, stack);
                }

                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            } else {
                if(currDimension == waysBetweenId) {
                    //TODO:
                    //  If not in The Ways Between, right-clicking on a rift will teleport the player to the dimension.
                    //  If in The Ways Between, right-clicking while standing on the teleport platform will teleport the player to the overworld.
                    //  If in The Ways Between, right-clicking while not standing on the teleport platform will spawn a particle indicating the
                    //      direction of the platform from the player.




                    TileEldritchPlatformCenter tile = this.getPlatformTileEntity(world, player);
                    if(tile != null) {
                        //Teleporting from platform to original dimension and position
                        this.leaveTheWaysBetween(world, player, stack, tile);
                    } else {
                        //Particles pointing to portal
                        this.pointToPortal(player, stack);
                    }
                    return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                } else {
                    //Right-clicking a rift to teleport to The Ways Between
                    RayTraceResult trace = PlayerHelper.rayTraceEntities(player, 1.0f);
                    if(trace != null && trace.typeOfHit == RayTraceResult.Type.ENTITY && trace.entityHit instanceof EntityFluxRift) {
                        this.teleportToTheWaysBetween(world, player, stack);
                        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                    }
                }
            }
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }


    public void teleportToTheWaysBetween(World world, EntityPlayer player, ItemStack stack) {
        int waysBetweenId = ConfigHandlerTF.theWaysBetween.dimensionId;
        World targetWorld = WorldHelper.getWorldObject(waysBetweenId, true);
        if (targetWorld != null) {
            player.changeDimension(waysBetweenId, new TeleporterWaysBetween(new SerializablePosition(player), stack));
        }
        //TODO: Sound effect?
    }

    public void leaveTheWaysBetween(World world, EntityPlayer player, ItemStack stack, TileEldritchPlatformCenter tile) {
        //Teleporting from platform to original dimension and position
        SerializablePosition tpPosition = tile.getSavedPosition(player);
        if (tpPosition.isEmpty()) {
            ThaumicFracture.LOGGER.error("Unable to find saved teleport position for {}. Teleporting player to spawn.", player.getGameProfile().getName());
            tpPosition = new SerializablePosition(WorldHelper.getWorldObject(0, true), player.getBedLocation(0));
        }
        PlayerHelper.teleportPlayer(player, tpPosition, false);

        //TODO: Sound effect?
    }

    public void pointToPortal(EntityPlayer player, ItemStack stack) {
        //Particles pointing to portal
        BlockPos portalPos = this.getPortalPosition(stack);
        if(portalPos != BlockPos.ORIGIN) {
            double x = portalPos.getX() + 0.5;
            double y = portalPos.getY() + 0.5;
            double z = portalPos.getZ() + 0.5;
            //TODO: Particles pointing to the portal

        }
    }







    @Nullable
    public TileEldritchPlatformCenter getPlatformTileEntity(World world, EntityPlayer player) {
        BlockPos down = player.getPosition().offset(EnumFacing.DOWN);
        IBlockState state = world.getBlockState(down);
        if(state.getBlock() instanceof BlockPortalFrame) {
            for(int x = -1; x <= 1; x++) {
                for(int z = -1; z <= 1; z++) {
                    BlockPos checkPos = down.add(x, 0, z);
                    TileEntity tile = world.getTileEntity(checkPos);
                    if(tile instanceof TileEldritchPlatformCenter) {
                        return (TileEldritchPlatformCenter) tile;
                    }
                }
            }
        }
        return null;
    }

    public BlockPos getPortalPosition(ItemStack stack) {
        return stack.getTagCompound() != null ? BlockPos.fromLong(stack.getTagCompound().getLong("portalPos")) : BlockPos.ORIGIN;
    }

    public void setPortalPosition(ItemStack stack, BlockPos pos) {
        stack.setTagInfo("portalPos", new NBTTagLong(pos.toLong()));
    }
















    @Override
    public @NotNull IRarity getForgeRarity(@NotNull ItemStack stack) {
        return EnumRarity.EPIC;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World worldIn, @NotNull List<String> tooltip, @NotNull ITooltipFlag flagIn) {
        if(Minecraft.getMinecraft().player != null && Minecraft.getMinecraft().player.isCreative()) {
            tooltip.add("tooltip.thaumicfracture:fracture_knife.creative");
        }
    }
}