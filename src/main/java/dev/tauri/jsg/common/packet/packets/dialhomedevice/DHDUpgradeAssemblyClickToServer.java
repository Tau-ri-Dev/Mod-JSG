package dev.tauri.jsg.common.packet.packets.dialhomedevice;

import dev.tauri.jsg.common.blockentity.dialhomedevice.DHDAbstractBE;
import dev.tauri.jsgcore.common.packet.NetworkDirection;
import dev.tauri.jsgcore.common.packet.PacketContext;
import dev.tauri.jsgcore.common.packet.packets.PositionedPacket;
import dev.tauri.jsgcore.mapping.CommonMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class DHDUpgradeAssemblyClickToServer extends PositionedPacket {
    int slot;
    InteractionHand hand;
    boolean disassemble;

    public DHDUpgradeAssemblyClickToServer() {
    }

    public DHDUpgradeAssemblyClickToServer(BlockPos pos, int slot, InteractionHand hand, boolean disassemble) {
        super(pos);
        this.slot = slot;
        this.hand = hand;
        this.disassemble = disassemble;
    }

    public DHDUpgradeAssemblyClickToServer(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        super.toBytes(buf);
        buf.writeInt(slot);
        buf.writeInt(hand.ordinal());
        buf.writeBoolean(disassemble);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        super.fromBytes(buf);
        slot = buf.readInt();
        hand = InteractionHand.values()[buf.readInt()];
        disassemble = buf.readBoolean();
    }

    @Override
    public void handle(PacketContext ctx) {
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_SERVER) return;
        ctx.setPacketHandled(true);
        var player = ctx.getSender();
        if (player == null) return;
        var world = player.level();
        ctx.enqueueWork(() -> {
            DHDAbstractBE dhdTile = (DHDAbstractBE) world.getBlockEntity(pos);
            if (dhdTile == null) return;
            var itemStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            var handler = dhdTile.getItemStackHandler();
            if (handler == null) return;
            if (handler.size() <= slot) return;
            var stackIn = handler.getStackInSlot(slot);
            if (stackIn.isEmpty() == disassemble) return;
            if (disassemble) {
                handler.setStackInSlot(slot, ItemStack.EMPTY);
                player.addItem(stackIn);
                CommonMapping.swing(player, InteractionHand.MAIN_HAND);
            } else if (handler.isValid(slot, ItemResource.of(itemStack))) {
                handler.setStackInSlot(slot, itemStack.copyWithCount(1));
                itemStack.shrink(1);
                CommonMapping.swing(player, InteractionHand.MAIN_HAND);
            }
        });
    }
}
