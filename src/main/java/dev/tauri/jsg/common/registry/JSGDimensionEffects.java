package dev.tauri.jsg.common.registry;

import dev.tauri.jsg.client.renderer.dimension.AbydosSkyEffects;
import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;

public class JSGDimensionEffects {
    public static void register(RegisterCustomEnvironmentEffectRendererEvent event) {
        var abydos = new AbydosSkyEffects();
        event.registerSkyboxRenderer(JSGDimensions.ABYDOS.identifier(), abydos);
        event.registerCloudRenderer(JSGDimensions.ABYDOS.identifier(), abydos);
    }
}
