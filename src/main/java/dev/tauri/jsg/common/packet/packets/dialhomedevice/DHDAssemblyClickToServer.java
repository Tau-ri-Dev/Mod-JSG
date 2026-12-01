package dev.tauri.jsg.common.packet.packets.dialhomedevice;

import dev.tauri.jsg.api.item.IDHDPartItem;
import dev.tauri.jsg.common.blockentity.dialhomedevice.DHDAbstractBE;
import dev.tauri.jsgcore.common.packet.NetworkDirection;
import dev.tauri.jsgcore.common.packet.PacketContext;
import dev.tauri.jsgcore.common.packet.packets.PositionedPacket;
import dev.tauri.jsgcore.mapping.CommonMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

public class DHDAssemblyClickToServer extends PositionedPacket {
    IDHDPartItem part;
    boolean disassemble;

    public DHDAssemblyClickToServer() {
    }

    @ParametersAreNonnullByDefault
    public DHDAssemblyClickToServer(BlockPos pos, IDHDPartItem part, boolean disassemble) {
        super(pos);
        this.part = part;
        this.disassemble = disassemble;
    }

    public DHDAssemblyClickToServer(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        super.toBytes(buf);
        buf.writeIdentifier(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(part.self())));
        buf.writeBoolean(disassemble);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        super.fromBytes(buf);
        part = (IDHDPartItem) BuiltInRegistries.ITEM.getValue(buf.readIdentifier());
        disassemble = buf.readBoolean();
    }

    @Override
    public void handle(PacketContext ctx) {
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_SERVER) return;
        ctx.setPacketHandled(true);
        ServerPlayer player = ctx.getSender();
        if (player == null) return;
        Level world = player.level();
        ctx.enqueueWork(() -> {
            DHDAbstractBE dhdTile = (DHDAbstractBE) world.getBlockEntity(pos);
            if (dhdTile == null) return;
            var itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            CommonMapping.swing(player, InteractionHand.MAIN_HAND);
            dhdTile.handleAssembleRequestFromClient(part, disassemble, player, itemStack);
        });
    }
}
