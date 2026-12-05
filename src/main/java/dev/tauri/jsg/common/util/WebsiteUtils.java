package dev.tauri.jsg.common.util;

import dev.tauri.jsg.JSG;
import dev.tauri.jsgcore.mapping.client.ClientMapping;

public class WebsiteUtils {
    public static void openWebsiteToClient(String url) {
        try {
            ClientMapping.openUri(url);
        } catch (Exception e) {
            JSG.logger.error("Couldn't open link", e);
        }
    }
}
