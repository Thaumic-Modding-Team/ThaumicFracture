package mod.emt.thaumicfracture.client.renderer.tile;

import mod.emt.thaumicfracture.client.model.ModelVoidCrystal;
import mod.emt.thaumicfracture.tiles.TileVoidCrystal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import thaumcraft.Thaumcraft;

import java.util.Random;

public class RenderTileVoidCrystal extends TileEntitySpecialRenderer<TileVoidCrystal> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Thaumcraft.MODID, "textures/models/crystal.png");
    private final ModelVoidCrystal model = new ModelVoidCrystal();

    private static final int[] PRIMAL_COLORS = {
            0xEECCFF, // Ordo
            0xFFFF7E, // Aer
            0xFF3C01, // Ignis
            0x0090FF, // Aqua
            0x00A000, // Terra
            0x555577  // Perditio
    };

    protected void translateFromOrientation(EnumFacing facing, double x, double y, double z) {
        switch (facing) {
            case DOWN:
                GlStateManager.translate(x + 0.5D, y + 1.3D, z + 0.5D);
                GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
                break;
            case NORTH:
                GlStateManager.translate(x + 0.5D, y + 0.5D, z + 1.3D);
                GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case SOUTH:
                GlStateManager.translate(x + 0.5D, y + 0.5D, z - 0.3D);
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                break;
            case WEST:
                GlStateManager.translate(x + 1.3D, y + 0.5D, z + 0.5D);
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case EAST:
                GlStateManager.translate(x - 0.3D, y + 0.5D, z + 0.5D);
                GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
                break;
            case UP:
            default:
                GlStateManager.translate(x + 0.5D, y - 0.3D, z + 0.5D);
                break;
        }
    }

    protected void drawCrystal(EnumFacing facing, double x, double y, double z, float angle1, float angle2, Random rand, int color, float size, float ticks, boolean inventory) {
        float shade = MathHelper.sin((ticks + rand.nextInt(10)) / (5.0F + rand.nextFloat())) * 0.075F + 0.925F;
        float r = ((color >> 16) & 255) / 220.0F;
        float g = ((color >> 8) & 255) / 220.0F;
        float b = (color & 255) / 220.0F;

        GlStateManager.pushMatrix();
        translateFromOrientation(facing, x, y, z);
        GlStateManager.rotate(angle1, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(angle2, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale((0.15F + rand.nextFloat() * 0.075F) * size, (0.5F + rand.nextFloat() * 0.1F) * size, (0.15F + rand.nextFloat() * 0.05F) * size);

        if (!inventory) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 210.0F * shade, 0.0F);
        }

        GlStateManager.color(r, g, b, 1.0F);
        model.render();
        GlStateManager.popMatrix();
    }

    protected int getShardColor(int color, boolean mixed, boolean primal, int index, float ticks) {
        if (primal) {
            float progress = ticks / 12.0F + index;
            int cycle = MathHelper.floor(progress);
            float blend = progress - cycle;
            int currentColor = PRIMAL_COLORS[Math.floorMod(cycle, PRIMAL_COLORS.length)];
            int nextColor = PRIMAL_COLORS[Math.floorMod(cycle + 1, PRIMAL_COLORS.length)];
            blend = blend * blend * (3.0F - 2.0F * blend);
            return interpolateColor(currentColor, nextColor, blend);
        }

        if (mixed) {
            return PRIMAL_COLORS[index % PRIMAL_COLORS.length];
        }

        return color;
    }

    protected int interpolateColor(int start, int end, float blend) {
        int r1 = (start >> 16) & 255;
        int g1 = (start >> 8) & 255;
        int b1 = start & 255;
        int r2 = (end >> 16) & 255;
        int g2 = (end >> 8) & 255;
        int b2 = end & 255;
        int r = Math.round(r1 + (r2 - r1) * blend);
        int g = Math.round(g1 + (g2 - g1) * blend);
        int b = Math.round(b1 + (b2 - b1) * blend);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public void render(TileVoidCrystal tile, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        BlockPos pos = tile.getPos();
        long seed = tile.getCrystalSeed() + pos.getX() + (long) pos.getY() * pos.getZ();
        renderCrystal(tile.getFacing(), x, y, z, seed, partialTicks, tile.getCrystalColor(), tile.isMixedCrystal(), tile.isPrimalCrystal(), false);
    }

    public void renderCrystal(EnumFacing facing, double x, double y, double z, long seed, float partialTicks, int color, boolean mixed, boolean primal, boolean inventory) {
        Minecraft mc = Minecraft.getMinecraft();
        Random rand = new Random(seed);
        float ticks = mc.player != null ? mc.player.ticksExisted + partialTicks : 0.0F;
        float previousLightX = OpenGlHelper.lastBrightnessX;
        float previousLightY = OpenGlHelper.lastBrightnessY;

        mc.getTextureManager().bindTexture(TEXTURE);
        GlStateManager.pushMatrix();

        if (!inventory) {
            GlStateManager.enableBlend();
            GlStateManager.enableNormalize();
            GlStateManager.enableRescaleNormal();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        }

        drawCrystal(facing, x, y, z, (rand.nextFloat() - rand.nextFloat()) * 5.0F, (rand.nextFloat() - rand.nextFloat()) * 5.0F, rand, getShardColor(color, mixed, primal, 0, ticks), 1.1F, ticks, inventory);

        for (int i = 1; i < 6; i++) {
            float angle1 = rand.nextInt(36) + 72 * i;
            float angle2 = 15 + rand.nextInt(15);
            drawCrystal(facing, x, y, z, angle1, angle2, rand, getShardColor(color, mixed, primal, i, ticks), 0.8F, ticks, inventory);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        if (!inventory) {
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableNormalize();
            GlStateManager.disableBlend();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, previousLightX, previousLightY);
        }

        GlStateManager.popMatrix();
    }
}