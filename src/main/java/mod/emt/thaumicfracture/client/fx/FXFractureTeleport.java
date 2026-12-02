package mod.emt.thaumicfracture.client.fx;

import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.Nullable;
import thaumcraft.client.fx.FXDispatcher;
import thaumcraft.client.fx.ParticleEngine;
import thaumcraft.common.entities.EntityFluxRift;

@SideOnly(Side.CLIENT)
public final class FXFractureTeleport {
    public static void spawnParticles(EntityPlayer player, @Nullable EntityFluxRift rift, boolean platform, float progress) {
        World world = player.world;

        if (rift != null && !rift.isDead) {
            spawnRiftFlashes(world, rift, progress);
            spawnRiftParticles(world, rift, player, progress);
            return;
        }

        if (platform) {
            spawnPlatformParticles(player, progress);
            return;
        }

        spawnCreativeParticles(player, progress);
    }

    private static void spawnCreativeParticles(EntityPlayer player, float progress) {
        World world = player.world;
        FXDispatcher fx = FXDispatcher.INSTANCE;
        double x = player.posX;
        double y = player.posY + player.height * 0.5D;
        double z = player.posZ;
        int count = 2 + (int) (progress * 4.0F);

        for (int i = 0; i < count; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2.0D;
            double radius = 1.2D - progress * 0.8D;
            double px = x + Math.cos(angle) * radius;
            double py = player.posY + world.rand.nextDouble() * player.height;
            double pz = z + Math.sin(angle) * radius;
            float red;
            float green;
            float blue;

            switch (world.rand.nextInt(3)) {
                case 0:
                    red = 0.6F;
                    green = 0.1F;
                    blue = 0.9F;
                    break;
                case 1:
                    red = 0.45F;
                    green = 0.25F;
                    blue = 1.0F;
                    break;
                default:
                    red = 0.8F;
                    green = 0.55F;
                    blue = 1.0F;
                    break;
            }

            Vec3d motion = new Vec3d(x - px, y - py, z - pz).normalize().scale(0.04D + progress * 0.06D);
            fx.drawWispyMotes(px, py, pz, motion.x, motion.y, motion.z, 15, red, green, blue, 0.0F);
        }
    }

    private static void spawnRiftParticles(World world, EntityFluxRift rift, EntityPlayer player, float progress) {
        float sizeFactor = getRiftSizeFactor(rift);
        float visualScale = MathHelper.sqrt(sizeFactor);
        int streamCount = Math.max(1, (int) ((2.0F + progress * 3.0F) * sizeFactor));
        int moteCount = Math.max(3, (int) ((4.0F + progress * 6.0F) * visualScale));
        double x = player.posX;
        double y = player.posY + player.height * 0.5D;
        double z = player.posZ;

        for (int i = 0; i < streamCount; i++) {
            Vec3d source = getRandomRiftPoint(world, rift);
            float scale = (0.065F + progress * 0.045F) * Math.max(0.75F, visualScale);
            double speed = 0.4D + progress * 0.6D;
            ParticleEngine.addEffect(world, new FXFractureStream(world, source.x, source.y, source.z, x, y, z, world.rand.nextInt(10000), scale, speed));
        }

        for (int i = 0; i < moteCount; i++) {
            Vec3d source = getRandomRiftPoint(world, rift);
            float red;
            float green;
            float blue;

            switch (world.rand.nextInt(3)) {
                case 0:
                    red = 0.2F;
                    green = 0.55F;
                    blue = 1.0F;
                    break;
                case 1:
                    red = 0.15F;
                    green = 1.0F;
                    blue = 0.85F;
                    break;
                default:
                    red = 0.25F;
                    green = 0.9F;
                    blue = 0.45F;
                    break;
            }

            float scale = (0.8F + world.rand.nextFloat() * 0.4F) * Math.max(0.65F, visualScale);
            ParticleEngine.addEffect(world, new FXRiftMote(world, player, source.x, source.y, source.z, red, green, blue, scale, progress));
        }
    }

