package dev.tauri.jsg.client.listener;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.client.item.tooltip.ClientStargateInventoryTooltip;
import dev.tauri.jsg.client.renderer.StargateWormholeEffect;
import dev.tauri.jsg.client.renderer.item.AdminControllerBEWLR;
import dev.tauri.jsg.client.renderer.item.GarageDoorOpenerBEWLR;
import dev.tauri.jsg.client.renderer.item.dialer.UniverseDialerBEWLR;
import dev.tauri.jsg.client.renderer.item.dialhomedevice.DHDMilkyWayBEWLR;
import dev.tauri.jsg.client.renderer.item.dialhomedevice.DHDPegasusBEWLR;
import dev.tauri.jsg.client.renderer.item.dialhomedevice.part.*;
import dev.tauri.jsg.common.entity.client.JSGEntityModelLayer;
import dev.tauri.jsg.common.entity.client.MastadgeModel;
import dev.tauri.jsg.common.item.tooltips.ServerStargateInventoryTooltip;
import dev.tauri.jsg.common.registry.JSGBlocks;
import dev.tauri.jsg.common.registry.JSGDimensionEffects;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsgcore.client.model.JSGBakedModelWrapper;
import dev.tauri.jsgcore.client.renderer.AbstractItemBEWLR;
import dev.tauri.jsgcore.client.renderer.GuiModelRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

import static dev.tauri.jsg.client.listener.InputHandlerClient.CATEGORY;
import static dev.tauri.jsg.client.listener.InputHandlerClient.KEY_BINDINGS;

@EventBusSubscriber(modid = JSG.MOD_ID, value = Dist.CLIENT)
public class ClientModListener {

    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        for (var m : KEY_BINDINGS)
            event.register(m);
    }

    @SubscribeEvent
    public static void registerItemStackRenderableTooltips(RegisterClientTooltipComponentFactoriesEvent e) {
        e.register(ServerStargateInventoryTooltip.class, ClientStargateInventoryTooltip::new);
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(JSGEntityModelLayer.MASTADGE_LAYER, MastadgeModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiLayersEvent event) {
        event.registerAboveAll(dev.tauri.jsgcore.mapping.JSGMapping.rl(dev.tauri.jsg.JSG.MOD_ID, "wormhole_overlay"), StargateWormholeEffect::render);
    }

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterCustomEnvironmentEffectRendererEvent event) {
        JSGDimensionEffects.register(event);
    }

    @SubscribeEvent
    public static void registerPictureInPictureRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(GuiModelRenderer.State.class, GuiModelRenderer::new);
    }

    /**
     * Assigns renderers to items that are rendered by the {@link AbstractItemBEWLR}
     */
    @SubscribeEvent
    public static void registerItemModels(RegisterItemModelsEvent event) {
        JSGBakedModelWrapper.registerRenderer(JSGItems.UNIVERSE_DIALER.get(), new UniverseDialerBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.GDO.get(), new GarageDoorOpenerBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.ADMIN_CONTROLLER.get(), new AdminControllerBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGBlocks.DHD_MILKYWAY.get().asItem(), new DHDMilkyWayBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGBlocks.DHD_PEGASUS.get().asItem(), new DHDPegasusBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.DHD_NAQUADAH_TANK.get(), new DHDFluidTankBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.MILKYWAY_DHD_BUTTONS_CONSOLE.get(), new DHDMilkyWayButtonsConsoleBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.MILKYWAY_DHD_UPGRADES_COVER.get(), new DHDMilkyWayUpgradesCoverBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.PEGASUS_DHD_BUTTONS_CONSOLE.get(), new DHDPegasusButtonsConsoleBEWLR());
        JSGBakedModelWrapper.registerRenderer(JSGItems.PEGASUS_DHD_UPGRADES_COVER.get(), new DHDPegasusUpgradesCoverBEWLR());
    }
}
