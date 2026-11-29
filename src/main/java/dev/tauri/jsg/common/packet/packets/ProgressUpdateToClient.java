package dev.tauri.jsg.common.packet.packets;

import dev.tauri.jsg.common.config.data.ProgressJSON;
import dev.tauri.jsgcore.common.packet.PacketContext;
import dev.tauri.jsgcore.common.packet.packets.JSGPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public class ProgressUpdateToClient extends JSGPacket {
    public Identifier act;

    public ProgressUpdateToClient(Identifier act) {
        this.act = act;
    }

    public ProgressUpdateToClient(FriendlyByteBuf buf) {
        fromBytes(buf);
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeIdentifier(act);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        act = buf.readIdentifier();
    }

    @Override
    public void handle(PacketContext ctx) {
        ctx.enqueueWork(() -> {
            ProgressJSON.get().currentActId = act.toString();
            ProgressJSON.update();
        });
    }
}