    private static void spawnRiftFlashes(World world, EntityFluxRift rift, float progress) {
        FXDispatcher fx = FXDispatcher.INSTANCE;

        if (rift.points.isEmpty()) {
            return;
        }

        float sizeFactor = getRiftSizeFactor(rift);
        float visualScale = Math.max(0.65F, sizeFactor * 1.5F);
        int count = Math.max(2, (int) ((3.0F + progress * 5.0F) * sizeFactor));

        for (int i = 0; i < count; i++) {
            Vec3d source = getRandomRiftPoint(world, rift);
            double spread = 0.15D * visualScale;
            double x = source.x + (world.rand.nextDouble() - 0.5D) * spread;
            double y = source.y + (world.rand.nextDouble() - 0.5D) * spread;
            double z = source.z + (world.rand.nextDouble() - 0.5D) * spread;
            boolean blue = world.rand.nextBoolean();
            float red = 0.15F;
            float green = blue ? 0.55F : 1.0F;
            float blueColor = blue ? 1.0F : 0.65F;
            float scale = (2.5F + progress * 3.5F + world.rand.nextFloat()) * visualScale;
            fx.drawLightningFlash(x, y, z, red, green, blueColor, 0.9F, scale);
            fx.drawLightningFlash(x, y, z, 0.7F, 1.0F, 0.95F, 1.0F, scale * 0.45F);
        }
    }

    private static void spawnPlatformParticles(EntityPlayer player, float progress) {
        World world = player.world;
        BlockPos center = findPlatformCenter(player);

        if (center == null) {
            return;
        }

        double x = center.getX() + 0.5D;
        double y = center.getY() + 1.05D;
        double z = center.getZ() + 0.5D;

        spawnPlatformStreams(world, player, x, y, z, progress);
        spawnPlatformMotes(world, player, x, y, z, progress);
        spawnPlatformFlashes(world, x, y, z, progress);
    }

    private static void spawnPlatformStreams(World world, EntityPlayer player, double x, double y, double z, float progress) {
        int count = 1 + (int) (progress * 3.0F);
        double tx = player.posX;
        double ty = player.posY + player.height * 0.5D;
        double tz = player.posZ;

        for (int i = 0; i < count; i++) {
            double sx = x + (world.rand.nextDouble() - 0.5D) * 0.8D;
            double sz = z + (world.rand.nextDouble() - 0.5D) * 0.8D;
            float scale = 0.135F + progress * 0.10F;
            double speed = 0.4D + progress * 0.6D;
            ParticleEngine.addEffect(world, new FXFractureStream(world, sx, y, sz, tx, ty, tz, world.rand.nextInt(10000), scale, speed));
        }
    }

    private static void spawnPlatformMotes(World world, EntityPlayer player, double x, double y, double z, float progress) {
        int count = 4 + (int) (progress * 6.0F);

        for (int i = 0; i < count; i++) {
            double sx = x + (world.rand.nextDouble() - 0.5D) * 0.9D;
            double sz = z + (world.rand.nextDouble() - 0.5D) * 0.9D;
            float red;
            float green;
            float blue;

            switch (world.rand.nextInt(3)) {
                case 0:
                    red = 0.6F;
                    green = 0.1F;
                    blue = 0.9F;
                    break;
                case 1:
                    red = 0.45F;
                    green = 0.25F;
                    blue = 1.0F;
                    break;
                default:
                    red = 0.8F;
                    green = 0.55F;
                    blue = 1.0F;
                    break;
            }

            float scale = 0.8F + world.rand.nextFloat() * 0.4F;
            ParticleEngine.addEffect(world, new FXRiftMote(world, player, sx, y, sz, red, green, blue, scale, progress));
        }
    }

    private static void spawnPlatformFlashes(World world, double x, double y, double z, float progress) {
        FXDispatcher fx = FXDispatcher.INSTANCE;
        int count = 2 + (int) (progress * 4.0F);

        for (int i = 0; i < count; i++) {
            double sx = x + (world.rand.nextDouble() - 0.5D) * 0.9D;
            double sy = y + world.rand.nextDouble() * 0.15D;
            double sz = z + (world.rand.nextDouble() - 0.5D) * 0.9D;
            boolean violet = world.rand.nextBoolean();
            float red = violet ? 0.45F : 0.7F;
            float green = violet ? 0.25F : 0.15F;
            float blue = 1.0F;
            float scale = (2.5F + progress * 3.5F + world.rand.nextFloat()) * 0.60F;
            fx.drawLightningFlash(sx, sy, sz, red, green, blue, 0.9F, scale);
            fx.drawLightningFlash(sx, sy, sz, 0.9F, 0.75F, 1.0F, 1.0F, scale * 0.45F);
        }
    }

