package net.onixary.sscPrimalstinct.mixin.ssc.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.ShapeShifterCurseFabric;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.tr7zw.firstperson.LogicHandler", remap = false)
public abstract class WalkingFrameFirstPersonMixin {
    // SSC leaves a feral adjustment in these settings. Ignore it for the mounted body's
    // position only; FirstPerson still owns body rendering, hand selection and its settings.
    @ModifyExpressionValue(method = "updatePositionOffset", at = {
            @At(value = "FIELD", target = "Ldev/tr7zw/firstperson/versionless/config/FirstPersonSettings;xOffset:I"),
            @At(value = "FIELD", target = "Ldev/tr7zw/firstperson/versionless/config/FirstPersonSettings;sneakXOffset:I"),
            @At(value = "FIELD", target = "Ldev/tr7zw/firstperson/versionless/config/FirstPersonSettings;sitXOffset:I")
    })
    private int primalstinct$uprightBodyOffset(int offset, Entity entity, float tickDelta) {
        return ShapeShifterCurseFabric.clientConfig.enableChangeFPMConfig && entity instanceof PlayerEntity player
                && WalkingFrame.active(player) ? 0 : offset;
    }
}
