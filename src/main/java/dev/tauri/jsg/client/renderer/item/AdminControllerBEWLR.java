package dev.tauri.jsg.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.tauri.jsg.common.loader.ElementEnum;
import dev.tauri.jsgcore.client.renderer.AbstractItemBEWLR;
import dev.tauri.jsgcore.client.renderer.IBufferSource;
import dev.tauri.jsgcore.client.renderer.PoseUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class AdminControllerBEWLR extends AbstractItemBEWLR {
    @Override
    public void renderItem(ItemStack itemStack, ItemDisplayContext itemDisplayContext, PoseStack stack, IBufferSource buffer, int light, int overlay, float partialTick) {
        if(itemDisplayContext == ItemDisplayContext.GUI){
            stack.scale(0.7f, 0.7f, 0.7f);
            PoseUtil.rotate(stack, Axis.ZP.rotationDegrees(-45));
            PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
            stack.translate(0.35, 0.35, 0);
        }
        else if(itemDisplayContext == ItemDisplayContext.GROUND){
            stack.scale(0.7f, 0.7f, 0.7f);
        }
        else if(itemDisplayContext == ItemDisplayContext.FIXED){
            stack.translate(0.5, 0.5, 0.48);
            stack.scale(0.7f, 0.7f, 0.7f);
        }
        else {
            if(itemDisplayContext.firstPerson()){
                PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
                stack.scale(0.4f, 0.4f, 0.4f);
                stack.translate(0, -0.2, -3.5 / 2f);
                PoseUtil.rotate(stack, Axis.ZP.rotationDegrees(5));
            }
            else {
                PoseUtil.rotate(stack, Axis.YP.rotationDegrees(180));
                stack.translate(0, -0.5, -0.8);
                stack.scale(0.7f, 0.7f, 0.7f);
            }
        }

        ElementEnum.ADMIN_CONTROLLER.bindTexture().render(stack, buffer, light, overlay);
    }

    @Override
    public boolean renderHands(ItemDisplayContext itemDisplayContext) {
        return true;
    }
}
