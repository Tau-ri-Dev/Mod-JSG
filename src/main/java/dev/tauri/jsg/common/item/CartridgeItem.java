package dev.tauri.jsg.common.item;

import dev.tauri.jsgcore.common.item.JSGItem;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import dev.tauri.jsgcore.common.util.ItemNBT;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class CartridgeItem extends JSGItem {
    public final Color renderColor;
    public final float inkPerPage;

    public CartridgeItem(Color renderColor, float inkPerPage) {
        super(new Properties(), () -> CoreTabs.TAB_RESOURCES);
        this.renderColor = renderColor;
        this.inkPerPage = inkPerPage;
    }

    @Override
    public @NotNull Component getName(ItemStack stack) {
        if (ItemNBT.hasTag(stack)) {
            var tag = ItemNBT.getOrCreateTag(stack);
            if (tag.contains("inkStatus")) {
                if (tag.getDoubleOr("inkStatus", 0) < inkPerPage) {
                    return Component.translatable(getDescriptionId() + ".empty");
                }
            }
        }
        return super.getName(stack);
    }
}
