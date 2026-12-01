package dev.tauri.jsg.common.packet.packets.dialhomedevice;

import dev.tauri.jsg.common.blockentity.dialhomedevice.DHDAbstractBE;
import dev.tauri.jsgcore.common.packet.NetworkDirection;
import dev.tauri.jsgcore.common.packet.PacketContext;
import dev.tauri.jsgcore.common.packet.packets.PositionedPacket;
import dev.tauri.jsgcore.common.symbol.SymbolInterface;
import dev.tauri.jsgcore.common.symbol.SymbolType;
import dev.tauri.jsgcore.mapping.CommonMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

public class DHDButtonClickedToServer extends PositionedPacket {
    public DHDButtonClickedToServer() {
    }

    public SymbolInterface symbol;
    public SymbolType<?> symbolType;
    public boolean force;

    public DHDButtonClickedToServer(BlockPos pos, SymbolInterface symbol) {
        super(pos);
        this.symbol = symbol;
        this.symbolType = symbol.getSymbolType();
    }

    public DHDButtonClickedToServer(BlockPos pos, SymbolInterface symbol, boolean force) {
        this(pos, symbol);
        this.force = force;
    }

    public DHDButtonClickedToServer(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        super.toBytes(buf);

        buf.writeIdentifier(symbolType.getId());
        buf.writeInt(symbol.getId());
        buf.writeBoolean(force);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        super.fromBytes(buf);

        symbolType = SymbolType.byId(buf.readIdentifier());
        symbol = symbolType.valueOf(buf.readInt());
        force = buf.readBoolean();
    }

    @Override
    public void handle(PacketContext ctx) {
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_SERVER) return;
        ctx.setPacketHandled(true);
        ServerPlayer player = ctx.getSender();
        if (player == null) return;
        Level world = player.level();
        ctx.enqueueWork(() -> {
            if (!symbol.canBePressed()) {
                player.sendSystemMessage(Component.translatable("block.jsg.dhd_pegasus.unknown_buttons"), true);
                return;
            }
            DHDAbstractBE dhdTile = (DHDAbstractBE) world.getBlockEntity(pos);
            if (dhdTile == null) return;
            CommonMapping.swing(player, InteractionHand.MAIN_HAND);
            dhdTile.pushSymbolButton(symbol, player, force);
        });
    }
}
