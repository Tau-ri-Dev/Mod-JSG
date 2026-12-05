package dev.tauri.jsg.client.renderer.item.dialer.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tauri.jsg.api.stargate.EnumStargateState;
import dev.tauri.jsg.api.stargate.network.address.StargateAddress;
import dev.tauri.jsg.client.renderer.item.dialer.IUniverseDialerScreen;
import dev.tauri.jsg.client.renderer.item.dialer.UDModesRenderUtils;
import dev.tauri.jsg.client.screen.gui.DialerVirtualGui;
import dev.tauri.jsg.common.item.linkable.dialer.modes.UDNearbyMode;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import dev.tauri.jsgcore.common.helper.JSGMinecraftHelper;
import dev.tauri.jsgcore.mapping.client.ClientMapping;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import javax.annotation.ParametersAreNonnullByDefault;

public class UDEntriesScreen implements IUniverseDialerScreen {
    @Override
    @ParametersAreNonnullByDefault
    public void render(ItemStack itemStack, CompoundTag compound, ItemDisplayContext itemDisplayContext, PoseStack stack, IBufferSource bufferSource, int light, int overlay) {
        int selectedEntry = compound.getByteOr(UDNearbyMode.C_SELECTED, (byte) 0);
        var entries = compound.getListOrEmpty(UDNearbyMode.C_ENTRIES);

        for (int offset = -1; offset <= 2; offset++) {
            int index = selectedEntry + offset;
            if (index < 0 || index >= entries.size()) continue;
            boolean active = offset == 0;
            var entryCompound = entries.getCompoundOrEmpty(index);

            IUniverseDialerScreen.drawStringWithShadow(stack, bufferSource, -0.1f, -0.5f - 0.2f * offset, (index + 1) + ".", active, false);

            var address = new StargateAddress(entryCompound);
            var symbolsToDisplay = entryCompound.getIntArray(UDNearbyMode.C_E_SYMBOLS).orElse(new int[0]);
            EnumStargateState gateStatus = EnumStargateState.valueOf(compound.getIntOr(UDNearbyMode.C_STATUS, 0));
            var dialedAddress = IUniverseDialerScreen.addrFromBytes(compound, UDNearbyMode.C_DIALED);
            var toDialAddress = IUniverseDialerScreen.addrFromBytes(compound, UDNearbyMode.C_TO_DIAL);
            var name = (entryCompound.contains(UDNearbyMode.C_E_NAME) && !entryCompound.getStringOr(UDNearbyMode.C_E_NAME, "").isEmpty()) ? entryCompound.getStringOr(UDNearbyMode.C_E_NAME, "") : null;

            if (ClientMapping.getScreen() instanceof DialerVirtualGui && active) {
                if (name == null) name = "";
                if (((int) (JSGMinecraftHelper.getPlayerTickClientSide() / 10)) % 2 == 0) {
                    name += "_";
                }
            }

            UDModesRenderUtils.drawAddress(offset, active, stack, bufferSource, light, name, gateStatus, symbolsToDisplay, address, toDialAddress, dialedAddress);
        }
    }
}
