package mod.emt.thaumicfracture.blocks;

import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

public class BlockPortalFrameCenter extends BlockPortalFrame {
    public BlockPortalFrameCenter(String name) {
        super(name);
    }

    @Override
    public @NotNull TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEldritchPlatformCenter();
    }
}