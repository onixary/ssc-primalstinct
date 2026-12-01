package net.onixary.sscPrimalstinct.mixin.ssc;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import virtuoel.pehkui.api.ScaleTypes;

@Mixin(LivingEntity.class)
public abstract class WalkingFrameEyeHeightMixin {
    @Unique private boolean primalstinct$frameEyes;

    @Inject(method = "tick", at = @At("HEAD"))
    private void primalstinct$refreshEyes(CallbackInfo ci) {
        if ((Object)this instanceof PlayerEntity player) {
            boolean worn = WalkingFrame.active(player);
            if (worn != primalstinct$frameEyes) {
                primalstinct$frameEyes = worn;
                player.calculateDimensions(); // Refresh the cached eye height even if the pose hasn't changed.
            }
        }
    }

    @Inject(method = "getEyeHeight(Lnet/minecraft/entity/EntityPose;Lnet/minecraft/entity/EntityDimensions;)F",
            at = @At("HEAD"), cancellable = true)
    private void primalstinct$uprightEyes(EntityPose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
        if (!primalstinct$frameEyes || pose == EntityPose.SLEEPING) return;
        PlayerEntity player = (PlayerEntity)(Object)this;
        // SSC sets HEIGHT from the current form's scale; EYE_HEIGHT additionally lowers quadrupeds.
        float bodyScale = ScaleTypes.HEIGHT.getScaleData(player).getScale();
        cir.setReturnValue(player.getActiveEyeHeight(pose, dimensions) * bodyScale);
    }
}
