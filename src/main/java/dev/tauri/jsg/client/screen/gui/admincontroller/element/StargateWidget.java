package dev.tauri.jsg.client.screen.gui.admincontroller.element;

import com.mojang.math.Axis;
import dev.tauri.jsg.client.renderer.blockentity.stargate.StargateAbstractRenderer;
import dev.tauri.jsg.common.blockentity.stargate.StargateAbstractBaseBE;
import dev.tauri.jsgcore.client.model.AbstractOBJModel;
import dev.tauri.jsgcore.client.renderer.GuiModelRenderer;
import dev.tauri.jsgcore.client.renderer.PoseUtil;
import dev.tauri.jsgcore.client.screen.util.GuiHelper;
import dev.tauri.jsgcore.mapping.client.ClientMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.network.chat.Component;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Optional;
import java.util.function.Supplier;

@ParametersAreNonnullByDefault
public class StargateWidget extends AbstractWidget {
    protected final Supplier<Optional<StargateAbstractBaseBE<?, ?>>> gateSupplier;

    protected int offsetX;
    protected int offsetY;

    protected LayoutSettings layoutSettings = LayoutSettings.defaults();
    protected LayoutSettings nextLayoutSettings = null;
    protected long animationStart;

    protected int outlineWidth = 0;
    protected int outlineColor = 0xffffffff;
    protected boolean outlineShade = false;

    protected float customScale = 1f;

    public StargateWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage, Supplier<Optional<StargateAbstractBaseBE<?, ?>>> gateSupplier) {
        super(pX, pY, pWidth, pHeight, pMessage);
        this.gateSupplier = gateSupplier;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        if (outlineWidth > 0) {
            pGuiGraphics.fill(getX() - outlineWidth - 1, getY() - outlineWidth - 1, getX() + getWidth() + outlineWidth * 2 + 1, getY() + getHeight() + outlineWidth * 2 + 1, 0xffBABABA);
        }
        pGuiGraphics.enableScissor(getX(), getY(), getX() + getWidth(), getY() + getHeight());
        renderStargate(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        pGuiGraphics.disableScissor();
        if (outlineWidth > 0) {
            GuiHelper.renderOutline(pGuiGraphics, getX() - outlineWidth - 1, getY() - outlineWidth - 1, getWidth() + outlineWidth * 2 + 1, getHeight() + outlineWidth * 2 + 1, outlineColor, outlineWidth, outlineShade);
        }
    }

    public StargateWidget outline(int outlineWidth, int outlineColor, boolean outlineShade) {
        this.outlineWidth = outlineWidth;
        this.outlineColor = outlineColor;
        this.outlineShade = outlineShade;
        return this;
    }

    public StargateWidget offset(int x, int y) {
        this.offsetX = x;
        this.offsetY = y;
        return this;
    }

    public StargateWidget scale(float scale) {
        this.customScale = scale;
        return this;
    }

    public StargateWidget layout(LayoutSettings layoutSettings) {
        this.layoutSettings = layoutSettings;
        return this;
    }

    public StargateWidget animateTo(LayoutSettings layoutSettings) {
        if (this.nextLayoutSettings != null) {
            var ns = nextLayoutSettings.getExposed();
            var s = layoutSettings.getExposed();
            var isSame = ns.paddingBottom == s.paddingBottom && ns.paddingLeft == s.paddingLeft && ns.paddingRight == s.paddingRight && ns.paddingTop == s.paddingTop;
            if (isSame) return this;
        }
        this.nextLayoutSettings = layoutSettings;
        this.animationStart = ClientMapping.getGuiTicks() + 3;
        return this;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {

    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return false;
    }

    public void renderStargate(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        var stargate = gateSupplier.get();
        if (stargate.isEmpty()) return;
        var gateTile = stargate.get();

        // Get and check renderer
        BlockEntityRenderer<?, ?> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(gateTile);
        if (!(renderer instanceof StargateAbstractRenderer<?> gateRenderer)) return;

        var s = layoutSettings.getExposed();
        if (nextLayoutSettings != null) {
            var progress = (ClientMapping.getGuiTicks() + partialTick - animationStart) / 10;
            if (progress < 0) progress = 0;
            var ns = nextLayoutSettings.getExposed();
            var isSame = ns.paddingBottom == s.paddingBottom && ns.paddingLeft == s.paddingLeft && ns.paddingRight == s.paddingRight && ns.paddingTop == s.paddingTop;
            if (progress > 1f || isSame) {
                layoutSettings = nextLayoutSettings;
                nextLayoutSettings = null;
                animationStart = 0;
                s = layoutSettings.getExposed();
            } else {
                var tempLayout = LayoutSettings.defaults();
                tempLayout.paddingRight((int) (s.paddingRight + (ns.paddingRight - s.paddingRight) * progress));
                tempLayout.paddingLeft((int) (s.paddingLeft + (ns.paddingLeft - s.paddingLeft) * progress));
                tempLayout.paddingBottom((int) (s.paddingBottom + (ns.paddingBottom - s.paddingBottom) * progress));
                tempLayout.paddingTop((int) (s.paddingTop + (ns.paddingTop - s.paddingTop) * progress));
                s = tempLayout.getExposed();
            }
        }

        var d = gateRenderer.getGateDiameter();
        var scale = (float) Math.sqrt(getWidth() * getWidth() + getHeight() * getHeight()) / (d * (float) Math.sqrt(2));
        var finalScale = scale * customScale;
        var x = getX() + getWidth() / 2f + s.paddingLeft - s.paddingRight + offsetX;
        var y = getY() + getHeight() / 2f + s.paddingTop - s.paddingBottom + offsetY;

        // ---------------------
        // RENDER THE GATE

        GuiModelRenderer.submit(graphics, getX(), getY(), getX() + getWidth(), getY() + getHeight(), (stack, source) -> {
            stack.translate(x - getX() - getWidth() / 2f, y - getY() - getHeight() / 2f, 2);
            stack.scale(-finalScale, -finalScale, -finalScale);
            PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));

            AbstractOBJModel.setLegacyRender();
            gateRenderer.initForGui(gateTile, stack, source, partialTick);
            gateRenderer.renderWholeGate();
            AbstractOBJModel.resetRenderType();
        });

        // ---------------------
    }
}
