package dev.tauri.jsg.common.recipes;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.registry.JSGUniverseDialerModes;
import dev.tauri.jsg.common.item.linkable.dialer.UniverseDialerItem;
import dev.tauri.jsg.common.item.linkable.dialer.modes.UDMemoryMode;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsgcore.common.recipe.notebook.NotebookRecipeUtils;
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

public class UniverseDialerCloneRecipe extends ShapelessRecipe {
    public static final ResourceKey<Recipe<?>> ID = ResourceKey.create(Registries.RECIPE, JSGMapping.rl(JSG.MOD_ID, "universe_dialer_clone"));

    public UniverseDialerCloneRecipe() {
        super(new CommonInfo(true), new CraftingBookInfo(CraftingBookCategory.MISC, "JSG"),
                DialerRecipeUtils.DIALER_OUT,
                List.of(
                        Ingredient.of(DialerRecipeUtils.DIALER1.item().value()),
                        Ingredient.of(DialerRecipeUtils.DIALER2.item().value())
                )
        );
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean matches(net.minecraft.world.item.crafting.CraftingInput inv, Level pLevel) {
        int matchCount = 0;

        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            var item = stack.getItem();

            if (item == JSGItems.UNIVERSE_DIALER.get())
                matchCount++;
            else if (!stack.isEmpty())
                return false;
        }

        return matchCount >= 2;
    }

    @Override
    @NotNull
    @ParametersAreNonnullByDefault
    public ItemStack assemble(net.minecraft.world.item.crafting.CraftingInput inv) {
        int outputCount = 0;
        var addressTagList = new ListTag();

        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            var item = stack.getItem();

            if (item == JSGItems.UNIVERSE_DIALER.get()) {
                var modeTag = JSGUniverseDialerModes.MEMORY.get().getTag(ItemNBT.getOrCreateTag(stack));
                var addressTags = modeTag.getListOrEmpty(UDMemoryMode.C_ENTRIES);

                for (var tag : addressTags) {
                    if (!NotebookRecipeUtils.tagListContains(addressTagList, (CompoundTag) tag)) {
                        addressTagList.add(tag);
                    }
                }

                outputCount++;
            }
        }

        var output = new ItemStack(JSGItems.UNIVERSE_DIALER.get(), outputCount);
        var compound = new CompoundTag();
        var modeTag = JSGUniverseDialerModes.MEMORY.get().getTag(compound);
        modeTag.put(UDMemoryMode.C_ENTRIES, addressTagList);
        compound.put(JSGUniverseDialerModes.MEMORY.get().id + UniverseDialerItem.C_MODE_TAG, modeTag);
        ItemNBT.setTag(output, compound);

        return output;
    }
}
