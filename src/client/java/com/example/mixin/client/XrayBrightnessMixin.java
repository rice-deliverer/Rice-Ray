package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.xray.XrayState;
import com.mojang.blaze3d.vertex.QuadInstance;

import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = BlockModelLighter.class, remap = false)
public abstract class XrayBrightnessMixin {
    private static final int XRAY_FULL_BRIGHT = 0x00F000F0;
    private static final int XRAY_WHITE_COLOR = 0xFFFFFFFF;

    @Inject(
            method = "prepareQuadAmbientOcclusion",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private void xray$removeAmbientOcclusion(
            BlockAndTintGetter level,
            BlockState state,
            BlockPos centerPosition,
            BakedQuad quad,
            QuadInstance outputInstance,
            CallbackInfo ci
    ) {
        if (XrayState.enabled && XrayState.isSelected(state)) {
            ((BlockModelLighter) (Object) this).prepareQuadFlat(
                    level,
                    state,
                    centerPosition,
                    XRAY_FULL_BRIGHT,
                    quad,
                    outputInstance
            );
            outputInstance.setLightCoords(XRAY_FULL_BRIGHT);
            outputInstance.setColor(XRAY_WHITE_COLOR);
            ci.cancel();
        }
    }

    @Inject(
            method = "prepareQuadFlat",
            at = @At("TAIL"),
            require = 0,
            remap = false
    )
    private void xray$fullBrightSelectedBlocks(
            BlockAndTintGetter level,
            BlockState state,
            BlockPos pos,
            int lightCoords,
            BakedQuad quad,
            QuadInstance outputInstance,
            CallbackInfo ci
    ) {
        if (XrayState.enabled && XrayState.isSelected(state)) {
            outputInstance.setLightCoords(XRAY_FULL_BRIGHT);
            outputInstance.setColor(XRAY_WHITE_COLOR);
        }
    }
}
