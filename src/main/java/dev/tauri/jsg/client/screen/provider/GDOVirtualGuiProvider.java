package dev.tauri.jsg.client.screen.provider;

import dev.tauri.jsg.client.screen.gui.GDOVirtualGui;
import dev.tauri.jsgcore.mapping.client.ClientMapping;

public class GDOVirtualGuiProvider {
    public static void open() {
        ClientMapping.setScreen(new GDOVirtualGui());
    }
}
