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
    public Map<UUID, SerializablePosition> savedPositions = new HashMap<>();

    @Override
    public void readFromNBT(@NotNull NBTTagCompound compound) {
        super.readFromNBT(compound);
        NBTTagCompound posTags = compound.getCompoundTag("savedPositions");
        posTags.getKeySet().forEach(key -> this.savedPositions.put(UUID.fromString(key), new SerializablePosition(posTags.getCompoundTag(key))));
    }

    @Override
    public @NotNull NBTTagCompound writeToNBT(@NotNull NBTTagCompound compound) {
        super.writeToNBT(compound);
        NBTTagCompound posTags = new NBTTagCompound();
        this.savedPositions.forEach((playerId, position) -> posTags.setTag(playerId.toString(), position.serializeNBT()));
        compound.setTag("savedPositions", posTags);
        return compound;
    }

    public boolean hasSavedPosition(EntityPlayer player) {
        return !this.getSavedPosition(player).isEmpty();
    }

    public SerializablePosition getSavedPosition(EntityPlayer player) {
        return this.savedPositions.getOrDefault(player.getGameProfile().getId(), SerializablePosition.EMPTY);
    }

    public void savePlayerPosition(EntityPlayer player, SerializablePosition position) {
        this.savedPositions.put(player.getGameProfile().getId(), position);
        this.markDirty();
    }

    @Override
    public void update() {
        if (this.world != null && this.world.isRemote) {
            ThaumicFracture.proxy.playKeystoneSound(this);
        }
    }
}
