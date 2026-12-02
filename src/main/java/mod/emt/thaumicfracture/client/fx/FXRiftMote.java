package mod.emt.thaumicfracture.client.fx;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import thaumcraft.client.fx.particles.FXGeneric;

@SideOnly(Side.CLIENT)
public class FXRiftMote extends FXGeneric {
    private final EntityPlayer player;
    private final Vec3d origin;
    private final int travelTime;
    private final int orbitTime;
    private final double phase;
    private final double orbitSpeed;
    private final double orbitRadius;
    private final double orbitHeight;
    private final double curveDirection;

    public FXRiftMote(World world, EntityPlayer player, double x, double y, double z, float red, float green, float blue, float scale, float progress) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        this.player = player;
        this.origin = new Vec3d(x, y, z);
        this.phase = rand.nextDouble() * Math.PI * 2.0D;
        this.orbitSpeed = 0.25D + progress * 0.25D;
        this.orbitRadius = 0.7D + rand.nextDouble() * 0.35D;
        this.orbitHeight = 0.25D + rand.nextDouble() * 0.65D;
        this.curveDirection = rand.nextBoolean() ? 1.0D : -1.0D;
        double distance = origin.distanceTo(new Vec3d(player.posX, player.posY + player.height * 0.5D, player.posZ));
        this.travelTime = MathHelper.clamp((int) Math.ceil(distance / 0.4D), 6, 18);
        this.orbitTime = 20 + rand.nextInt(15);
        this.setGridSize(64);
        this.setParticles(512, 16, 1);
        this.setLoop(true);
        this.setLayer(0);
        this.setMaxAge(travelTime + orbitTime);
        this.setRBGColorF(red, green, blue, red * 0.5F + 0.5F, green * 0.5F + 0.5F, blue * 0.5F + 0.5F);
        this.setAlphaF(0.0F, 0.85F, 1.0F, 0.8F, 0.0F);
        this.setScale(scale * 0.5F, scale, scale, scale * 0.75F, scale * 0.15F);
        this.setGravity(0.0F);
        this.setSlowDown(1.0D);
        this.setWind(0.0D);
        this.setRandomMovementScale(0.0F, 0.0F, 0.0F);
        this.canCollide = false;
    }

    @Override
    public void onUpdate() {
        if (player.isDead || player.world != this.world || particleAge >= particleMaxAge) {
            this.setExpired();
            return;
        }

        int age = particleAge + 1;
        Vec3d next;

        if (age <= travelTime) {
            next = this.getTravelPosition(age);
        } else {
            next = this.getOrbitPosition(age - travelTime);
        }

        this.motionX = next.x - this.posX;
        this.motionY = next.y - this.posY;
        this.motionZ = next.z - this.posZ;
        super.onUpdate();
    }

    private Vec3d getTravelPosition(int age) {
        double progress = MathHelper.clamp((double) age / travelTime, 0.0D, 1.0D);
        double angle = phase - (1.0D - progress) * Math.PI * curveDirection;
        double tx = player.posX + Math.cos(angle) * orbitRadius;
        double ty = player.posY + player.height * orbitHeight;
        double tz = player.posZ + Math.sin(angle) * orbitRadius;
        double curve = Math.sin(progress * Math.PI) * 0.65D;
        double x = origin.x + (tx - origin.x) * progress + Math.cos(angle) * curve;
        double y = origin.y + (ty - origin.y) * progress + curve;
        double z = origin.z + (tz - origin.z) * progress + Math.sin(angle) * curve;
        return new Vec3d(x, y, z);
    }

    private Vec3d getOrbitPosition(int age) {
        double progress = MathHelper.clamp((double) age / orbitTime, 0.0D, 1.0D);
        double angle = phase + age * orbitSpeed * curveDirection;
        double radius = orbitRadius * (1.0D - progress * 0.65D);
        double x = player.posX + Math.cos(angle) * radius;
        double y = player.posY + player.height * orbitHeight + progress * 0.35D + Math.sin(angle * 0.5D) * 0.15D * Math.min(1.0D, age / 4.0D);
        double z = player.posZ + Math.sin(angle) * radius;
        return new Vec3d(x, y, z);
    }

    @Override
    public int getBrightnessForRender(float partialTick) {
        return 0xF000F0;
    }
}