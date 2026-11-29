package dev.tauri.jsg.common.recipes;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.entity.StargateAddressData;
import dev.tauri.jsg.api.registry.JSGNotebookPageTypes;
import dev.tauri.jsg.api.registry.JSGSymbolTypes;
import dev.tauri.jsg.api.registry.JSGUniverseDialerModes;
import dev.tauri.jsg.common.item.linkable.dialer.UniverseDialerItem;
import dev.tauri.jsg.common.item.linkable.dialer.modes.UDMemoryMode;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsgcore.common.entity.NotebookPageType;
import dev.tauri.jsgcore.common.recipe.notebook.NotebookRecipeUtils;
import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.common.util.ItemNBT;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Objects;

public class PageAndUniverseDialerRecipe extends ShapelessRecipe {
    public static final ResourceKey<Recipe<?>> ID = ResourceKey.create(Registries.RECIPE, JSGMapping.rl(JSG.MOD_ID, "dialer_page_combination"));

    public PageAndUniverseDialerRecipe() {
        super(new CommonInfo(true), new CraftingBookInfo(CraftingBookCategory.MISC, "JSG"),
                DialerRecipeUtils.DIALER_OUT_PAGE,
                List.of(
                        Ingredient.of(DialerRecipeUtils.DIALER1.item().value()),
                        Ingredient.of(NotebookRecipeUtils.PAGE5.item().value())
                )
        );
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean matches(net.minecraft.world.item.crafting.CraftingInput inv, Level pLevel) {
        int dialerCount = 0;
        int pagesCount = 0;

        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            var item = stack.getItem();

            if (item == JSGItems.UNIVERSE_DIALER.get())
                dialerCount++;
            else if (item == CoreItems.NOTEBOOK_PAGE_FILLED.get()) {
                var tag = ItemNBT.getOrCreateTag(stack);
                var type = NotebookPageType.pageTypeFromCompound(tag);
                if (type != null && Objects.equals(type, JSGNotebookPageTypes.STARGATE_ADDRESS.get()) && type.deserializeNBT(tag) instanceof StargateAddressData stargateAddressData) {
                    if (stargateAddressData.getAddress().getSymbolType() == JSGSymbolTypes.UNIVERSE.get()) {
                        pagesCount++;
                        continue;
                    }
                }
                return false;
            } else if (!stack.isEmpty())
                return false;
        }

        return dialerCount == 1 && pagesCount >= 1;
    }

    @Override
    @NotNull
    @ParametersAreNonnullByDefault
    public ItemStack assemble(net.minecraft.world.item.crafting.CraftingInput inv) {
        var addressTagList = new ListTag();

        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            var item = stack.getItem();
            var compound = ItemNBT.getTag(stack);

            if (item == JSGItems.UNIVERSE_DIALER.get()) {
                if (compound == null) return ItemStack.EMPTY;
                var modeTag = JSGUniverseDialerModes.MEMORY.get().getTag(compound);
                var addressTags = modeTag.getListOrEmpty(UDMemoryMode.C_ENTRIES);

                for (var tag : addressTags) {
                    if (!NotebookRecipeUtils.tagListContains(addressTagList, (CompoundTag) tag)) {
                        addressTagList.add(tag);
                    }
                }
            }
            if (item == CoreItems.NOTEBOOK_PAGE_FILLED.get()) {
                if (compound == null) return ItemStack.EMPTY;
                var addressData = JSGNotebookPageTypes.STARGATE_ADDRESS.get().deserializeNBT(compound);
                if (addressData == null) return ItemStack.EMPTY;
                var newTag = addressData.address.serializeNBT();
                newTag.putIntArray(UDMemoryMode.C_E_SYMBOLS, addressData.symbolsToDisplay);
                addressTagList.add(newTag);
            }
        }

        var output = new ItemStack(JSGItems.UNIVERSE_DIALER.get(), 1);
        var compound = new CompoundTag();
        var modeTag = JSGUniverseDialerModes.MEMORY.get().getTag(compound);
        modeTag.put(UDMemoryMode.C_ENTRIES, addressTagList);
        compound.put(JSGUniverseDialerModes.MEMORY.get().id + UniverseDialerItem.C_MODE_TAG, modeTag);
        ItemNBT.setTag(output, compound);

        return output;
    }
}
