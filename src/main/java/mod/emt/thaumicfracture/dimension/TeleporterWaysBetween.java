package mod.emt.thaumicfracture.dimension;

import mod.emt.thaumicfracture.config.ConfigHandlerTF;
import mod.emt.thaumicfracture.items.ItemFractureKnife;
import mod.emt.thaumicfracture.registry.ModBlocksTF;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import mod.emt.thaumicfracture.utils.helpers.PlayerHelper;
import mod.emt.thaumicfracture.utils.helpers.WorldHelper;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import mod.emt.thaumicfracture.utils.world.WorldSavedDataTF;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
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

    public TeleporterWaysBetween(SerializablePosition previousPosition) {
        this.previousPosition = previousPosition;
    }

    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        BlockPos structurePos = world.findNearestStructure(LibNames.STRUCTURE_PORTAL, entity.getPosition(), false);
        if(structurePos != null) {
            double x = structurePos.getX() + 0.5;
            double y = structurePos.getY() + 1.0;
            double z = structurePos.getZ() + 0.5;
            entity.setLocationAndAngles(x, y, z, yaw, entity.rotationPitch);
            entity.motionX = 0.0D;
            entity.motionY = 0.0D;
            entity.motionZ = 0.0D;
        } else {
            double x = Math.floor(entity.posX) + 0.5D;
            double z = Math.floor(entity.posZ) + 0.5D;
            int y = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).getY();
            entity.setLocationAndAngles(x, y, z, yaw, entity.rotationPitch);
            entity.motionX = 0.0D;
            entity.motionY = 0.0D;
            entity.motionZ = 0.0D;
        }
        if(entity instanceof EntityPlayer) {
            PlayerHelper.savePlayerPosition(world.provider.getDimension(), (EntityPlayer) entity, this.previousPosition);
        }
    }
}
