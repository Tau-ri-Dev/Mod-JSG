package dev.tauri.jsg.client.screen.gui.mainmenu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.api.JSGApi;
import dev.tauri.jsg.api.client.screen.EnumMainMenuGateType;
import dev.tauri.jsg.api.registry.JSGSymbolTypes;
import dev.tauri.jsg.api.stargate.ChevronEnum;
import dev.tauri.jsg.api.stargate.StargatePointOfOriginsDefaults;
import dev.tauri.jsg.api.stargate.network.address.symbol.types.SymbolMilkyWayEnum;
import dev.tauri.jsg.api.stargate.network.address.symbol.types.SymbolPegasusEnum;
import dev.tauri.jsg.api.stargate.network.address.symbol.types.SymbolUniverseEnum;
import dev.tauri.jsg.api.stargate.type.StargateTypes;
import dev.tauri.jsg.client.renderer.blockentity.stargate.ChevronTextureList;
import dev.tauri.jsg.client.renderer.blockentity.stargate.StargateMilkyWayRenderer;
import dev.tauri.jsg.client.renderer.blockentity.stargate.StargatePegasusRenderer;
import dev.tauri.jsg.common.loader.ElementEnum;
import dev.tauri.jsgcore.client.model.AbstractOBJModel;
import dev.tauri.jsgcore.client.renderer.EmissiveRenderer;
import dev.tauri.jsgcore.client.renderer.GuiModelRenderer;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import dev.tauri.jsgcore.client.renderer.PoseUtil;
import dev.tauri.jsgcore.client.renderer.shader.RenderTypes;
import dev.tauri.jsgcore.common.registry.CoreBiomeOverlays;
import dev.tauri.jsgcore.common.util.math.NumberUtils;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;


public class MainMenuGateRenderer {
    public static Identifier getIconsTexture(EnumMainMenuGateType gateType) {
        return switch (gateType) {
            case PEGASUS -> JSGMapping.rl(JSG.MOD_ID, "textures/gui/mainmenu/icons_pg.png");
            case UNIVERSE -> JSGMapping.rl(JSG.MOD_ID, "textures/gui/mainmenu/icons_uni.png");
            default -> JSGMapping.rl(JSG.MOD_ID, "textures/gui/mainmenu/icons_mw.png");
        };
    }

    public static double coefficient = 1.0;

    public static float disassemblyCoef = 0;

    private static PoseStack poseStack;
    private static IBufferSource source;

    @SuppressWarnings("all")
    public static void renderGate(GuiGraphicsExtractor graphics, EnumMainMenuGateType gateType, int x, int y, float size, double tick) {
        renderGate(graphics, gateType, x, y, 0f, size, 7, true, tick);
    }

    @SuppressWarnings("all")
    public static void renderGate(GuiGraphicsExtractor graphics, EnumMainMenuGateType gateType, int x, int y, float zFactor, float size, int chevronsActive, boolean finalActive, double tick) {
        coefficient = 1 * 0.75; //JSGConfig.General.mainMenuRingRotationCoefficient;
        var disassembly = disassemblyCoef;
        GuiModelRenderer.submit(graphics, x - (int) (size * 10), y - (int) (size * 10), x + (int) (size * 10), y + (int) (size * 10), (stack, bufferSource) -> {
            poseStack = stack;
            source = bufferSource;
            disassemblyCoef = disassembly;
            poseStack.pushPose();

            poseStack.scale(size, -size, size);
            poseStack.pushPose();
            PoseUtil.rotate(poseStack, Axis.YP.rotationDegrees(Math.min(1f, (disassembly * 2f)) * 90));

            AbstractOBJModel.setGUIRender();

            switch (gateType) {
                case MILKYWAY:
                    renderMWGate(tick, chevronsActive, finalActive);
                    break;
                case PEGASUS:
                    renderPEGGate(tick);
                    break;
                case UNIVERSE:
                    renderUNIGate(tick);
                    break;
                default:
                    break;
            }

            AbstractOBJModel.resetRenderType();

            poseStack.popPose();
            poseStack.popPose();
            disassemblyCoef = 0;
        });
        disassemblyCoef = 0;
    }

