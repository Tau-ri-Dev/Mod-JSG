package dev.tauri.jsg.client.screen.gui.admincontroller.tabs;

import dev.tauri.jsg.client.screen.gui.admincontroller.AdminControllerGUI;
import dev.tauri.jsgcore.client.screen.util.GuiHelper;
import dev.tauri.jsgcore.common.util.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public abstract class AdminControllerTabAsWidget extends AbstractWidget implements IAdminControllerTab {
    protected final Component title;
    protected final AdminControllerGUI baseGUI;

    public AdminControllerTabAsWidget(AdminControllerGUI baseGUI, Component title) {
        super(baseGUI.guiInnerLeft, baseGUI.guiInnerTop, baseGUI.xInnerSize, baseGUI.yInnerSize, title);
        this.baseGUI = baseGUI;
        this.title = title;
    }

    @Override
    public AdminControllerGUI getBaseGUI() {
        return baseGUI;
    }

    @Override
    public Component getTabTitle() {
        return title;
    }

    @Override
    public Component getTabExtraNarration() {
        return Component.empty();
    }

    @Override
    public void visitChildren(Consumer<AbstractWidget> widgetConsumer) {
        widgetConsumer.accept(this);
    }

    @Override
    public void doLayout(ScreenRectangle screenRectangle) {
    }

    public int[] getCenterPos(int rectWidth, int rectHeight) {
        var xy = GuiHelper.getCenterPos(rectWidth, rectHeight, getWidth(), getHeight());
        xy[0] += getX();
        xy[1] += getY();
        return xy;
    }

    // only in some versions
    public Layout getLayout() {
        var layout = new FrameLayout(getX(), getY(), getWidth(), getHeight());
        layout.addChild(this);
        return layout;
    }
}
