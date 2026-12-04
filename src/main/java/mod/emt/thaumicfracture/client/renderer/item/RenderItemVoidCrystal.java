package mod.emt.thaumicfracture.client.renderer.item;

import mod.emt.thaumicfracture.blocks.BlockVoidCrystal;
import mod.emt.thaumicfracture.client.renderer.tile.RenderTileVoidCrystal;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;

public class RenderItemVoidCrystal extends TileEntityItemStackRenderer {
    private final RenderTileVoidCrystal renderer = new RenderTileVoidCrystal();

    @Override
    public void renderByItem(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        if (!(block instanceof BlockVoidCrystal)) {
            return;
        }
        BlockVoidCrystal crystal = (BlockVoidCrystal) block;
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.5F, 0.5F, 0.5F);
        GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        renderer.renderCrystal(EnumFacing.UP, 0.0D, 0.0D, 0.0D, crystal.getCrystalSeed(), 0.0F, crystal.getCrystalColor(), crystal.isMixedCrystal(), crystal.isPrimalCrystal(), true);
        GlStateManager.popMatrix();
    }
}