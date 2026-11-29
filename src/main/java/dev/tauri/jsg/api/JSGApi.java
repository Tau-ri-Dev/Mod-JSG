package dev.tauri.jsg.api;

import com.mojang.logging.annotations.MethodsReturnNonnullByDefault;
import dev.tauri.jsg.api.stargate.network.IStargateNetwork;
import dev.tauri.jsgcore.LoggerWrapper;
import dev.tauri.jsgcore.client.LoadersHolder;
import dev.tauri.jsgcore.common.registry.helper.RegistryHelper;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Function;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("unused")
public class JSGApi {
    public static final String MOD_ID = "jsg";
    public static final RegistryHelper REGISTRY_HELPER = new RegistryHelper(JSGApi.MOD_ID);
    public static final LoadersHolder JSG_LOADERS_HOLDER = LoadersHolder.getOrCreate(JSGApi.MOD_ID, JSGApi.class);
    public static String MOD_VERSION;
    public static LoggerWrapper logger;
    public static Function<ServerLevel, IStargateNetwork> SGNGetter = null;
    public static Class<?> jsgModMainClass;

    /**
     * Contains las pos of player (client side) - helps to debug sound in main menu.
     */
    public static BlockPos lastPlayerPosInWorld = new BlockPos(0, 0, 0);

    public static Identifier rl(String path) {
        return JSGMapping.rl(MOD_ID, path);
    }

    public static IStargateNetwork getStargateNetwork(ServerLevel level) {
        return SGNGetter.apply(level);
    }

    public static boolean isDevBuild() {
        if (MOD_VERSION == null) return false;
        return MOD_VERSION.toLowerCase().contains("-dev");
    }

    public static void init() {
    }
}
