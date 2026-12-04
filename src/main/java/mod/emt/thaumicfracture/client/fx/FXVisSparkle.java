package mod.emt.thaumicfracture.client.fx;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.client.fx.particles.FXGeneric;

@SideOnly(Side.CLIENT)
public class FXVisSparkle extends FXGeneric {
    private static final EnumFacing[] DIRECTIONS = {
            EnumFacing.WEST, EnumFacing.EAST,
            EnumFacing.DOWN, EnumFacing.UP,
            EnumFacing.NORTH, EnumFacing.SOUTH
    };

    private final float originalScale;

    public FXVisSparkle(World world, double x, double y, double z, Aspect aspect) {
        this(world, x, y, z, aspect.getColor());
        if (aspect == Aspect.ENTROPY) {
            this.setLayer(1);
        }
    }

    public FXVisSparkle(World world, double x, double y, double z, int color) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        int multiplier = 3 + world.rand.nextInt(3);
        int age = 3 * multiplier;
        float scale = (0.5F + world.rand.nextFloat() * 0.5F) * 2.0F * 1.75F;
        this.originalScale = scale;
        this.setSize(0.01F, 0.01F);
        this.setMaxAge(age);
        this.setGravity(0.1F);
        this.setSlowDown(0.91D);
        this.setNoClip(false);
        this.setGridSize(64);
        this.setParticles(256, 3, multiplier);
        this.setLoop(true);
        this.setLayer(0);
        this.setAlphaF(1.0F);
        this.setScale(scale * (age + 1.0F) / age, scale / age);
        float brightness = 0.75F + world.rand.nextFloat() * 0.25F;
        float r = ((color >> 16) & 255) / 255.0F * brightness;
        float g = ((color >> 8) & 255) / 255.0F * brightness;
        float b = (color & 255) / 255.0F * brightness;
        this.setRBGColorF(r, g, b);
    }

    @Override
    public void onUpdate() {
        this.motionY -= 0.04D * this.particleGravity;
        this.pushOutOfBlock();
        float gravity = this.particleGravity;
        this.particleGravity = 0.0F;
        super.onUpdate();
        this.particleGravity = gravity;
    }

    protected void pushOutOfBlock() {
        BlockPos pos = new BlockPos(this.posX, this.posY, this.posZ);

        if (!this.world.getBlockState(pos).isFullCube()) {
            return;
        }

        double x = this.posX - pos.getX();
        double y = this.posY - pos.getY();
        double z = this.posZ - pos.getZ();
        double[] distances = {
                x, 1.0D - x,
                y, 1.0D - y,
                z, 1.0D - z
        };

        EnumFacing direction = null;
        double nearest = Double.MAX_VALUE;

        for (int i = 0; i < DIRECTIONS.length; i++) {
            EnumFacing side = DIRECTIONS[i];

            if (!this.world.getBlockState(pos.offset(side)).isOpaqueCube() && distances[i] < nearest) {
                nearest = distances[i];
                direction = side;
            }
        }

        float speed = this.rand.nextFloat() * 0.05F + 0.025F;
        float drift = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;

        if (direction == null) {
            return;
        }

        switch (direction) {
            case WEST:
                this.motionX = -speed;
                this.motionY = this.motionZ = drift;
                break;
            case EAST:
                this.motionX = speed;
                this.motionY = this.motionZ = drift;
                break;
            case DOWN:
                this.motionY = -speed;
                this.motionX = this.motionZ = drift;
                break;
            case UP:
                this.motionY = speed;
                this.motionX = this.motionZ = drift;
                break;
            case NORTH:
                this.motionZ = -speed;
                this.motionX = this.motionY = drift;
                break;
            case SOUTH:
                this.motionZ = speed;
                this.motionX = this.motionY = drift;
                break;
        }
    }

    public void setScale(float multiplier) {
        float scale = this.originalScale * multiplier;
        int age = this.particleMaxAge;
        this.setScale(scale * (age + 1.0F) / age, scale / age);
    }

    @Override
    public int getBrightnessForRender(float partialTicks) {
        return 0xF000F0;
    }
}