    @SuppressWarnings("all")
    public static void renderDHD(GuiGraphicsExtractor graphics, EnumMainMenuGateType gateType, int x, int y, float zFactor, float size, double tick) {
        coefficient = 1 * 0.75; //JSGConfig.General.mainMenuRingRotationCoefficient;
        var disassembly = disassemblyCoef;
        GuiModelRenderer.submit(graphics, x - (int) (size * 10), y - (int) (size * 10), x + (int) (size * 10), y + (int) (size * 10), (stack, bufferSource) -> {
            poseStack = stack;
            source = bufferSource;
            disassemblyCoef = disassembly;
            poseStack.pushPose();

            poseStack.scale(size, -size, size);
            poseStack.pushPose();
            PoseUtil.rotate(poseStack, Axis.YP.rotationDegrees(180 - Math.min(1f, (disassembly * 2f)) * 90));

            AbstractOBJModel.setGUIRender();

            switch (gateType) {
                case MILKYWAY:
                    renderMWDHD(tick);
                    break;
                default:
                    break;
            }

            AbstractOBJModel.resetRenderType();

            poseStack.popPose();
            poseStack.popPose();
            disassemblyCoef = 0;
        });
        disassemblyCoef = 0;
    }

    private static void renderMWGate(double tick, int chevronsActive, boolean finalActive) {
        var disCoef = Math.max(0, disassemblyCoef - 0.5f) * 2.5f;
        // Ring
        poseStack.pushPose();
        poseStack.translate(StargateMilkyWayRenderer.RING_LOC.x, StargateMilkyWayRenderer.RING_LOC.z, StargateMilkyWayRenderer.RING_LOC.y);
        PoseUtil.rotate(poseStack, Axis.ZP.rotationDegrees((float) (-(tick * (1.8f * coefficient / 2)) % 360)));
        poseStack.translate(-StargateMilkyWayRenderer.RING_LOC.x, -StargateMilkyWayRenderer.RING_LOC.z, -StargateMilkyWayRenderer.RING_LOC.y);
        poseStack.translate(0, 0, disCoef);
        ElementEnum.MILKYWAY_RING.bindTexture().render(poseStack, source, 0);
        JSGSymbolTypes.MILKYWAY.get().getOrigin().getModel(StargateTypes.MILKYWAY.get(), StargatePointOfOriginsDefaults.get(StargateTypes.MILKYWAY.get(), StargatePointOfOriginsDefaults.MilkyWay.TAURI), StargatePointOfOriginsDefaults.VARIANT_GATE).render(poseStack, source, 0);

        poseStack.popPose();

        // Chevrons
        poseStack.pushPose();
        ChevronTextureList chevrons = new ChevronTextureList(JSGApi.JSG_LOADERS_HOLDER.texture(), "milkyway/chevron", chevronsActive, finalActive);
        chevrons.initClient();
        for (ChevronEnum chevron : ChevronEnum.values()) {
            for (int i = 0; i < 2; i++) {
                boolean light = (i == 1);
                var chevronCoef = 1f; //(chevron.rotationIndex *f);
                poseStack.pushPose();
                PoseUtil.rotate(poseStack, Axis.ZP.rotationDegrees(chevron.rotation));
                poseStack.translate(0, 0, disCoef * 2f * chevronCoef);
                JSGApi.JSG_LOADERS_HOLDER.texture().getTexture(chevrons.get(CoreBiomeOverlays.NORMAL.get(), chevron, light)).bindTexture();
                ElementEnum.MILKYWAY_CHEVRON_MOVING.render(poseStack, source, 0);
                poseStack.translate(0, 0, disCoef * chevronCoef);
                ElementEnum.MILKYWAY_CHEVRON_LIGHT.render(poseStack, source, 0);
                poseStack.translate(0, 0, -disCoef * 4f * chevronCoef);
                if (!light) {
                    ElementEnum.MILKYWAY_CHEVRON_FRAME.bindTexture().render(poseStack, source, 0);
                    ElementEnum.MILKYWAY_CHEVRON_BACK.render(poseStack, source, 0);
                }
                poseStack.popPose();
            }
        }
        poseStack.popPose();

        // Gate
        poseStack.pushPose();
        ElementEnum.MILKYWAY_GATE.bindTexture().render(poseStack, source, 0);
        poseStack.popPose();
    }

    private static void renderMWDHD(double tick) {
        var disCoef = Math.max(0, disassemblyCoef - 0.5f) * 1.5f;

        poseStack.pushPose();
        ElementEnum.MILKYWAY_DHD_BASE.bindTexture().render(poseStack, source, 0);

        poseStack.pushPose();
        poseStack.translate(0, disCoef * 4, 0);
        ElementEnum.MILKYWAY_DHD_BUTTON_CONSOLE.render(poseStack, source, 0);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0, disCoef, 0);
        ElementEnum.MILKYWAY_DHD_CRYSTAL_HOLDER.render(poseStack, source, 0);
        poseStack.popPose();

