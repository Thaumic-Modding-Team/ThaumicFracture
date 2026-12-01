package mod.emt.thaumicfracture.items;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.TeleporterWaysBetween;
import mod.emt.thaumicfracture.utils.helpers.PlayerHelper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
                int targetDimension = currDimension == waysBetweenId ? 0 : waysBetweenId;

                if (player.dimension != targetDimension) {
                    DimensionManager.initDimension(targetDimension);
                    WorldServer targetWorld = DimensionManager.getWorld(targetDimension);

                    if (targetWorld != null) {
                        player.changeDimension(targetDimension, new TeleporterWaysBetween());
                    }
                }
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            } else {
                if(currDimension == waysBetweenId) {
                    //TODO:
                    //  If not in The Ways Between, right-clicking on a rift will teleport the player to the dimension.
                    //  If in The Ways Between, right-clicking while standing on the teleport platform will teleport the player to the overworld.
                    //  If in The Ways Between, right-clicking while not standing on the teleport platform will spawn a particle indicating the
                    //      direction of the platform from the player.
                    TileEntity tile = this.getPlatformTileEntity(world, player);
                    if(tile != null) {

                    } else {

                    }

                } else {
                    RayTraceResult trace = PlayerHelper.rayTraceEntities(player, 1.0f);
                    if(trace != null && trace.typeOfHit == RayTraceResult.Type.ENTITY && trace.entityHit instanceof EntityFluxRift) {
                        DimensionManager.initDimension(waysBetweenId);
                        WorldServer targetWorld = DimensionManager.getWorld(waysBetweenId);
                        if (targetWorld != null) {
                            player.changeDimension(waysBetweenId, new TeleporterWaysBetween());
                        }

                        //TODO: Sound effect?
                        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                    }
                    return new ActionResult<>(EnumActionResult.FAIL, stack);
                }
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Nullable
    public TileEntity getPlatformTileEntity(World world, EntityPlayer player) {
        BlockPos down = player.getPosition().offset(EnumFacing.DOWN);
        IBlockState state = world.getBlockState(down);
        //TODO: Check for platform and scan nearby for tile entity
        return null;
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