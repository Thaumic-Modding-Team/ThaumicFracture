package mod.emt.thaumicfracture.utils.world;

import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.common.util.Constants;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class WorldSavedDataTF extends WorldSavedData {
    public static final String ID = "ThaumicFracture-SaveData";
    private final Map<String, Set<BlockPos>> structurePositions = new HashMap<>();
    private final Map<UUID, SerializablePosition> savedPlayerPositions = new HashMap<>();

    public WorldSavedDataTF(String name) {
        super(name);
    }

    public WorldSavedDataTF() {
        this(ID);
    }

    public Set<BlockPos> getStructurePositions(String structure) {
        return this.structurePositions.getOrDefault(structure, new HashSet<>());
    }

    public void setStructurePosition(String structure, BlockPos pos) {
        this.structurePositions.putIfAbsent(structure, new HashSet<>());
        this.structurePositions.get(structure).add(pos);
        this.markDirty();
    }

    public SerializablePosition getSavedPlayerPosition(EntityPlayer player) {
        return this.savedPlayerPositions.getOrDefault(player.getGameProfile().getId(), SerializablePosition.EMPTY);
    }

    public void setSavedPlayerPosition(EntityPlayer player, SerializablePosition position) {
        this.savedPlayerPositions.put(player.getGameProfile().getId(), position);
        this.markDirty();
    }

    @Override
    public void readFromNBT(@NotNull NBTTagCompound nbt) {
        //Structure Data
        this.structurePositions.clear();
        NBTTagCompound structureTag = nbt.getCompoundTag("structureData");
        for(String key : structureTag.getKeySet()) {
            this.structurePositions.putIfAbsent(key, new HashSet<>());
            NBTTagList list = structureTag.getTagList(key, Constants.NBT.TAG_LONG);

            for(int i = 0; i < list.tagCount(); i++) {
                NBTTagLong tagLong = (NBTTagLong) list.get(i);
                BlockPos pos = BlockPos.fromLong(tagLong.getLong());
                this.structurePositions.get(key).add(pos);
            }
        }

        //Teleport Data
        this.savedPlayerPositions.clear();
        NBTTagCompound savedPosTag = nbt.getCompoundTag("playerPositions");
        for(String key : savedPosTag.getKeySet()) {
            UUID playerId = UUID.fromString(key);
            SerializablePosition position = new SerializablePosition(savedPosTag.getCompoundTag(key));
            this.savedPlayerPositions.put(playerId, position);
        }
    }

    @Override
    public @NotNull NBTTagCompound writeToNBT(@NotNull NBTTagCompound compound) {
        //Structure Data
        NBTTagCompound structureData = new NBTTagCompound();
        this.structurePositions.forEach((name, positions) -> {
            NBTTagList posList = new NBTTagList();
            for(BlockPos pos : positions) {
                posList.appendTag(new NBTTagLong(pos.toLong()));
            }
            structureData.setTag(name, posList);
        });
        compound.setTag("structureData", structureData);

        //Teleportation Data
        NBTTagCompound positionsTag = new NBTTagCompound();
        this.savedPlayerPositions.forEach((playerId, position) -> positionsTag.setTag(playerId.toString(), position.serializeNBT()));
        compound.setTag("playerPositions", positionsTag);

        return compound;
    }
}
