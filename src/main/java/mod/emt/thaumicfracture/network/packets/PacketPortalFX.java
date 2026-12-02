package mod.emt.thaumicfracture.network.packets;

import io.netty.buffer.ByteBuf;
import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketPortalFX implements IMessage {
    public double x;
    public double y;
    public double z;

    public PacketPortalFX() {
    }

    public PacketPortalFX(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
    }

    public static class Handler implements IMessageHandler<PacketPortalFX, IMessage> {
        @Override
        public IMessage onMessage(PacketPortalFX message, MessageContext ctx) {
            ThaumicFracture.proxy.handlePortalFX(message);
            return null;
        }
    }
}