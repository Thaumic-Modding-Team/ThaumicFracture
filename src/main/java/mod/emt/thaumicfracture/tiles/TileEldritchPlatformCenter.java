package mod.emt.thaumicfracture.tiles;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ITickable;
import org.jetbrains.annotations.NotNull;
import thecodex6824.thaumicaugmentation.common.tile.TileStarfieldGlass;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TileEldritchPlatformCenter extends TileStarfieldGlass implements ITickable {
    @Override
    public void update() {
        if (this.world != null && this.world.isRemote) {
            ThaumicFracture.proxy.playKeystoneSound(this);
        }
    }
}
