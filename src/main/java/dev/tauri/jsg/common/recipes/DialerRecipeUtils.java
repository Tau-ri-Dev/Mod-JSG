package dev.tauri.jsg.common.recipes;

import dev.tauri.jsg.api.registry.JSGUniverseDialerModes;
import dev.tauri.jsg.common.item.linkable.dialer.UniverseDialerItem;
import dev.tauri.jsg.common.item.linkable.dialer.modes.UDMemoryMode;
import dev.tauri.jsg.common.registry.JSGItems;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;

public class DialerRecipeUtils {
    public static final ItemStackTemplate DIALER1 = getDialerWithAddresses(1, "Plains");
    public static final ItemStackTemplate DIALER2 = getDialerWithAddresses(1, "Tundra");
    public static final ItemStackTemplate DIALER_OUT = getDialerWithAddresses(2, "Plains", "Tundra");
    public static final ItemStackTemplate DIALER_OUT_PAGE = getDialerWithAddresses(1, "Plains", "End");

    public static ItemStackTemplate getDialerWithAddresses(int quantity, String... addressNames) {
        var compound = new CompoundTag();
        var list = new ListTag();
        var modeTag = new CompoundTag();

        for (String name : addressNames) {
            var nbt = new CompoundTag();
            nbt.putString("name", name);
            list.add(nbt);
        }

        modeTag.put(UDMemoryMode.C_ENTRIES, list);
        compound.put(JSGUniverseDialerModes.MEMORY.get().id + UniverseDialerItem.C_MODE_TAG, modeTag);
        return new ItemStackTemplate(JSGItems.UNIVERSE_DIALER.get(), quantity,
                DataComponentPatch.builder().set(DataComponents.CUSTOM_DATA, CustomData.of(compound)).set(DataComponents.MAX_STACK_SIZE, quantity).build());
    }
}
