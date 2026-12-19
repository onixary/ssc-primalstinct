package net.onixary.sscPrimalstinct.mixin.ssc.client;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.onixary.shapeShifterCurseFabric.player_form.RegPlayerForms;
import net.onixary.sscPrimalstinct.client.render.WalkingFramePose;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KeyframeAnimationPlayer.class, remap = false)
public abstract class WalkingFrameGaitChannelsMixin {
    @Shadow @Final private KeyframeAnimation data;

    @Inject(method = "get3DTransform", at = @At("HEAD"), cancellable = true)
    private void primalstinct$keepVanillaJoint(String part, TransformType type, float tick, Vec3f incoming,
            CallbackInfoReturnable<Vec3f> cir) {
        if (type != TransformType.POSITION && type != TransformType.ROTATION) return;
        var form = data.extraData.get(WalkingFramePose.GAIT_MARKER);
        if (form == null) return;
        // PlayerAnimator calls its whole-player transform "body" and its chest "torso".
        // Item attachments follow the hands, not feral gait offsets. Tail and wing tracks stay active.
        switch (part) {
            case "body", "torso", "head", "leftArm", "rightArm", "leftLeg", "rightLeg",
                    "leftItem", "rightItem" -> cir.setReturnValue(incoming);
            default -> {
                if (WalkingFramePose.isPolecatMount(part) && RegPlayerForms.SNOW_FOX_3_SUB_MARBLED_POLECAT.getFormID().equals(form)) {
                    cir.setReturnValue(incoming);
                }
            }
        }
    }
}
