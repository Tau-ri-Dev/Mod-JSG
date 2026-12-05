package dev.tauri.jsg.client.listener;

import dev.faststats.screen.onboarding.FirstRunOnboarding;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.config.JSGConfig;
import dev.tauri.jsg.client.screen.gui.DialerVirtualGui;
import dev.tauri.jsg.client.screen.gui.GDOVirtualGui;
import dev.tauri.jsg.client.screen.gui.mainmenu.GuiCustomMainMenu;
import dev.tauri.jsg.client.screen.gui.sggenerator.LevelGenerationScreen;
import dev.tauri.jsg.common.registry.JSGItems;
import dev.tauri.jsgcore.mapping.client.ClientMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = JSG.MOD_ID, value = Dist.CLIENT)
public class ClientListener {

    @SubscribeEvent
    public static void onSounds(PlaySoundEvent event) {
        if (event.getSound() != null && event.getSound().getIdentifier().toString().equalsIgnoreCase("minecraft:music.menu")) {
            event.setSound(null);
        }
    }

    public static boolean initMainMenu = true;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiOpen(ScreenEvent.Opening event) {
        if (event.getScreen() instanceof LevelLoadingScreen screen && Minecraft.getInstance().level == null) {
            event.setNewScreen(new LevelGenerationScreen(screen.loadTracker));
            return;
        }
        if (!JSGConfig.General.disableJSGMainMenu.get()) {
            if (!event.isCanceled() && event.getCurrentScreen() instanceof TitleScreen) {
                if (FirstRunOnboarding.shouldOpen())
                    GuiCustomMainMenu.displayMetricsConsent = true;
                event.setNewScreen(new GuiCustomMainMenu());
                if (initMainMenu) {
                    GuiCustomMainMenu.menuDisplayed = -1;
                    initMainMenu = false;
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiOpen(ScreenEvent.Init.Pre event) {
        onGuiOpenImpl(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiOpen(ScreenEvent.Init.Post event) {
        onGuiOpenImpl(event);
    }

    private static void onGuiOpenImpl(ScreenEvent.Init event) {
        if (event.getScreen() instanceof LevelLoadingScreen screen && Minecraft.getInstance().level == null) {
            Minecraft.getInstance().setScreenAndShow(new LevelGenerationScreen(screen.loadTracker));
            return;
        }
        if (!JSGConfig.General.disableJSGMainMenu.get()) {
            if (event.getScreen() instanceof TitleScreen) {
                if (FirstRunOnboarding.shouldOpen())
                    GuiCustomMainMenu.displayMetricsConsent = true;
                Minecraft.getInstance().setScreenAndShow(new GuiCustomMainMenu());
                if (initMainMenu) {
                    GuiCustomMainMenu.menuDisplayed = -1;
                    initMainMenu = false;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;
        if (ClientMapping.getScreen() instanceof DialerVirtualGui && player.getInventory().contains(stack -> stack.is(JSGItems.UNIVERSE_DIALER.get())))
            player.sendOverlayMessage(Component.translatable("item.jsg.universe_dialer.in_menu.alert"));
        if (ClientMapping.getScreen() instanceof GDOVirtualGui && player.getInventory().contains(stack -> stack.is(JSGItems.GDO.get())))
            player.sendOverlayMessage(Component.translatable("item.jsg.gdo.in_menu.alert"));
    }
}
