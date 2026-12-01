package dev.tauri.jsg.mapping;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import com.mojang.blaze3d.Blaze3D;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.gui.modlist.ModListScreen;

import javax.annotation.Nullable;
import java.net.URI;

/**
 * Methods of the client that differ across versions.
 */
public class JSGClientMapping {
    @Nullable
    public static Screen getScreen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static int getLightCoords(Level level, BlockPos pos) {
        return LightCoordsUtil.getLightCoords(level, pos);
    }

    public static Screen createOptionsScreen(Screen parent) {
        return new OptionsScreen(parent, Minecraft.getInstance().options);
    }

    public static Screen createModListScreen(Screen parent) {
        return ModListScreen.create(parent);
    }

    public static void openUri(String uri) {
        Blaze3D.openUri(URI.create(uri));
    }

    /**
     * Setup of a translucent entity render type with culling.
     */
    public static RenderSetup.RenderSetupBuilder translucentCull() {
        return RenderSetup.builder(RenderPipelines.ENTITY_TRANSLUCENT_CULL).setOitPipelines(RenderPipelines.OIT_ENTITY_CULL);
    }
}
