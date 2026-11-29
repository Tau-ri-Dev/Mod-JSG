package dev.tauri.jsg.api.stargate;

import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsgcore.common.loader.PointOfOriginsLoader;
import dev.tauri.jsgcore.common.symbol.pointoforigin.IPointOfOriginType;
import dev.tauri.jsgcore.common.symbol.pointoforigin.PointOfOrigin;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public interface StargatePointOfOriginsDefaults {
    String VARIANT_DHD = "dhd.obj";
    String VARIANT_DHD_LIGHT = "dhd_light.obj";
    String VARIANT_GATE = "stargate.obj";
    String VARIANT_ICON = "icon.png";
    String VARIANT_GATE_PNG = "stargate.png";
    String VARIANT_GATE_OFF_PNG = "stargate_off.png";

    @Nullable
    static PointOfOrigin get(IPointOfOriginType type, Identifier location) {
        return PointOfOriginsLoader.INSTANCE.getOriginByIdOrElse(type, location, null);
    }

    interface MilkyWay {
        Identifier DEFAULT = JSGMapping.rl(JSGApi.MOD_ID, "default");
        Identifier P7J_989 = JSGMapping.rl(JSGApi.MOD_ID, "p7j989");
        Identifier NETHER = JSGMapping.rl(JSGApi.MOD_ID, "nether");
        Identifier ANTARCTICA = JSGMapping.rl(JSGApi.MOD_ID, "antarctica");
        Identifier ABYDOS = JSGMapping.rl(JSGApi.MOD_ID, "abydos");
        Identifier TAURI = JSGMapping.rl(JSGApi.MOD_ID, "tauri");
    }
}
