package dev.tauri.jsg.common.item.linkable.gdo;

import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.api.stargate.Stargate;
import dev.tauri.jsg.api.stargate.iris.codesender.CodeSender;
import dev.tauri.jsg.client.screen.provider.GDOVirtualGuiProvider;
import dev.tauri.jsg.common.registry.tags.JSGBlockTags;
import dev.tauri.jsgcore.common.helper.ItemHelper;
import dev.tauri.jsgcore.common.helper.LinkingHelper;
import dev.tauri.jsgcore.common.item.JSGItem;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import dev.tauri.jsgcore.common.util.ItemNBT;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;

public class GDOItem extends JSGItem {

    public GDOItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.COMMON), () -> CoreTabs.TAB_TOOLS);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    public boolean sendCode(ItemStack stack, CodeSender sender) {
        var compound = ItemNBT.getOrCreateTag(stack);
        if (!compound.contains("linked_gate_pos")) return false;
        var signal = compound.getDoubleOr("signal_strength", 0);
        if (signal <= 0) return false;
        if (compound.getDoubleOr("battery_percentage", 0) <= 0) return false;
        BlockPos tilePos = BlockPos.of(compound.getLongOr("linked_gate_pos", 0));
        if (sender.getWorld() == null || !(sender.getWorld().getBlockEntity(tilePos) instanceof Stargate<?> gateTile))
            return false;
        return gateTile.sendIrisCode(sender, ItemNBT.getOrCreateTag(stack).getStringOr("entered_code", ""));
    }

    @Override
    @ParametersAreNonnullByDefault
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
        if (world.getGameTime() % 20 == 0) {
            BlockPos pos = entity.blockPosition();
            int reachSquared = JSGConfig.DialHomeDevice.universeDialerReach.get() * JSGConfig.DialHomeDevice.universeDialerReach.get() * 2;
            var compound = ItemNBT.getOrCreateTag(stack);
            if (compound.contains("linked_gate_pos")) {
                BlockPos tilePos = BlockPos.of(compound.getLongOr("linked_gate_pos", 0));

                double signal = Math.max(0, (1 - (tilePos.distSqr(pos) / reachSquared)));
                compound.putDouble("signal_strength", signal);
                if (!world.getBlockState(tilePos).is(JSGBlockTags.ALL_STARGATE_BASES) || signal <= 0) {
                    compound.remove("linked_gate_pos");
                }
            }

            if (!compound.contains("battery_percentage"))
                compound.putDouble("battery_percentage", 1);

            boolean found = false;
            BlockPos targetPos;
            ArrayList<BlockPos> blacklist = new ArrayList<>();
            int loop = 0;
            do {
                loop++;
                targetPos = getNearest(world, pos, blacklist);
                if (targetPos == null)
                    break;

                var gateTile = (Stargate<?>) world.getBlockEntity(targetPos);
                if (gateTile == null || !gateTile.isMerged()) {
                    blacklist.add(targetPos);
                    continue;
                }

                compound.putLong("linked_gate_pos", targetPos.asLong());
                break;
            }
            while (!found && loop < 100);

            ItemNBT.setTag(stack, compound);
        }
    }

    public BlockPos getNearest(Level world, BlockPos pos, ArrayList<BlockPos> blacklist) {
        return LinkingHelper.findClosestPos(world, pos, new BlockPos(JSGConfig.DialHomeDevice.universeDialerReach.get(), 40, JSGConfig.DialHomeDevice.universeDialerReach.get()), JSGBlockTags.ALL_STARGATE_BASES, blacklist);
    }


    @Override
    @ParametersAreNonnullByDefault
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> components, TooltipFlag tooltipFlag) {
        ItemHelper.applyGenericToolTip(this.getDescriptionId(), components, tooltipFlag);
    }

    @Override
    public @NotNull InteractionResult use(Level world, @Nonnull Player player, @Nonnull InteractionHand hand) {
        if (world.isClientSide()) {
            //JSGPacketHandler.sendToServer(new GDOCodeKeyPressedToServer(hand, -1));
            GDOVirtualGuiProvider.open();
        }

        return super.use(world, player, hand);
    }
}
