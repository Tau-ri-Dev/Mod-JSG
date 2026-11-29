package dev.tauri.jsg.client.screen.gui.admincontroller.element;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.JSG;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ACTabButton extends TabButton {
    public static final Identifier BACKGROUND_TEXTURE = JSGMapping.rl(JSG.MOD_ID, "textures/gui/admin_controller/gui_admin_controller.png");
    public static final int BACKGROUND_W = 512;
    public static final int BACKGROUND_H = 512;
    public static final int HEIGHT = 12;
    public static final int START_X = 4;
    public static final int END_X = 130;
    public static final int START_WIDTH = 24;
    public static final int END_WIDTH = START_WIDTH;
    public static final int WIDTH = END_X + END_WIDTH - START_X;

    public ACTabButton(TabManager pTabManager, Tab pTab, int pWidth) {
        super(pTabManager, pTab, pWidth, HEIGHT);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        blitButton(pGuiGraphics, BACKGROUND_TEXTURE, this.getX(), this.getY(), this.width, this.height,
                START_WIDTH, END_WIDTH, WIDTH, HEIGHT, START_X, getTextureY());
        this.extractLabel(pGuiGraphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }

    private void extractLabel(ActiveTextCollector output) {
        int x = this.getX() + START_WIDTH + 1;
        int y = this.getY();
        int maxX = this.getX() + this.getWidth() - 1 - END_WIDTH;
        int maxY = this.getY() + this.getHeight() - 3;
        output.acceptScrollingWithDefaultCenter(this.getMessage(), x, maxX, y, maxY);
    }

    protected int getTextureY() {
        int i = 0;
        if (this.isSelected() && this.isHoveredOrFocused()) {
            i = 3;
        } else if (this.isSelected()) {
            i = 1;
        } else if (this.isHoveredOrFocused()) {
            i = 2;
        }
        return i * HEIGHT + 256;
    }

    public void blitButton(GuiGraphicsExtractor graphics, Identifier pAtlasLocation, int pX, int pY, int pWidth, int pHeight, int pLeftSliceWidth, int pRightSliceWidth, int pUWidth, int pVHeight, int pTextureX, int pTextureY) {
        pLeftSliceWidth = Math.min(pLeftSliceWidth, pWidth / 2);
        pRightSliceWidth = Math.min(pRightSliceWidth, pWidth / 2);
        if (pWidth == pUWidth && pHeight == pVHeight) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, pAtlasLocation, pX, pY, pTextureX, pTextureY, pWidth, pHeight, BACKGROUND_W, BACKGROUND_H);
        } else {
            graphics.blit(RenderPipelines.GUI_TEXTURED, pAtlasLocation, pX, pY, pTextureX, pTextureY, pLeftSliceWidth, pHeight, BACKGROUND_W, BACKGROUND_H);
            // GuiGraphicsExtractor.blitRepeating is gone in 1.21 - tile the middle slice manually
            int tileX = pX + pLeftSliceWidth;
            int remaining = pWidth - pRightSliceWidth - pLeftSliceWidth;
            int tileU = pTextureX + pLeftSliceWidth;
            int tileUWidth = Math.max(1, pUWidth - pRightSliceWidth - pLeftSliceWidth);
            while (remaining > 0) {
                int sliceW = Math.min(remaining, tileUWidth);
                graphics.blit(RenderPipelines.GUI_TEXTURED, pAtlasLocation, tileX, pY, tileU, pTextureY, sliceW, pHeight, BACKGROUND_W, BACKGROUND_H);
                tileX += sliceW;
                remaining -= sliceW;
            }
            graphics.blit(RenderPipelines.GUI_TEXTURED, pAtlasLocation, pX + pWidth - pRightSliceWidth, pY, pTextureX + pUWidth - pRightSliceWidth, pTextureY, pRightSliceWidth, pHeight, BACKGROUND_W, BACKGROUND_H);
        }
    }
}
