package dev.tauri.jsg.common.registry;

import dev.tauri.jsg.Constants;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsg.api.stargate.StargateUpgrade;
import dev.tauri.jsg.api.stargate.iris.EnumIrisType;
import dev.tauri.jsg.api.stargate.network.address.symbol.types.SymbolMilkyWayEnum;
import dev.tauri.jsg.api.stargate.network.address.symbol.types.SymbolPegasusEnum;
import dev.tauri.jsg.common.item.CartridgeItem;
import dev.tauri.jsg.common.item.admincontroller.AdminControllerItem;
import dev.tauri.jsg.common.item.linkable.dialer.UniverseDialerItem;
import dev.tauri.jsg.common.item.linkable.gdo.GDOItem;
import dev.tauri.jsg.common.item.stargate.DialingGlovesItem;
import dev.tauri.jsg.common.item.stargate.IrisItem;
import dev.tauri.jsg.common.item.stargate.dialhomedevice.part.*;
import dev.tauri.jsg.common.item.stargate.dialhomedevice.upgrade.ExtendedAddressDialingCrystal;
import dev.tauri.jsgcore.common.definition.material.MaterialItemType;
import dev.tauri.jsgcore.common.definition.material.MaterialType;
import dev.tauri.jsgcore.common.integration.Integrations;
import dev.tauri.jsgcore.common.item.JSGItem;
import dev.tauri.jsgcore.common.item.JSGMusicDiscItem;
import dev.tauri.jsgcore.common.item.JSGSpawnEggItem;
import dev.tauri.jsgcore.common.registry.CoreTabs;
import dev.tauri.jsgcore.common.registry.helper.DeferredRegisterWrapper;
import dev.tauri.jsgcore.common.registry.helper.RegistryObjectWrapper;
import dev.tauri.jsgcore.common.sound.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("unused")
public class JSGItems {
    private static final DeferredRegisterWrapper<Item> REGISTER = JSGApi.REGISTRY_HELPER.item();

    /**
     * Icons used in advancements
     */

    public static final RegistryObjectWrapper<JSGItem> ICON_KAWOOSH_DEATH = Constants.JSG_ITEM_HELPER.builder("icon_kawoosh_death").clearTooltip().buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> ICON_WORMHOLE = Constants.JSG_ITEM_HELPER.builder("icon_wormhole").clearTooltip().buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> ICON_RA_REALM = Constants.JSG_ITEM_HELPER.builder("icon_ra_realm").clearTooltip().buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> ICON_PRIEST_TRADE = Constants.JSG_ITEM_HELPER.builder("icon_trade_with_priest").clearTooltip().buildGeneric();

    /**
     * DHD Parts
     */
    public static RegistryObjectWrapper<DHDAbstractPartItem> MILKYWAY_DHD_CONTROL_CRYSTALS;
    public static RegistryObjectWrapper<DHDAbstractPartItem> MILKYWAY_DHD_BUTTONS_CONSOLE = null;
    public static RegistryObjectWrapper<DHDAbstractPartItem> MILKYWAY_DHD_MAIN_CRYSTAL;
    public static RegistryObjectWrapper<DHDAbstractPartItem> MILKYWAY_DHD_ACTIVATION_BUTTON = null;
    public static RegistryObjectWrapper<DHDAbstractPartItem> MILKYWAY_DHD_UPGRADES_COVER;

    public static RegistryObjectWrapper<DHDAbstractPartItem> PEGASUS_DHD_CONTROL_CRYSTALS;
    public static RegistryObjectWrapper<DHDAbstractPartItem> PEGASUS_DHD_BUTTONS_CONSOLE = null;
    public static RegistryObjectWrapper<DHDAbstractPartItem> PEGASUS_DHD_MAIN_CRYSTAL;
    public static RegistryObjectWrapper<DHDAbstractPartItem> PEGASUS_DHD_ACTIVATION_BUTTON = null;
    public static RegistryObjectWrapper<DHDAbstractPartItem> PEGASUS_DHD_UPGRADES_COVER;

    public static RegistryObjectWrapper<DHDFluidTankItem> DHD_NAQUADAH_TANK;

