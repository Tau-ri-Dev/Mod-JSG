package dev.tauri.jsg.common.util;

import dev.tauri.jsg.JSG;
import dev.tauri.jsg.mapping.JSGClientMapping;

public class WebsiteUtils {
    public static void openWebsiteToClient(String url) {
        try {
            JSGClientMapping.openUri(url);
        } catch (Exception e) {
            JSG.logger.error("Couldn't open link", e);
        }
    }
}
