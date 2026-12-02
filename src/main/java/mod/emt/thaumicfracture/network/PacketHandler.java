package mod.emt.thaumicfracture.network;

import mod.emt.thaumicfracture.ThaumicFracture;
import mod.emt.thaumicfracture.network.packets.PacketPlayerSwingArm;
import mod.emt.thaumicfracture.network.packets.PacketPortalFX;
import mod.emt.thaumicfracture.network.packets.PacketTeleportFX;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class PacketHandler {
    public static final SimpleNetworkWrapper INSTANCE = new SimpleNetworkWrapper(ThaumicFracture.MOD_ID);

    public static void init() {
        INSTANCE.registerMessage(PacketTeleportFX.Handler.class, PacketTeleportFX.class, 0, Side.CLIENT);
        INSTANCE.registerMessage(PacketPlayerSwingArm.Handler.class, PacketPlayerSwingArm.class, 1, Side.CLIENT);
        INSTANCE.registerMessage(PacketPortalFX.Handler.class, PacketPortalFX.class, 2, Side.CLIENT);
    }
}