        ElementEnum.MILKYWAY_DHD_UPGRADE_COVER.render(poseStack, source, 0);

        poseStack.pushPose();
        poseStack.translate(0, disCoef * 2, 0);
        ElementEnum.MILKYWAY_DHD_CRYSTALS.bindTexture().render(poseStack, source, 0);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(0, disCoef * 3, 0);
        ElementEnum.MILKYWAY_DHD_CONTROL_CRYSTAL.render(poseStack, source, 0);
        poseStack.popPose();

        var origin = StargatePointOfOriginsDefaults.get(StargateTypes.MILKYWAY.get(), StargatePointOfOriginsDefaults.MilkyWay.TAURI);
        for (SymbolMilkyWayEnum symbol : SymbolMilkyWayEnum.values()) {
            poseStack.pushPose();
            poseStack.translate(0, disCoef * 5, 0);
            if (symbol.origin()) {
                // render plate for PoO
                var plate = JSGApi.JSG_LOADERS_HOLDER.model().getModelResource("milkyway/dhd/buttons/4_base.obj");
                var plateLight = JSGApi.JSG_LOADERS_HOLDER.model().getModelResource("milkyway/dhd/buttons/4.obj");
                ElementEnum.MILKYWAY_DHD_BASE.bindTexture(CoreBiomeOverlays.NORMAL);
                JSGApi.JSG_LOADERS_HOLDER.model().getModel(plate).render(poseStack, source, 0);

                JSGApi.JSG_LOADERS_HOLDER.texture().getTexture(getMWDHDButtonTexture(symbol)).bindTexture();
                JSGApi.JSG_LOADERS_HOLDER.model().getModel(plateLight).render(poseStack, source, 0);
            }

            // render symbol light emissive
            JSGApi.JSG_LOADERS_HOLDER.texture().getTexture(getMWDHDButtonTexture(symbol)).bindTexture();
            symbol.getModel(StargateTypes.MILKYWAY.get(), origin, StargatePointOfOriginsDefaults.VARIANT_DHD_LIGHT).render(poseStack, source, 0);
            // render symbol base
            ElementEnum.MILKYWAY_DHD_BASE.bindTexture(CoreBiomeOverlays.NORMAL);
            symbol.getModel(StargateTypes.MILKYWAY.get(), origin, StargatePointOfOriginsDefaults.VARIANT_DHD).render(poseStack, source, 0);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static Identifier getMWDHDButtonTexture(SymbolMilkyWayEnum symbol) {
        if (symbol.brb())
            return JSGMapping.rl(JSG.MOD_ID, "textures/tesr/milkyway/dhd/dhd_brb_0.webp");

        return JSGMapping.rl(JSG.MOD_ID, "textures/tesr/milkyway/dhd/dhd_button_light_0.webp");
    }

    private static void renderUNIGate(double tick) {
        poseStack.pushPose();
        poseStack.scale(1.14f, 1.14f, 1.14f);
        poseStack.pushPose();
        PoseUtil.rotate(poseStack, Axis.ZP.rotationDegrees((float) (-(tick * (1.8f * coefficient / 2)) % 360)));

        // Gate
        poseStack.pushPose();
        ElementEnum.UNIVERSE_GATE.bindTexture().render(poseStack, source, 0);
        poseStack.popPose();

        // Chevrons
        poseStack.pushPose();
        ChevronTextureList chevrons = new ChevronTextureList(JSGApi.JSG_LOADERS_HOLDER.texture(), "universe/universe_chevron", 9, true);
        chevrons.initClient();
        for (ChevronEnum chevron : ChevronEnum.values()) {
            for (int i = 0; i < 2; i++) {
                boolean light = (i == 1);
                poseStack.pushPose();
                PoseUtil.rotate(poseStack, Axis.ZP.rotationDegrees(chevron.rotation));
                JSGApi.JSG_LOADERS_HOLDER.texture().getTexture(chevrons.get(CoreBiomeOverlays.NORMAL.get(), chevron, light)).bindTexture();
                ElementEnum.UNIVERSE_CHEVRON.render(poseStack, source, 0);
                poseStack.popPose();
            }
        }
        poseStack.popPose();

        // Symbols
        ElementEnum.UNIVERSE_SYMBOL.bindTexture(CoreBiomeOverlays.NORMAL);
        for (SymbolUniverseEnum symbol : SymbolUniverseEnum.values()) {
            if (symbol == SymbolUniverseEnum.TOP_CHEVRON) continue;
            float color = 0.25f;
            switch (symbol) {
                case G17:
                case G10:
                case G15:
                case G20:
                case G26:
                case G28:
                case G13:
                case G18:
                case G6:
                    color += 0.6f;
                    break;
                default:
                    break;
            }
            poseStack.pushPose();
            symbol.getModel(symbol.getSymbolType().getPointOfOriginType(), null, StargatePointOfOriginsDefaults.VARIANT_GATE).render(poseStack, source, 0, false, color);
            poseStack.popPose();
        }

        poseStack.popPose();
        poseStack.popPose();
    }

    private static void renderPEGGate(double tick) {
        // Ring
        poseStack.pushPose();
        ElementEnum.PEGASUS_RING.bindTexture().render(poseStack, source, 0);
        poseStack.popPose();

        // Gate
        poseStack.pushPose();
        ElementEnum.PEGASUS_GATE.bindTexture().render(poseStack, source, 0);
        poseStack.popPose();

        int glyphsCount = (int) ((tick * coefficient / 2) % (37 * 3));
        if (glyphsCount > 36) glyphsCount = 36;

        int chevronsCount = glyphsCount / 4;

        poseStack.pushPose();
        for (int i = 0; i < glyphsCount; i++) {
            renderPegasusGlyph(JSGSymbolTypes.PEGASUS.get().valueOf(i), i);
        }
        poseStack.popPose();

        // Chevrons
        if (chevronsCount == 4) chevronsCount = 3;
        if (chevronsCount == 5) chevronsCount = 3;
        if (chevronsCount > 5) chevronsCount -= 2;
        poseStack.pushPose();
        ChevronTextureList chevrons = new ChevronTextureList(JSGApi.JSG_LOADERS_HOLDER.texture(), "pegasus/chevron", chevronsCount, (chevronsCount == 7));
        chevrons.initClient();

        for (ChevronEnum chevron : ChevronEnum.values()) {
            for (int i = 0; i < 2; i++) {
                boolean light = (i == 1);
                poseStack.pushPose();
                PoseUtil.rotate(poseStack, Axis.ZP.rotationDegrees(chevron.rotation));
                JSGApi.JSG_LOADERS_HOLDER.texture().getTexture(chevrons.get(CoreBiomeOverlays.NORMAL.get(), chevron, light)).bindTexture();
                ElementEnum.PEGASUS_CHEVRON_MOVING.render(poseStack, source, 0);
                ElementEnum.PEGASUS_CHEVRON_LIGHT.render(poseStack, source, 0);
                if (!light) {
                    ElementEnum.PEGASUS_CHEVRON_FRAME.bindTexture().render(poseStack, source, 0);
                    ElementEnum.PEGASUS_CHEVRON_BACK.render(poseStack, source, 0);
                }
                poseStack.popPose();
            }
        }
        poseStack.popPose();
    }

    private static void renderPegasusGlyph(SymbolPegasusEnum symbol, int slot) {
        float tileSize = 0.270f;
        symbol.bindIconTexture(null, StargatePointOfOriginsDefaults.VARIANT_GATE_PNG);
        double[] slotPos = StargatePegasusRenderer.getPositionInRingAtIndex(StargatePegasusRenderer.GLYPHS_RING_RADIUS, slot + 1);

        poseStack.pushPose();
        // Round is necessary here, since Minecraft doesn't handle many decimal places very well in this case,
        // so that the texture just ceases to exist.
        poseStack.translate(NumberUtils.round(slotPos[0], 3), NumberUtils.round(slotPos[1], 3), 2.05 + 0.17);
        PoseUtil.rotate(poseStack, Axis.XP.rotationDegrees(90));

        PoseUtil.rotate(poseStack, Axis.YN.rotationDegrees((float) slotPos[2]));
        Matrix4f matrix = poseStack.last().pose();
        var buffer = source.getBuffer(RenderTypes.TEXTURE.apply(EmissiveRenderer.getTexture(null)));
        buffer.addVertex(matrix, -tileSize, 0, -tileSize).setUv(0, 0).setColor(-1);
        buffer.addVertex(matrix, -tileSize, 0, tileSize).setUv(0, 1).setColor(-1);
        buffer.addVertex(matrix, tileSize, 0, tileSize).setUv(1, 1).setColor(-1);
        buffer.addVertex(matrix, tileSize, 0, -tileSize).setUv(1, 0).setColor(-1);
        poseStack.popPose();
    }
}
