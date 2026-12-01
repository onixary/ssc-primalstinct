package net.onixary.sscPrimalstinct.mixin.ssc.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.features.ExtraItemFeatureRenderer;
import net.onixary.shapeShifterCurseFabric.features.MouthItemFeature;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Suppress the mouth/back feature and its FirstPersonModel companion, not the vanilla hand pass.
@Mixin(value = {MouthItemFeature.class, ExtraItemFeatureRenderer.class}, remap = false)
public abstract class WalkingFrameMouthItemMixin {
    @Inject(target = @Desc(value = "render", args = {MatrixStack.class, VertexConsumerProvider.class, int.class,
            LivingEntity.class, float.class, float.class, float.class, float.class, float.class, float.class}),
            at = @At("HEAD"), cancellable = true)
    private void primalstinct$skipFeralItem(MatrixStack stack, VertexConsumerProvider providers, int light,
            LivingEntity entity, float angle, float distance, float tick, float progress, float yaw, float pitch,
            CallbackInfo ci) {
        if (entity instanceof PlayerEntity player && WalkingFrame.active(player)) ci.cancel();
    }
}
