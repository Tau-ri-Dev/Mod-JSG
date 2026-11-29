package dev.tauri.jsg.common.recipes;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.entity.StargateAddressData;
import dev.tauri.jsg.api.stargate.type.StargateTypes;
import dev.tauri.jsg.common.registry.JSGBlocks;
import dev.tauri.jsgcore.common.definition.material.MaterialItemType;
import dev.tauri.jsgcore.common.definition.material.MaterialType;
import dev.tauri.jsgcore.common.entity.NotebookPageType;
import dev.tauri.jsgcore.common.item.notebook.PageNotebookItemFilled;
import dev.tauri.jsgcore.common.recipe.notebook.NotebookRecipeUtils;
import dev.tauri.jsgcore.common.registry.CoreItems;
import dev.tauri.jsgcore.common.util.ItemNBT;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;
import java.util.stream.Stream;

public class StargateOrlinBaseBlockRecipe extends ShapedRecipe {
    @SuppressWarnings("all")
    public static ItemStack getOrlinGate(ItemStack page) {
        var stack = new ItemStack(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get());
        var tag = ItemNBT.getOrCreateTag(stack);
        var pageTag = ItemNBT.getOrCreateTag(page).copy();
        PageNotebookItemFilled.transferNameToNotebook(pageTag, page);
        tag.put("notebook_page", pageTag);
        ItemNBT.setTag(stack, tag);
        return stack;
    }

    private static ItemStackTemplate getOrlinGateTemplate() {
        var tag = new CompoundTag();
        var pageTag = new CompoundTag();
        PageNotebookItemFilled.setPageInNotebookName(pageTag, NotebookRecipeUtils.PAGE1.components().getPatch(DataComponents.CUSTOM_NAME).orElseThrow());
        tag.put("notebook_page", pageTag);
        return new ItemStackTemplate(JSGBlocks.STARGATE_ORLIN_BASE_BLOCK.get().asItem(),
                DataComponentPatch.builder().set(DataComponents.CUSTOM_DATA, CustomData.of(tag)).build());
    }

    public static final ResourceKey<Recipe<?>> ID = ResourceKey.create(Registries.RECIPE, JSGMapping.rl(JSG.MOD_ID, "orlin_base_block"));

    public StargateOrlinBaseBlockRecipe() {
        super(new CommonInfo(true), new CraftingBookInfo(CraftingBookCategory.BUILDING, "JSG"), new net.minecraft.world.item.crafting.ShapedRecipePattern(3, 3, Stream.of(
                Ingredient.of(Items.COPPER_INGOT), Ingredient.of(NotebookRecipeUtils.PAGE1.item().value()), Ingredient.of(Items.COPPER_INGOT),
                Ingredient.of(Items.COPPER_INGOT), Ingredient.of(JSGBlocks.TOASTER.get()), Ingredient.of(Items.COPPER_INGOT),
                Ingredient.of(Items.REPEATER), Ingredient.of(MaterialType.TITANIUM.getItem(MaterialItemType.DUST).get()), Ingredient.of(Items.REPEATER)
        ).map(Optional::of).toList(), Optional.empty()), getOrlinGateTemplate());
    }

    @Override
    @ParametersAreNonnullByDefault
    public boolean matches(net.minecraft.world.item.crafting.CraftingInput inv, Level world) {
        for (int i = 0; i < inv.size(); i++) {
            var stack = inv.getItem(i);
            if (!getIngredients().get(i).orElseThrow().test(stack)) return false;
            if (i == 1) {
                // slot where notebook page should be at
                if (!ItemNBT.hasTag(stack) || ItemNBT.getTag(stack) == null) return false;
                var dataWrapper = NotebookPageType.pageDataFromCompound(ItemNBT.getOrCreateTag(stack));
                if (dataWrapper == null) return false;
                if (!(dataWrapper.data() instanceof StargateAddressData stargateAddressData) || stargateAddressData.getAddress().getSymbolType() != StargateTypes.ORLIN.get().symbolType.get())
                    return false;
            }
        }
        return true;
    }

    @Override
    @ParametersAreNonnullByDefault
    public @NotNull ItemStack assemble(net.minecraft.world.item.crafting.CraftingInput inv) {
        if (inv.size() < 2) return ItemStack.EMPTY;
        var page = inv.getItem(1);
        if (page.isEmpty()) return ItemStack.EMPTY;
        if (page.getItem() != CoreItems.NOTEBOOK_PAGE_FILLED.get()) return ItemStack.EMPTY;
        var tag = ItemNBT.getTag(page);
        if (tag == null) return ItemStack.EMPTY;
        return getOrlinGate(page);
    }
}
