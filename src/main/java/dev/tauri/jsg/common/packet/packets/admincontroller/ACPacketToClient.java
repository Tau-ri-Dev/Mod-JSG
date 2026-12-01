package dev.tauri.jsg.common.packet.packets.admincontroller;

import dev.tauri.jsg.client.screen.gui.admincontroller.AdminControllerGUI;
import dev.tauri.jsg.mapping.JSGClientMapping;
import dev.tauri.jsgcore.common.packet.packets.JSGPacket;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Optional;

public abstract class ACPacketToClient extends JSGPacket {
    public ACPacketToClient() {
    }

    public ACPacketToClient(FriendlyByteBuf buf) {
        fromBytes(buf);
    }

    public Optional<AdminControllerGUI> getGUI() {
        if (!(JSGClientMapping.getScreen() instanceof AdminControllerGUI acGui)) return Optional.empty();
        return Optional.of(acGui);
    }
}
