package dev.tauri.jsg.client.renderer.blockentity.generator;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.tauri.jsg.common.blockentity.generator.AbstractNaquadahGeneratorBE;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import javax.annotation.ParametersAreNonnullByDefault;

public class AbstractNaquadahGeneratorRenderer<S extends AbstractNaquadahGeneratorRendererState> implements BlockEntityRenderer<AbstractNaquadahGeneratorBE, BlockEntityRenderState> {
    public AbstractNaquadahGeneratorRenderer(BlockEntityRendererProvider.Context ignored) {
    }

    @Override
    public BlockEntityRenderState createRenderState() {
        return new BlockEntityRenderState();
    }

    @Override
    @ParametersAreNonnullByDefault
    public void submit(BlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {

    }
}
