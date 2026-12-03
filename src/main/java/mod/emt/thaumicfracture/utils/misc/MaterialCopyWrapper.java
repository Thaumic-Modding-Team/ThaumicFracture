package mod.emt.thaumicfracture.utils.misc;

import mod.emt.thaumicfracture.config.objects.BlockObject;
import mod.emt.thaumicfracture.config.objects.MaterialCopyObject;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.fml.common.Loader;

import java.util.Arrays;

public class MaterialCopyWrapper {
    private final MaterialCopyObject jsonObject;
    private final boolean modLoaded;
    private Block copiedBlock;
    private int copiedMeta;

    public MaterialCopyWrapper(MaterialCopyObject object) {
        this.jsonObject = object;
        this.modLoaded = Arrays.stream(this.jsonObject.modIds).anyMatch(Loader::isModLoaded);
        this.copiedBlock = null;
        this.copiedMeta = 0;
    }

    public boolean shouldLoad(boolean checkBlock) {
        return this.modLoaded && (!checkBlock || this.getCopiedBlock() != Blocks.AIR);
    }

    public String getTypeString() {
        return this.jsonObject.type;
    }

    public Block getCopiedBlock() {
        if(this.copiedBlock == null) {
            for(BlockObject obj : this.jsonObject.copiedMaterials) {
                Block test = obj.getBlock();
                if(test != Blocks.AIR) {
                    this.copiedBlock = test;
                    this.copiedMeta = obj.meta;
                    break;
                }
            }
        }
        return this.copiedBlock != null ? this.copiedBlock : (this.copiedBlock = Blocks.AIR);
    }

    public int getCopiedMeta() {
        //Ensuring the metadata is initialized
        this.getCopiedBlock();
        return this.copiedMeta;
    }

    public String[] getOreDicts() {
        return this.jsonObject.oreDicts != null ? this.jsonObject.oreDicts : new String[0];
    }
}
