package mod.emt.thaumicfracture.dimension;

import mod.emt.thaumicfracture.registry.ModBlocksTF;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ITeleporter;
import org.jetbrains.annotations.Nullable;

// TODO: This is a placeholder to get the item teleport to work
// It should be reworked when the actual way to get to the dimension is done
public class TeleporterWaysBetween implements ITeleporter {
    private final SerializablePosition previousPosition;

    public TeleporterWaysBetween(SerializablePosition previousPosition) {
        this.previousPosition = previousPosition;
    }

    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        double x = Math.floor(entity.posX) + 0.5D;
        double z = Math.floor(entity.posZ) + 0.5D;
        int y = world.getTopSolidOrLiquidBlock(new net.minecraft.util.math.BlockPos(x, 0, z)).getY();
        entity.setLocationAndAngles(x, y, z, yaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;

        //TODO:
        //  Search for nearby portals and place the player at them if they are close enough. Add the player prevPosition to the tile.
        //  If no portals are close enough, create the new portal and add the previousPosition and player to the tile.
    }

    public void createPortalStructure(World world, BlockPos center) {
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
    }
}
