package mod.emt.thaumicfracture.items;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.blocks.BlockPortalFrame;
import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.dimension.TeleporterWaysBetween;
import mod.emt.thaumicfracture.utils.helpers.PlayerHelper;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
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
                    this.leaveTheWaysBetween(world, player);
                } else {
                    this.teleportToTheWaysBetween(world, player, stack);
                }
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            } else {
                if(currDimension == waysBetweenId) {
                    if(this.isOnPlatform(world, player)) {
                        //Teleporting from platform to original dimension and position
                        this.leaveTheWaysBetween(world, player);
                    } else {
                        //Particles pointing to portal
                        this.pointToPortal(player);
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
            player.changeDimension(waysBetweenId, new TeleporterWaysBetween(new SerializablePosition(player)));
        }
        //TODO: Sound effect?
    }

    public void leaveTheWaysBetween(World world, EntityPlayer player) {
        //Teleporting from platform to original dimension and position
        SerializablePosition tpPosition = PlayerHelper.getSavedPlayerPosition(world.provider.getDimension(), player);
        if (tpPosition.isEmpty()) {
            ThaumicFracture.LOGGER.error("Unable to find saved teleport position for {}. Teleporting player to spawn.", player.getGameProfile().getName());
            World overworld = WorldHelper.getWorldObject(0, true);
            BlockPos spawnPos = player.getBedLocation(0);
            if(spawnPos == null) {
                spawnPos = world.getTopSolidOrLiquidBlock(overworld.getSpawnPoint());
            }
            tpPosition = new SerializablePosition(overworld, spawnPos);
        }
        PlayerHelper.teleportPlayer(player, tpPosition, false);

        //TODO: Sound effect?
    }

    public void pointToPortal(EntityPlayer player) {
        //Particles pointing to portal
        BlockPos portalPos = player.world.findNearestStructure(LibNames.STRUCTURE_PORTAL, player.getPosition(), false);
        if(portalPos != null) {
            double x = portalPos.getX() + 0.5;
            double y = portalPos.getY() + 0.5;
            double z = portalPos.getZ() + 0.5;
            //TODO: Network message spawning particles pointing to the portal
        }
    }

    public boolean isOnPlatform(World world, EntityPlayer player) {
        return world.getBlockState(player.getPosition().offset(EnumFacing.DOWN)).getBlock() instanceof BlockPortalFrame;
    }

    @Override
    public @NotNull IRarity getForgeRarity(@NotNull ItemStack stack) {
        return EnumRarity.EPIC;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(@NotNull ItemStack stack, @Nullable World worldIn, @NotNull List<String> tooltip, @NotNull ITooltipFlag flagIn) {
        if(Minecraft.getMinecraft().player != null && Minecraft.getMinecraft().player.isCreative()) {
            tooltip.add(I18n.format("tooltip.thaumicfracture:fracture_knife.creative"));
        }
    }
}