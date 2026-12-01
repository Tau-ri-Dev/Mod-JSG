package dev.tauri.jsg.client.renderer.item.dialhomedevice.part;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.tauri.jsg.client.renderer.item.dialhomedevice.DHDAbstractBEWLR;
import dev.tauri.jsg.common.loader.ElementEnum;
import dev.tauri.jsgcore.client.renderer.BlockRenderer;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import dev.tauri.jsgcore.client.renderer.PoseUtil;
import dev.tauri.jsgcore.client.texture.ITexture;
import dev.tauri.jsgcore.common.definition.material.MaterialType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;

import java.awt.*;
import java.util.Optional;

public class DHDFluidTankBEWLR extends DHDAbstractBEWLR {
    @Override
    public void renderDHD(ItemStack itemStack, ItemDisplayContext itemDisplayContext, PoseStack stack, IBufferSource bufferSource, int light, int overlay, float partialTick) {
        if (itemDisplayContext == ItemDisplayContext.GROUND) {
            stack.scale(5f, 5f, 5f);
            stack.translate(0, -0.1, 0);
        } else if (itemDisplayContext.firstPerson()) {
            stack.scale(5f, 5f, 5f);
            stack.translate(0, 0.17, -0.05);
            PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
        } else if (itemDisplayContext == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || itemDisplayContext == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
            stack.scale(5f, 5f, 5f);
            stack.translate(0, 0, -0.05);
            PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
        } else if (itemDisplayContext == ItemDisplayContext.GUI) {
            stack.scale(9f, 9f, 9f);
            stack.translate(0, -0.03, 0);
            PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
        } else if (itemDisplayContext == ItemDisplayContext.FIXED) {
            stack.translate(1, 0, -1);
            stack.scale(5f, 5f, 5f);
            stack.translate(-0.03, 0.3, 0);
        }
        ElementEnum.MILKYWAY_DHD_FLUID_TANK_BASE.bindTexture()
                .render(stack, bufferSource, light, false, 1, true);
        TextureAtlasSprite sprite = BlockRenderer.getFluidTexture(new FluidStack(MaterialType.REFINED_NAQUADAH.getFluid().get(), 1000), BlockRenderer.FluidTextureType.STILL);
        if (sprite != null) {
            stack.pushPose();
            float height = Optional.ofNullable(itemStack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(itemStack)))
                    .map(c -> (float) ((double) c.getAmountAsInt(0) / (double) Math.max(1, c.getCapacityAsInt(0, c.getResource(0)))))
                    .orElse(0f);
            stack.scale(1, height, 1);
            ITexture.bindTextureWithMc(sprite.atlasLocation());
            var color = new Color(BlockRenderer.getFluidTintColor(new FluidStack(MaterialType.REFINED_NAQUADAH.getFluid().get(), 1000)), true);
            ElementEnum.MILKYWAY_DHD_FLUID_TANK_FLUID
                    .render(stack, bufferSource, light, overlay, false, color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f, true, sprite);
            stack.popPose();
        }
        ElementEnum.MILKYWAY_DHD_FLUID_TANK_GLASS
                .bindTexture()
                .render(stack, bufferSource, light, overlay, false, 1, 1, 1, 0.999f, true);
    }

    @Override
    public boolean renderHands(ItemDisplayContext itemDisplayContext) {
        return true;
    }
}
