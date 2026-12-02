package mod.emt.thaumicfracture.client.fx;

import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.client.fx.other.FXVoidStream;

@SideOnly(Side.CLIENT)
public class FXFractureStream extends FXVoidStream {
    private final Vec3d origin;
    private final Vec3d target;
    private final Vec3d perpendicular;
    private final Vec3d secondary;
    private final double distance;
    private final double speed;
    private final double amplitude;
    private final double frequency;
    private final double phase;
    private double travelled;
    private boolean reachedTarget;

    public FXFractureStream(World world, double x, double y, double z, double tx, double ty, double tz, int seed, float scale, double speed) {
        super(world, x, y, z, tx, ty, tz, seed, scale);
        this.origin = new Vec3d(x, y, z);
        this.target = new Vec3d(tx, ty, tz);
        Vec3d delta = this.target.subtract(this.origin);
        this.distance = delta.length();
        Vec3d direction = delta.normalize();
        Vec3d axis = Math.abs(direction.y) > 0.95D ? new Vec3d(1.0D, 0.0D, 0.0D) : new Vec3d(0.0D, 1.0D, 0.0D);
        this.perpendicular = direction.crossProduct(axis).normalize();
        this.secondary = direction.crossProduct(this.perpendicular).normalize();
        this.speed = Math.max(0.01D, speed);
        this.amplitude = 0.25D + world.rand.nextDouble() * 0.25D;
        this.frequency = 2.5D + world.rand.nextDouble() * 2.0D;
        this.phase = world.rand.nextDouble() * Math.PI * 2.0D;
        this.length = 16;
        this.particleGravity = 0.0F;
        this.canCollide = false;
        this.particleMaxAge = (int) Math.ceil(this.distance / this.speed) + this.length + 10;
    }

    @Override
    public void onUpdate() {
        if (this.reachedTarget || this.distance <= 0.1D) {
            this.reachedTarget = true;
            this.particleScale = 0.0F;
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            super.onUpdate();
            return;
        }

        this.travelled = Math.min(this.travelled + this.speed, this.distance - 0.05D);
        double progress = this.travelled / this.distance;
        double envelope = Math.sin(progress * Math.PI);
        double angle = this.travelled * this.frequency + this.phase;
        double wave = Math.sin(angle) * this.amplitude * envelope;
        double twist = Math.cos(angle) * this.amplitude * envelope * 0.6D;
        Vec3d next = this.origin.add(this.target.subtract(this.origin).scale(progress)).add(this.perpendicular.scale(wave)).add(this.secondary.scale(twist));
        this.motionX = next.x - this.posX;
        this.motionY = next.y - this.posY;
        this.motionZ = next.z - this.posZ;
        super.onUpdate();

        if (this.travelled >= this.distance - 0.05D) {
            this.reachedTarget = true;
        }
    }
}