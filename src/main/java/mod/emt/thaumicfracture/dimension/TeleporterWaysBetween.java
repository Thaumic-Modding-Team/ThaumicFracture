package mod.emt.thaumicfracture.dimension;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.items.ItemFractureKnife;
import mod.emt.thaumicfracture.registry.ModBlocksTF;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import mod.emt.thaumicfracture.utils.world.WorldSavedDataTF;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ITeleporter;
import org.jetbrains.annotations.Nullable;
import thaumcraft.api.blocks.BlocksTC;

// TODO: This is a placeholder to get the item teleport to work
// It should be reworked when the actual way to get to the dimension is done
public class TeleporterWaysBetween implements ITeleporter {
    private final SerializablePosition previousPosition;
    private final ItemStack fractureKnife;

    public TeleporterWaysBetween(SerializablePosition previousPosition, ItemStack fractureKnife) {
        this.previousPosition = previousPosition;
        this.fractureKnife = fractureKnife;
    }

    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        double x = Math.floor(entity.posX) + 0.5D;
        double z = Math.floor(entity.posZ) + 0.5D;
        int y = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).getY();
        entity.setLocationAndAngles(x, y, z, yaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;

        //TODO:
        //  Search for nearby portals and place the player at them if they are close enough. Add the player prevPosition to the tile.
        //  If no portals are close enough, create the new portal and add the previousPosition and player to the tile.
    }

    public void teleportPlayerToPortal(TileEldritchPlatformCenter tile, Entity entity, float yaw) {
        double x = tile.getPos().getX() + 0.5;
        double y = tile.getPos().getY() + 1.0;
        double z = tile.getPos().getZ() + 0.5;
        entity.setLocationAndAngles(x, y, z, yaw, entity.rotationPitch);
        entity.motionX = 0;
        entity.motionY = 0;
        entity.motionZ = 0;

        if(entity instanceof EntityPlayer) {
            tile.savePlayerPosition((EntityPlayer) entity, this.previousPosition);
            if(this.fractureKnife.getItem() instanceof ItemFractureKnife) {
                ((ItemFractureKnife) this.fractureKnife.getItem()).setPortalPosition(this.fractureKnife, tile.getPos());
            }
        }
    }

    @Nullable
    public TileEldritchPlatformCenter findNearbyPortal(World world, BlockPos pos, double maximumDistance) {
        BlockPos nearby = world.findNearestStructure(LibNames.STRUCTURE_PORTAL, pos, false);
        if(nearby != null) {
            double maxDistSq = maximumDistance * maximumDistance;
            double distSq = pos.distanceSq(nearby);
            if(distSq <= maxDistSq) {
                TileEntity tile = world.getTileEntity(nearby);
                if (tile instanceof TileEldritchPlatformCenter) {
                    return (TileEldritchPlatformCenter) tile;
                }
            }
        }
        return this.createPortalStructure(world, this.findValidPortalPosition(world, pos));
    }

    public BlockPos findValidPortalPosition(World world, BlockPos start) {
        //TODO: Scan for an empty area that can fit the portal.
        return start;
    }

    public TileEldritchPlatformCenter createPortalStructure(World world, BlockPos center) {
        IBlockState border = ModBlocksTF.ELDRITCH_PLATFORM.getDefaultState();
        for(int x = -1; x <= 1; x++) {
            for(int z = -1; z <= 1; z++) {
                BlockPos pos = center.add(x, 0, z);
                if(x == 0 && z == 0) {
                    //TODO: Create center block and add player position to tile
                } else {
                    world.setBlockState(pos, border);
                }
            }
        }

        for(int offsetX = -1; offsetX <= 1; offsetX += 2) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ += 2) {
                BlockPos xOffset = center.add(offsetX * 2, 1, offsetZ * 2);
                BlockPos zOffset = center.add(offsetX * 2, 1, offsetZ * 2);
                this.tryPlaceNitor(world, xOffset);
                this.tryPlaceNitor(world, zOffset);
            }
        }

        WorldHelper.setStructurePosition(world, center, LibNames.STRUCTURE_PORTAL);

        return (TileEldritchPlatformCenter) world.getTileEntity(center);
    }

    private void tryPlaceNitor(World world, BlockPos pos) {
        if(world.isAirBlock(pos)) {
            world.setBlockState(pos, BlocksTC.nitor.get(EnumDyeColor.PURPLE).getDefaultState());
        } else {
            pos = pos.up();
            if(world.isAirBlock(pos)) {
                world.setBlockState(pos, BlocksTC.nitor.get(EnumDyeColor.PURPLE).getDefaultState());
            }
        }
    }
}
