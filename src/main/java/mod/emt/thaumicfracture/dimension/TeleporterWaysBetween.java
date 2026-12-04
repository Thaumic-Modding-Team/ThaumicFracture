package mod.emt.thaumicfracture.dimension;

import mod.emt.thaumicfracture.utils.helpers.PlayerHelper;
import mod.emt.thaumicfracture.utils.libs.LibNames;
import mod.emt.thaumicfracture.utils.misc.SerializablePosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ITeleporter;
import thaumcraft.api.capabilities.ThaumcraftCapabilities;

public class TeleporterWaysBetween implements ITeleporter {
    private final SerializablePosition previousPosition;

    public TeleporterWaysBetween(SerializablePosition previousPosition) {
        this.previousPosition = previousPosition;
    }

    @Override
    public void placeEntity(World world, Entity entity, float yaw) {
        BlockPos portalPos = null;
        double x;
        double y;
        double z;

        if(entity instanceof EntityPlayer && ThaumcraftCapabilities.knowsResearchStrict((EntityPlayer) entity, "m_ENTER_THE_WAYS_BETWEEN")) {
            portalPos = this.findNearestPortal(world, entity.getPosition(), 256);
        }

        if(portalPos != null) {
            x = portalPos.getX() + 0.5;
            y = portalPos.getY() + 1.0;
            z = portalPos.getZ() + 0.5;
        } else {
            BlockPos spawnPos = this.findEmptySpace(world, entity);
            x = spawnPos.getX() + 0.5D;
            y = spawnPos.getY();
            z = spawnPos.getZ() + 0.5D;
            entity.sendMessage(new TextComponentTranslation("chat.thaumicfracture:teleport.lost").setStyle(new Style().setColor(TextFormatting.DARK_PURPLE)));
        }

        entity.setLocationAndAngles(x, y, z, yaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;

        if(entity instanceof EntityPlayer) {
            PlayerHelper.savePlayerPosition(world.provider.getDimension(), (EntityPlayer) entity, this.previousPosition);
        }
    }

    public BlockPos findNearestPortal(World world, BlockPos pos, double maxDistance) {
        BlockPos structurePos = world.findNearestStructure(LibNames.STRUCTURE_PORTAL, pos, false);
        if (structurePos != null) {
            double distX = structurePos.getX() - pos.getX();
            double distZ = structurePos.getZ() - pos.getZ();
            if (Math.sqrt(distX * distX + distZ * distZ) <= maxDistance) {
                return structurePos;
            }
        }
        return null;
    }

    public BlockPos findEmptySpace(World world, Entity entity) {
        int searchArea = 48;
        int posX = MathHelper.floor(entity.posX);
        int posY = 246;
        int posZ = MathHelper.floor(entity.posZ);

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for(int x = posX - searchArea; x <= posX + searchArea; x++) {
            for(int z = posZ - searchArea; z <= posZ + searchArea; z++) {
                if(world.isAirBlock(mutablePos.setPos(x, posY, z))) {
                    BlockPos solid = this.findFirstSolidBlock(world, mutablePos);
                    if(this.canEntityFit(world, solid, entity)) {
                        return solid.up();
                    }
                }
            }
        }

        BlockPos fallback = new BlockPos(posX, posY + 1.0, posZ);
        this.createVoid(world, fallback);
        return fallback;
    }

    public BlockPos findFirstSolidBlock(World world, BlockPos pos) {
        while(world.isAirBlock(pos)) {
            pos = pos.down();
        }
        return pos;
    }

    public boolean canEntityFit(World world, BlockPos pos, Entity entity) {
        double height = entity.height;
        for(int i = 0; i < height; i++) {
            if(!world.isAirBlock(pos.up(i + 1))) {
                return false;
            }
        }
        return true;
    }

    public void createVoid(World world, BlockPos pos) {
        for(int x = -1; x <= 1; x++) {
            for(int z = -1; z <= 1; z++) {
                for(int y = 0; y < 3; y++) {
                    world.setBlockToAir(pos.add(x, y, z));
                }
            }
        }
    }
}
