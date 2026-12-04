package mod.emt.thaumicfracture.proxy;

import mod.emt.thaumicfracture.client.fx.FXFractureTeleport;
import mod.emt.thaumicfracture.client.sound.SoundEldritchPlatformKeystone;
import mod.emt.thaumicfracture.dimension.ambience.WaysBetweenSoundEventHandler;
import mod.emt.thaumicfracture.network.packets.PacketPortalFX;
import mod.emt.thaumicfracture.network.packets.PacketTeleportFX;
import mod.emt.thaumicfracture.tiles.TileEldritchPlatformCenter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import thaumcraft.common.entities.EntityFluxRift;
import thecodex6824.thaumicaugmentation.api.TASounds;

import java.util.Map;
import java.util.WeakHashMap;

public class ClientProxy extends CommonProxy {
    private final Map<TileEldritchPlatformCenter, SoundEldritchPlatformKeystone> keystoneSound = new WeakHashMap<>();

    // Prevents the loop sound from getting spammed when multiple platforms are placed at the same area
    private static final double PLATFORM_SOUND_DISTANCE = 16.0D * 16.0D;
    private static final double PLATFORM_SOUND_RANGE = 32.0D * 32.0D;

    @Override
    public void preInit() {
        super.preInit();
    }

    @Override
    public void init() {
        super.init();
        MinecraftForge.EVENT_BUS.register(new WaysBetweenSoundEventHandler());
        WaysBetweenSoundEventHandler.init();
    }

    @Override
    public void postInit() {
        super.postInit();
    }

    @Override
    public void handlePortalFX(PacketPortalFX message) {
        Minecraft mc = Minecraft.getMinecraft();

        mc.addScheduledTask(() -> {
            if (mc.world != null && mc.player != null) {
                FXFractureTeleport.spawnPortalParticles(mc.player, message.x, message.y, message.z);
            }
        });
    }

    @Override
    public void handleTeleportFX(PacketTeleportFX message) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            if (mc.world == null || mc.world.provider.getDimension() != message.dimension) {
                return;
            }

            // TODO: Spawn particles after teleporting
            /*if (message.finished) {
                FXFractureTeleport.spawnBurst(message.x, message.y, message.z);
                return;
            }*/

            Entity entity = mc.world.getEntityByID(message.playerId);
            if (!(entity instanceof EntityPlayer)) {
                return;
            }

            EntityPlayer player = (EntityPlayer) entity;
            EntityFluxRift rift = null;

            if (message.riftId != -1) {
                Entity source = mc.world.getEntityByID(message.riftId);

                if (source instanceof EntityFluxRift) {
                    rift = (EntityFluxRift) source;
                }
            }

            FXFractureTeleport.spawnParticles(player, rift, message.platform, message.progress);
        });
    }

    @Override
    public void playKeystoneSound(TileEldritchPlatformCenter tile) {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.player == null || mc.world != tile.getWorld()) {
            return;
        }

        SoundHandler handler = mc.getSoundHandler();
        this.keystoneSound.entrySet().removeIf(entry -> {
            TileEldritchPlatformCenter source = entry.getKey();
            SoundEldritchPlatformKeystone sound = entry.getValue();

            if (source.isInvalid() || source.getWorld() != mc.world || sound.isDonePlaying() || source.getDistanceSq(mc.player.posX, mc.player.posY, mc.player.posZ) > PLATFORM_SOUND_RANGE) {
                handler.stopSound(sound);
                return true;
            }

            return false;
        });

        if (tile.getDistanceSq(mc.player.posX, mc.player.posY, mc.player.posZ) > PLATFORM_SOUND_RANGE) {
            return;
        }

        if (this.keystoneSound.containsKey(tile)) {
            return;
        }

        for (TileEldritchPlatformCenter source : this.keystoneSound.keySet()) {
            if (source.getPos().distanceSq(tile.getPos()) < PLATFORM_SOUND_DISTANCE) {
                return;
            }
        }

        SoundEldritchPlatformKeystone sound = new SoundEldritchPlatformKeystone(tile, TASounds.RIFT_MOVER_INPUT_LOOP);
        this.keystoneSound.put(tile, sound);
        handler.playSound(sound);
    }
}
