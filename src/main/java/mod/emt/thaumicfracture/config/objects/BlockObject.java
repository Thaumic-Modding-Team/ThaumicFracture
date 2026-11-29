package mod.emt.thaumicfracture.config.objects;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

public class BlockObject {
    public String block;
    public int meta;

    public Block getBlock() {
        Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(this.block));
        return block != null ? block : Blocks.AIR;
    }

    public IBlockState getState() {
        Block block = this.getBlock();
        return block != Blocks.AIR ? this.getBlock().getStateFromMeta(this.meta) : Blocks.AIR.getDefaultState();
    }
}
