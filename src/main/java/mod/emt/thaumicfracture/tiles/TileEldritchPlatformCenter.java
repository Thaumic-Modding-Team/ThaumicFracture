package mod.emt.thaumicfracture.tiles;

import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraft.util.ITickable;
import thecodex6824.thaumicaugmentation.common.tile.TileStarfieldGlass;

public class TileEldritchPlatformCenter extends TileStarfieldGlass implements ITickable {
    @Override
    public void update() {
        if (this.world != null && this.world.isRemote) {
            ThaumicFracture.proxy.playKeystoneSound(this);
        }
    }
}
