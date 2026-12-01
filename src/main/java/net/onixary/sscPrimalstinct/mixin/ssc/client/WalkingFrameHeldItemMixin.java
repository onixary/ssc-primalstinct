package net.onixary.sscPrimalstinct.mixin.ssc.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.player_form.IForm;
import net.onixary.shapeShifterCurseFabric.player_form.PlayerFormBodyType;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;

// SSC merges shouldHideItem into the vanilla feature at priority 99,999,999.
@Mixin(value = HeldItemFeatureRenderer.class, priority = 100_000_000, remap = false)
public abstract class WalkingFrameHeldItemMixin {
    @Dynamic("SSC AdjustItemHoldFeatureRendererMixin")
    @ModifyExpressionValue(method = "shouldHideItem", at = @At(value = "INVOKE",
            desc = @Desc(owner = IForm.class, value = "getBodyType", ret = PlayerFormBodyType.class)))
    private PlayerFormBodyType primalstinct$handPose(PlayerFormBodyType original, LivingEntity entity) {
        // Bypass only the feral veto. SSC's independent hide-item power still applies.
        return original == PlayerFormBodyType.FERAL && entity instanceof PlayerEntity player && WalkingFrame.active(player)
                ? PlayerFormBodyType.NORMAL : original;
    }
}
