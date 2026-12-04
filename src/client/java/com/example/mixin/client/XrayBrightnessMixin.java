package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.xray.XrayState;
import com.mojang.blaze3d.vertex.QuadInstance;

import net.minecraft.client.renderer.block.BlockModelLighter;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BlockModelLighter.class)
public abstract class XrayBrightnessMixin {
    private static final int XRAY_FULL_BRIGHT = 0x00F000F0;

    @Inject(
            method = "prepareQuadAmbientOcclusion",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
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
            ci.cancel();
        }
    }

    @ModifyVariable(
            method = "prepareQuadFlat",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,
            require = 0
    )
    private int xray$fullBrightSelectedBlocks(int lightCoords, BlockAndTintGetter level,
            BlockState state, BlockPos pos, int originalLightCoords,
            BakedQuad quad, QuadInstance outputInstance) {
        if (XrayState.enabled && XrayState.isSelected(state)) {
            return XRAY_FULL_BRIGHT;
        }
        return lightCoords;
    }
}
