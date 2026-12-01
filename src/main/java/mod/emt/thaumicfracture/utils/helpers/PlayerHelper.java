package mod.emt.thaumicfracture.utils.helpers;

import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import mod.emt.thaumicfracture.utils.world.WorldSavedDataTF;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PlayerHelper {
    public static RayTraceResult rayTraceBlocks(EntityPlayer player, float partialTicks) {
        return rayTraceBlocks(player, player.getAttributeMap().getAttributeInstance(EntityPlayer.REACH_DISTANCE).getAttributeValue(), partialTicks);
    }

    public static RayTraceResult rayTraceBlocks(EntityLivingBase entityLiving, double blockReachDistance, float partialTicks) {
        Vec3d height = entityLiving.getPositionEyes(partialTicks);
        Vec3d look = entityLiving.getLook(partialTicks);
        Vec3d reach = height.add(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance);
        return entityLiving.world.rayTraceBlocks(height, reach, false, false, true);
    }

    @Nullable
    public static RayTraceResult rayTraceEntities(EntityPlayer player, float partialTicks) {
        return rayTraceEntities(player, player.getEntityAttribute(EntityPlayer.REACH_DISTANCE).getAttributeValue(), partialTicks);
    }

    @Nullable
    public static RayTraceResult rayTraceEntities(EntityLivingBase entityLiving, double reachDistance, float partialTicks) {
        RayTraceResult trace = rayTraceBlocks(entityLiving, reachDistance, partialTicks);

        if(trace == null)
            return null;

        Vec3d origin = entityLiving.getPositionEyes(partialTicks);
        Vec3d endpoint = trace.hitVec;
        AxisAlignedBB searchVolume = new AxisAlignedBB(origin.x, origin.y, origin.z, endpoint.x, endpoint.y, endpoint.z);
        List<Entity> entities = entityLiving.world.getEntitiesWithinAABB(Entity.class, searchVolume);

        Entity closestEntity = null;
        Vec3d closestHitPos = endpoint;
        AxisAlignedBB entityAABB;
        Vec3d intercept = null;

        for(Entity entity : entities) {
            if(entity == entityLiving)
                continue;

            entityAABB = entity.getEntityBoundingBox();
            if(entityAABB != null) {
                float borderSize = entity.getCollisionBorderSize();
                if(borderSize != 0) {
                    entityAABB = entityAABB.grow(borderSize);
                }

                RayTraceResult hit = entityAABB.calculateIntercept(origin, endpoint);
                if(hit != null) {
                    intercept = hit.hitVec;
                }
            }

            if(intercept != null) {
                float currentHitDist = (float) intercept.distanceTo(origin);
                float closestHitDist = (float) closestHitPos.distanceTo(origin);
                if(currentHitDist < closestHitDist) {
                    closestEntity = entity;
                    closestHitPos = intercept;
                }
            }
        }

        if(closestEntity != null) {
            trace = new RayTraceResult(closestEntity, closestHitPos);
        }
        return trace;
    }

    public static boolean teleportPlayer(EntityPlayer player, SerializablePosition targetPos, boolean playSound) {
        World targetWorld = targetPos.getWorld(true);
        if(targetWorld != null && player instanceof EntityPlayerMP) {
            EntityPlayerMP playerMP = (EntityPlayerMP) player;
            if (player.world.provider.getDimension() != targetWorld.provider.getDimension()) {
                player.changeDimension(targetWorld.provider.getDimension(), (world1, entity, yaw) -> {});
            }
            playerMP.connection.setPlayerLocation(targetPos.getPosX(), targetPos.getPosY(), targetPos.getPosZ(), targetPos.getYaw(), targetPos.getPitch());
            if(playSound) {
                targetWorld.playSound(null, targetPos.getPosition(), SoundEvents.BLOCK_PORTAL_TRAVEL, SoundCategory.PLAYERS, 0.6f, 1.0f);
            }
            return true;
        }
        return false;
    }

    public static void savePlayerPosition(int destinationDimension, EntityPlayer player, SerializablePosition originalPos) {
        WorldSavedDataTF data = WorldHelper.getWorldSaveDataTF(destinationDimension);
        if(data != null) {
            data.setSavedPlayerPosition(player, originalPos);
        }
    }

    public static SerializablePosition getSavedPlayerPosition(int currDimension, EntityPlayer player) {
        WorldSavedDataTF data = WorldHelper.getWorldSaveDataTF(currDimension);
        return data != null ? data.getSavedPlayerPosition(player) : SerializablePosition.EMPTY;
    }
}
