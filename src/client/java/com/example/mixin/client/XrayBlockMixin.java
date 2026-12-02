package com.example.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.example.xray.XrayState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(Block.class)
public class XrayBlockMixin {
	@Inject(method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Z",
			at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private static void xray$face3(BlockState state, BlockState neighbor, Direction face, CallbackInfoReturnable<Boolean> cir) {
		if (XrayState.enabled) {
			cir.setReturnValue(XrayState.isSelected(state));
		}
	}

	@Inject(method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;)Z",
			at = @At("HEAD"), cancellable = true, require = 0, remap = false)
	private static void xray$face5(BlockState state, BlockGetter level, BlockPos pos, Direction face, BlockPos neighborPos, CallbackInfoReturnable<Boolean> cir) {
		if (XrayState.enabled) {
			cir.setReturnValue(XrayState.isSelected(state));
		}
	}
}
