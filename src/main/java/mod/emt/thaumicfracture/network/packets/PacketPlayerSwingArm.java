package mod.emt.thaumicfracture.network.packets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketPlayerSwingArm implements IMessage {
    private EnumHand hand;

    public PacketPlayerSwingArm(EnumHand hand) {
        this.hand = hand;
    }

    public PacketPlayerSwingArm() {
        this(EnumHand.MAIN_HAND);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.hand = EnumHand.values()[buf.readInt()];
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.hand.ordinal());
    }

    public static class Handler implements IMessageHandler<PacketPlayerSwingArm, IMessage> {
        @Override
        public IMessage onMessage(PacketPlayerSwingArm message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> Minecraft.getMinecraft().player.swingArm(message.hand));
            return null;
        }
    }
}
