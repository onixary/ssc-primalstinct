package net.onixary.sscPrimalstinct.mixin.ssc.client;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimStateController.TransformingController;
import net.onixary.sscPrimalstinct.feral.RegFeralComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TransformingController.class, remap = false)
public abstract class FeralTransformAnimationMixin {
    // SSC 1.10.2 split real transformations into two phases but retained the full cosmetic clips.
    @Unique private static final Identifier TO_FERAL = ShapeShifterCurseFabric.identifier("player_on_transform_normal_to_feral");
    @Unique private static final Identifier FROM_FERAL = ShapeShifterCurseFabric.identifier("player_on_transform_feral_to_normal");

    @Inject(method = "isEnabled", at = @At("HEAD"), cancellable = true)
    private void primalstinct$enabled(PlayerEntity player, AnimSystem.AnimSystemData data, CallbackInfoReturnable<Boolean> cir) {
        if (RegFeralComponent.FERAL.get(player).transitioning()) cir.setReturnValue(true);
    }
    @Inject(method = "getAnimation", at = @At("HEAD"), cancellable = true)
    private void primalstinct$animation(PlayerEntity player, AnimSystem.AnimSystemData data, CallbackInfoReturnable<AnimationHolder> cir) {
        var component = RegFeralComponent.FERAL.get(player);
        if (!component.transitioning()) return;
        // Resolve from the registry each tick: the keyframe stays identical until a resource reload.
        cir.setReturnValue(new AnimationHolder(component.restoring() ? FROM_FERAL : TO_FERAL, true));
    }
}