    static {
        MILKYWAY_DHD_CONTROL_CRYSTALS = REGISTER.register("milkyway_dhd_control_crystals", () -> new DHDAbstractPartItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), true, 100).withPartsNeededBeforeRemoval(List.of(MILKYWAY_DHD_BUTTONS_CONSOLE)).withPartsNeededRemovedBeforeAssembly(List.of(MILKYWAY_DHD_BUTTONS_CONSOLE)));
        MILKYWAY_DHD_BUTTONS_CONSOLE = REGISTER.register("milkyway_dhd_buttons_console", () -> new DHDMilkyWayButtonsConsoleItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), true, 100).withPartsNeededBeforeRemoval(List.of(MILKYWAY_DHD_ACTIVATION_BUTTON)));
        MILKYWAY_DHD_MAIN_CRYSTAL = REGISTER.register("milkyway_dhd_main_control_crystal", () -> new DHDAbstractPartItem(new Item.Properties().rarity(Rarity.UNCOMMON), List.of(() -> CoreTabs.TAB_RESOURCES, CoreTabs.TAB_UPGRADES, CoreTabs.TAB_TRANSPORTATION), true, 101).withPartsNeededBeforeRemoval(List.of(MILKYWAY_DHD_ACTIVATION_BUTTON)).withPartsNeededRemovedBeforeAssembly(List.of(MILKYWAY_DHD_ACTIVATION_BUTTON)));
        MILKYWAY_DHD_ACTIVATION_BUTTON = REGISTER.register("milkyway_dhd_activation_button", () -> new DHDAbstractPartItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), true, SymbolMilkyWayEnum.BRB.id).withPartsNeededBeforeAssembly(List.of(MILKYWAY_DHD_BUTTONS_CONSOLE)));
        MILKYWAY_DHD_UPGRADES_COVER = REGISTER.register("milkyway_dhd_upgrades_cover", () -> new DHDMilkyWayUpgradesCoverItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), false, 108));

        PEGASUS_DHD_CONTROL_CRYSTALS = REGISTER.register("pegasus_dhd_control_crystals", () -> new DHDAbstractPartItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), true, 100).withPartsNeededBeforeRemoval(List.of(PEGASUS_DHD_BUTTONS_CONSOLE)).withPartsNeededRemovedBeforeAssembly(List.of(PEGASUS_DHD_BUTTONS_CONSOLE)));
        PEGASUS_DHD_BUTTONS_CONSOLE = REGISTER.register("pegasus_dhd_buttons_console", () -> new DHDPegasusButtonsConsoleItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), true, 100).withPartsNeededBeforeRemoval(List.of(PEGASUS_DHD_ACTIVATION_BUTTON)));
        PEGASUS_DHD_MAIN_CRYSTAL = REGISTER.register("pegasus_dhd_main_control_crystal", () -> new DHDAbstractPartItem(new Item.Properties().rarity(Rarity.UNCOMMON), List.of(() -> CoreTabs.TAB_RESOURCES, CoreTabs.TAB_UPGRADES, CoreTabs.TAB_TRANSPORTATION), true, 101).withPartsNeededBeforeRemoval(List.of(PEGASUS_DHD_ACTIVATION_BUTTON)).withPartsNeededRemovedBeforeAssembly(List.of(PEGASUS_DHD_ACTIVATION_BUTTON)));
        PEGASUS_DHD_ACTIVATION_BUTTON = REGISTER.register("pegasus_dhd_activation_button", () -> new DHDAbstractPartItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), true, SymbolPegasusEnum.BBB.id).withPartsNeededBeforeAssembly(List.of(PEGASUS_DHD_BUTTONS_CONSOLE)));
        PEGASUS_DHD_UPGRADES_COVER = REGISTER.register("pegasus_dhd_upgrades_cover", () -> new DHDPegasusUpgradesCoverItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), false, 108));


        DHD_NAQUADAH_TANK = REGISTER.register("dhd_naquadah_tank", () -> (DHDFluidTankItem) (new DHDFluidTankItem(new Item.Properties().rarity(Rarity.COMMON), List.of(() -> CoreTabs.TAB_RESOURCES), false, 107).withPartsNeededBeforeRemoval(List.of(MILKYWAY_DHD_UPGRADES_COVER, PEGASUS_DHD_UPGRADES_COVER))));
    }

    /**
     * Upgrade crystals
     */
    public static final RegistryObjectWrapper<JSGItem> CRYSTAL_ADDRESS_DIALING_EXTENDED = REGISTER.register("extended_address_dialing_crystal", ExtendedAddressDialingCrystal::new);

    public static final RegistryObjectWrapper<JSGItem> CRYSTAL_ADDRESS_STATIC = Constants.JSG_ITEM_HELPER.builder("static_address_crystal").setInTabs(List.of(CoreTabs.TAB_UPGRADES)).buildUpgrade(() -> StargateUpgrade.STATIC_ADDRESS_UPGRADE);
    public static final RegistryObjectWrapper<JSGItem> CRYSTAL_ADDRESS_EXTENDED = Constants.JSG_ITEM_HELPER.builder("extended_address_crystal").setInTabs(List.of(CoreTabs.TAB_UPGRADES)).buildUpgrade(() -> StargateUpgrade.CHEVRON_UPGRADE);

    public static final RegistryObjectWrapper<JSGItem> CRYSTAL_GLYPH_MILKYWAY = Constants.JSG_ITEM_HELPER.builder("milkyway_glyph_crystal").setInTabs(List.of(CoreTabs.TAB_UPGRADES)).buildUpgrade(() -> StargateUpgrade.MILKYWAY_GLYPHS);
    public static final RegistryObjectWrapper<JSGItem> CRYSTAL_GLYPH_PEGASUS = Constants.JSG_ITEM_HELPER.builder("pegasus_glyph_crystal").setInTabs(List.of(CoreTabs.TAB_UPGRADES)).buildUpgrade(() -> StargateUpgrade.PEGASUS_GLYPHS);
    public static final RegistryObjectWrapper<JSGItem> CRYSTAL_GLYPH_UNIVERSE = Constants.JSG_ITEM_HELPER.builder("universe_glyph_crystal").setInTabs(List.of(CoreTabs.TAB_UPGRADES)).buildUpgrade(() -> StargateUpgrade.UNIVERSE_GLYPHS);

    /**
     * Crafting items
     */
    public static final RegistryObjectWrapper<JSGItem> HOLDER_CRYSTAL = Constants.JSG_ITEM_HELPER.builder("milkyway_crystal_holder").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> HOLDER_CRYSTAL_PEGASUS = Constants.JSG_ITEM_HELPER.builder("pegasus_crystal_holder").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();

    /**
     * TOOLS
     */
    public static final RegistryObjectWrapper<JSGItem> ADMIN_CONTROLLER = REGISTER.register("admin_controller", AdminControllerItem::new);

    public static final RegistryObjectWrapper<JSGItem> UNIVERSE_DIALER = REGISTER.register("universe_dialer", UniverseDialerItem::new);
    public static final RegistryObjectWrapper<JSGItem> GDO = REGISTER.register("gdo", GDOItem::new);
    public static final RegistryObjectWrapper<JSGItem> DIALING_GLOVES = REGISTER.register("dialing_gloves", DialingGlovesItem::new);

    /**
     * FRAGMENTS
     */
    public static final RegistryObjectWrapper<JSGItem> FRAGMENT_MILKYWAY = Constants.JSG_ITEM_HELPER.builder("milkyway_stargate_fragment").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> FRAGMENT_PEGASUS = Constants.JSG_ITEM_HELPER.builder("pegasus_stargate_fragment").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> FRAGMENT_UNIVERSE = Constants.JSG_ITEM_HELPER.builder("universe_stargate_fragment").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> FRAGMENT_TOLLAN = Constants.JSG_ITEM_HELPER.builder("tollan_stargate_fragment").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();

    /**
     * SCHEMATICS
     */
    public static final RegistryObjectWrapper<JSGItem> SCHEMATIC_MILKYWAY = Constants.JSG_ITEM_HELPER.builder("milkyway_schematic").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> SCHEMATIC_PEGASUS = Constants.JSG_ITEM_HELPER.builder("pegasus_schematic").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> SCHEMATIC_UNIVERSE = Constants.JSG_ITEM_HELPER.builder("universe_schematic").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> SCHEMATIC_TOLLAN = Constants.JSG_ITEM_HELPER.builder("tollan_schematic").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();


    /**
     * Iris/Shield upgrade
     */
    public static final RegistryObjectWrapper<JSGItem> IRIS_BLADE = Constants.JSG_ITEM_HELPER.builder("titanium_iris_blade").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> QUAD_IRIS_BLADE = Constants.JSG_ITEM_HELPER.builder("titanium_quad_iris_blade").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> UPGRADE_IRIS = REGISTER.register("titanium_iris", () ->
            IrisItem.createDurability(500, new ItemStack(MaterialType.TITANIUM.getItem(MaterialItemType.INGOT).get()), EnumIrisType.IRIS_TITANIUM)
    );

    public static final RegistryObjectWrapper<JSGItem> IRIS_BLADE_TRINIUM = Constants.JSG_ITEM_HELPER.builder("trinium_iris_blade").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> QUAD_IRIS_BLADE_TRINIUM = Constants.JSG_ITEM_HELPER.builder("trinium_quad_iris_blade").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> UPGRADE_IRIS_TRINIUM = REGISTER.register("trinium_iris", () ->
            IrisItem.createDurability(1000, new ItemStack(MaterialType.TRINIUM.getItem(MaterialItemType.INGOT).get()), EnumIrisType.IRIS_TRINIUM)
    );

    public static final RegistryObjectWrapper<JSGItem> UPGRADE_SHIELD = REGISTER.register("stargate_shield", IrisItem::createShield);
    public static final RegistryObjectWrapper<JSGItem> SHIELD_EMITTER = Constants.JSG_ITEM_HELPER.builder("shield_emitter").clearTooltip().setInTabs(List.of(() -> CoreTabs.TAB_RESOURCES)).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> UPGRADE_IRIS_CREATIVE = REGISTER.register("creative_iris", IrisItem::createCreative);


    public static final RegistryObjectWrapper<CartridgeItem> CARTRIDGE_BLACK = REGISTER.register("black_cartridge", () -> new CartridgeItem(Color.BLACK, 0.08f));
    public static final RegistryObjectWrapper<CartridgeItem> CARTRIDGE_CYAN = REGISTER.register("cyan_cartridge", () -> new CartridgeItem(Color.CYAN, 0.03f));
    public static final RegistryObjectWrapper<CartridgeItem> CARTRIDGE_MAGENTA = REGISTER.register("magenta_cartridge", () -> new CartridgeItem(Color.MAGENTA, 0.02f));
    public static final RegistryObjectWrapper<CartridgeItem> CARTRIDGE_YELLOW = REGISTER.register("yellow_cartridge", () -> new CartridgeItem(Color.YELLOW, 0.01f));

    /**
     * FOOD
     */

    public static final RegistryObjectWrapper<JSGItem> FOOD_CHOCOLATE_BAR = Constants.JSG_ITEM_HELPER.builder("chocolate_bar").setProperties(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible().build(), Consumables.defaultFood().consumeSeconds(0.8f).onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0, false, false), 1)).build())).buildGeneric();
    public static final RegistryObjectWrapper<JSGItem> JIBBARAN_ENHANCER = Constants.JSG_ITEM_HELPER.builder("jibbaran_enhancer").clearTooltip().setProperties(new Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1f).alwaysEdible().build(), Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.STRENGTH, 100, 0, false, true), 0.5f)).build())).buildGeneric();

    /**
     * SPAWN EGGS
     */

    public static final RegistryObjectWrapper<JSGSpawnEggItem> EGG_MASTADGE = Constants.JSG_ITEM_HELPER.builder("mastadge_spawn_egg").buildSpawnEgg(JSGEntities.MASTADGE, 0xC19A6B, 0x814141);

    /**
     * RECORDS
     */
    public static final Map<SoundEvent, RegistryObjectWrapper<JSGMusicDiscItem>> RECORDS = new HashMap<>();

    static {
        var values = new ArrayList<>(SoundEvent.values());
        for (var sound : values) {
            if (sound == null) continue;
            if (!sound.resourceLocation.getPath().startsWith("record.")) continue;
            RECORDS.put(sound,
                    REGISTER.register(
                            "music_disc_" + sound.resourceLocation.getPath().toLowerCase().replaceAll("record\\.", "").replaceAll("\\.", "_"),
                            () -> new JSGMusicDiscItem(sound.event, sound.length)
                    )
            );
        }
    }

    public static void init() {
        Integrations.Loader tConstructRunnable = () -> {
            Constants.JSG_ITEM_HELPER.builder("iris_blade_golden_cast").clearTooltip().setInTabs(List.of(CoreTabs.TAB_INTEGRATIONS)).buildGeneric();
            Constants.JSG_ITEM_HELPER.builder("iris_blade_sand_cast").clearTooltip().setInTabs(List.of(CoreTabs.TAB_INTEGRATIONS)).buildGeneric();
            Constants.JSG_ITEM_HELPER.builder("iris_blade_red_sand_cast").clearTooltip().setInTabs(List.of(CoreTabs.TAB_INTEGRATIONS)).buildGeneric();
            Constants.JSG_ITEM_HELPER.builder("stone_iris_blade").setInTabs(List.of(CoreTabs.TAB_INTEGRATIONS)).buildGeneric();
        };
        Integrations.Loader createRunnable = () -> Constants.JSG_ITEM_HELPER.builder("incomplete_chocolate_bar").clearTooltip().setInTabs(List.of(CoreTabs.TAB_INTEGRATIONS)).buildGeneric();
        if (JSG.isRunningData()) {
            JSG.logger.debug("Registering TC & Create items, because we are running datagen...");
            try {
                tConstructRunnable.run();
                createRunnable.run();
            } catch (Exception e) {
                JSG.logger.error("Error while registering TC & Create items in data run!", e);
            }
        } else {
            Integrations.TCONSTRUCT.addOnLoad(tConstructRunnable);
            Integrations.CREATE.addOnLoad(createRunnable);
        }
    }
}
