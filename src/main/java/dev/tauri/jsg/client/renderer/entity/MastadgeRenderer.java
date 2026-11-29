package dev.tauri.jsg.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tauri.jsg.JSG;
import dev.tauri.jsg.common.entity.animal.MastadgeEntity;
import dev.tauri.jsg.common.entity.client.JSGEntityModelLayer;
import dev.tauri.jsg.common.entity.client.MastadgeModel;
import dev.tauri.jsgcore.mapping.JSGMapping;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CamelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;

public class MastadgeRenderer extends MobRenderer<MastadgeEntity, CamelRenderState, MastadgeModel> {
    public MastadgeRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new MastadgeModel(pContext.bakeLayer(JSGEntityModelLayer.MASTADGE_LAYER)), 2f);
    }

    @Override
    @Nonnull
    @ParametersAreNonnullByDefault
    public Identifier getTextureLocation(CamelRenderState state) {
        return JSGMapping.rl(JSG.MOD_ID, "textures/entity/mastadge.png");
    }

    @Override
    @Nonnull
    public CamelRenderState createRenderState() {
        return new CamelRenderState();
    }

    @Override
    @ParametersAreNonnullByDefault
    public void extractRenderState(MastadgeEntity entity, CamelRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.saddle = entity.getItemBySlot(EquipmentSlot.SADDLE).copy();
        state.isRidden = entity.isVehicle();
        state.sitPoseAnimationState.copyFrom(entity.sitPoseAnimationState);
        state.sitUpAnimationState.copyFrom(entity.sitUpAnimationState);
        state.idleAnimationState.copyFrom(entity.idleAnimationState);
        state.dashAnimationState.copyFrom(entity.dashAnimationState);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void scale(CamelRenderState state, PoseStack stack) {
        if (state.isBaby) {
            stack.scale(0.5f, 0.5f, 0.5f);
        }
    }
}