    public static void spawnPortalParticles(EntityPlayer player, double x, double y, double z) {
        World world = player.world;
        Vec3d origin = new Vec3d(player.posX, player.posY + player.height * 0.5D, player.posZ);
        Vec3d target = new Vec3d(x, y, z);
        Vec3d delta = target.subtract(origin);

        if (delta.length() < 0.1D) {
            return;
        }

        Vec3d direction = delta.normalize();
        double distance = Math.min(64.0D, delta.length());
        spawnPortalStreams(world, origin, direction, distance);
        spawnPortalMotes(world, origin, direction, distance);
    }

    private static void spawnPortalMotes(World world, Vec3d origin, Vec3d direction, double distance) {
        int count = 24;

        for (int i = 0; i < count; i++) {
            double sx = origin.x + (world.rand.nextDouble() - 0.5D) * 0.8D;
            double sy = origin.y + (world.rand.nextDouble() - 0.5D) * 0.8D;
            double sz = origin.z + (world.rand.nextDouble() - 0.5D) * 0.8D;
            float red;
            float green;
            float blue;

            switch (world.rand.nextInt(3)) {
                case 0:
                    red = 0.2F;
                    green = 0.55F;
                    blue = 1.0F;
                    break;
                case 1:
                    red = 0.15F;
                    green = 1.0F;
                    blue = 0.85F;
                    break;
                default:
                    red = 0.25F;
                    green = 0.9F;
                    blue = 0.45F;
                    break;
            }

            double travelDistance = distance * (0.65D + world.rand.nextDouble() * 0.35D);
            Vec3d target = origin.add(direction.scale(travelDistance));
            float scale = 0.8F + world.rand.nextFloat() * 0.4F;
            ParticleEngine.addEffect(world, new FXRiftMote(world, target, sx, sy, sz, red, green, blue, scale, 1.0F));
        }
    }

    private static void spawnPortalStreams(World world, Vec3d origin, Vec3d direction, double distance) {
        for (int i = 0; i < 4; i++) {
            Vec3d source = origin.add((world.rand.nextDouble() - 0.5D) * 0.8D, (world.rand.nextDouble() - 0.5D) * 0.8D, (world.rand.nextDouble() - 0.5D) * 0.8D);
            Vec3d target = origin.add(direction.scale(distance));
            float scale = 0.135F + world.rand.nextFloat() * 0.10F;
            double speed = 0.3D + world.rand.nextDouble() * 0.15D;
            ParticleEngine.addEffect(world, new FXFractureStream(world, source.x, source.y, source.z, target.x, target.y, target.z, world.rand.nextInt(10000), scale, speed));
        }
    }

    private static float getRiftSizeFactor(EntityFluxRift rift) {
        return MathHelper.clamp(rift.getRiftSize() / 100.0F, 0.1F, 2.0F);
    }

    private static Vec3d getRandomRiftPoint(World world, EntityFluxRift rift) {
        if (!rift.points.isEmpty()) {
            Vec3d point = rift.points.get(world.rand.nextInt(rift.points.size()));
            return new Vec3d(rift.posX + point.x, rift.posY + point.y, rift.posZ + point.z);
        }

        return rift.getPositionVector();
    }

    @Nullable
    private static BlockPos findPlatformCenter(EntityPlayer player) {
        World world = player.world;
        BlockPos origin = new BlockPos(player).down();
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (BlockPos pos : BlockPos.getAllInBox(origin.add(-4, -1, -4), origin.add(4, 1, 4))) {
            if (!world.isBlockLoaded(pos)) {
                continue;
            }

            TileEntity tile = world.getTileEntity(pos);
            if (tile instanceof TileEldritchPlatformCenter) {
                double distance = pos.distanceSq(origin);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = pos.toImmutable();
                }
            }
        }

        return nearest;
    }

    // TODO: Spawn particles after teleporting
    /*public static void spawnBurst(double x, double y, double z) {
        FXDispatcher fx = FXDispatcher.INSTANCE;
        fx.drawBamf(x, y + 0.9D, z,RED, GREEN, BLUE, false, true, null);
        fx.drawLightningFlash(x, y + 0.9D, z,RED, GREEN, BLUE,0.8F, 5.0F);
    }*/
}
