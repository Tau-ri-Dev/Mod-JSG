package dev.tauri.jsg.mapping;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Panorama;

/**
 * Replacement of the panorama in the main menu.
 */
public abstract class JSGPanorama extends Panorama {
    protected abstract void render(GuiGraphicsExtractor graphics, int width, int height);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int width, int height, boolean shouldSpin) {
        render(graphics, width, height);
    }
}
