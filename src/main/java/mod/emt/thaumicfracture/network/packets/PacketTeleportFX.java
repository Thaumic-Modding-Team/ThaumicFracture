package mod.emt.thaumicfracture.network.packets;

import io.netty.buffer.ByteBuf;
import mod.emt.thaumicfracture.ThaumicFracture;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketTeleportFX implements IMessage {
    public int dimension;
    public int playerId;
    public int riftId;
    public boolean platform;
    public boolean finished;
    public float progress;
    public double x;
    public double y;
    public double z;

    public PacketTeleportFX() {}

    public PacketTeleportFX(int dimension, int playerId, int riftId, boolean platform, float progress, boolean finished, double x, double y, double z) {
        this.dimension = dimension;
        this.playerId = playerId;
        this.riftId = riftId;
        this.platform = platform;
        this.progress = progress;
        this.finished = finished;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.dimension = buf.readInt();
        this.playerId = buf.readInt();
        this.riftId = buf.readInt();
        this.platform = buf.readBoolean();
        this.finished = buf.readBoolean();
        this.progress = buf.readFloat();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.dimension);
        buf.writeInt(this.playerId);
        buf.writeInt(this.riftId);
        buf.writeBoolean(this.platform);
        buf.writeBoolean(this.finished);
        buf.writeFloat(this.progress);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
    }

    public static class Handler implements IMessageHandler<PacketTeleportFX, IMessage> {
        @Override
        public IMessage onMessage(PacketTeleportFX message, MessageContext ctx) {
            ThaumicFracture.proxy.handleTeleportFX(message);
            return null;
        }
    }
}