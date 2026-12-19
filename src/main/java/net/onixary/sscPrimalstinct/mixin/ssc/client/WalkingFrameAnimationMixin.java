package net.onixary.sscPrimalstinct.mixin.ssc.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.player_animation.AnimationHolder;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AbstractAnimStateController;
import net.onixary.shapeShifterCurseFabric.player_animation.v3.AnimSystem;
import net.onixary.shapeShifterCurseFabric.player_form.utils.FormUtils;
import net.onixary.sscPrimalstinct.client.render.WalkingFramePose;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;

@Mixin(value = AnimSystem.class, remap = false)
public abstract class WalkingFrameAnimationMixin {
    @Unique private KeyframeAnimation primalstinct$source;
    @Unique private KeyframeAnimation primalstinct$framed;

    // Only the locomotion FSM call; transform preprocessing and power callbacks keep running.
    @WrapOperation(method = "getAnimation", at = @At(value = "INVOKE",
            desc = @Desc(owner = AbstractAnimStateController.class, value = "getAnimation",
                    args = {PlayerEntity.class, AnimSystem.AnimSystemData.class}, ret = AnimationHolder.class)))
    private AnimationHolder primalstinct$vanillaGait(AbstractAnimStateController controller, PlayerEntity player,
            AnimSystem.AnimSystemData data, Operation<AnimationHolder> original) {
        var gait = original.call(controller, player, data);
        if (gait == null || gait.getAnimation() == null || !WalkingFrame.active(player)) return gait;
        // SSC compares clips by identity. Keep this copy stable between ticks and never tag the shared asset.
        var source = gait.getAnimation();
        var form = FormUtils.getPlayerForm(player).getFormID();
        if (source != primalstinct$source || !form.equals(primalstinct$framed.extraData.get(WalkingFramePose.GAIT_MARKER))) {
            primalstinct$source = source;
            var copy = source.mutableCopy();
            copy.extraData.put(WalkingFramePose.GAIT_MARKER, form);
            primalstinct$framed = copy.build();
        }
        var framed = new AnimationHolder(primalstinct$framed, true, gait.getSpeed(), gait.getFade());
        framed.animationID = gait.animationID;
        return framed;
    }
}
