package dev.tauri.jsg.client.screen.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.tauri.jsg.common.packet.JSGPacketHandler;
import dev.tauri.jsg.common.packet.packets.linkable.UniverseDialerKeyPressedToServer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import javax.annotation.ParametersAreNonnullByDefault;

public class DialerVirtualGui extends Screen {
    public DialerVirtualGui() {
        super(Component.literal("Remote Dialer"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    @ParametersAreNonnullByDefault
    @SuppressWarnings("all")
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE && this.shouldCloseOnEsc()) {
            this.onClose();
            return true;
        }
        if (event.key() == InputConstants.KEY_BACKSPACE) {
           JSGPacketHandler.sendToServer(new UniverseDialerKeyPressedToServer(' ', true, Minecraft.getInstance().hasShiftDown(), Minecraft.getInstance().hasAltDown(), Minecraft.getInstance().hasControlDown()));
            return true;
        }
        return false;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (event.isAllowedChatCharacter()) {
            JSGPacketHandler.sendToServer(new UniverseDialerKeyPressedToServer((char) event.codepoint(), false, Minecraft.getInstance().hasShiftDown(), Minecraft.getInstance().hasAltDown(), Minecraft.getInstance().hasControlDown()));
            return true;
        }
        return false;
    }
}
