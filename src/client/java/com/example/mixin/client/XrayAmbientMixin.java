package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.example.xray.XrayState;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;

@Mixin(BlockStateModelPart.class)
public interface XrayAmbientMixin {
    @Inject(
            method = "useAmbientOcclusion()Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private void xray$noAmbientOcclusion(
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (XrayState.enabled) {
            cir.setReturnValue(false);
        }
    }
}
