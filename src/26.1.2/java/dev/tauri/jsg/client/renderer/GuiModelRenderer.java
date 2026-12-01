package dev.tauri.jsg.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.function.BiConsumer;

/**
 * Renders 3D models into GUI
 */
public class GuiModelRenderer extends PictureInPictureRenderer<GuiModelRenderer.State> {
    public GuiModelRenderer(net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    /**
     * @param renderer gets pose in GUI pixels with its origin in the middle of the given area
     */
    public static void submit(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, BiConsumer<PoseStack, IBufferSource> renderer) {
        var scissor = graphics.peekScissorStack();
        graphics.submitPictureInPictureRenderState(new State(x0, y0, x1, y1, 1, scissor, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissor), renderer));
    }

    @Override
    public @NonNull Class<State> getRenderStateClass() {
        return State.class;
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2f;
    }

    @Override
    protected void renderToTexture(State state, PoseStack poseStack) {
        poseStack.scale(1, 1, -1);
        state.renderer.accept(poseStack, bufferSource::getBuffer);
    }

    @Override
    protected @NonNull String getTextureLabel() {
        return "jsg model";
    }

    public record State(int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds,
                        BiConsumer<PoseStack, IBufferSource> renderer) implements PictureInPictureRenderState {
    }
}
