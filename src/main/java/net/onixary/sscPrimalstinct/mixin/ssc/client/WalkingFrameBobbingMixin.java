package net.onixary.sscPrimalstinct.mixin.ssc.client;

import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.additional_power.FormCameraBobbingPower;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = FormCameraBobbingPower.class, remap = false)
public abstract class WalkingFrameBobbingMixin extends Power {
    protected WalkingFrameBobbingMixin(PowerType<?> type, LivingEntity entity) { super(type, entity); }

    @Override public boolean isActive() {
        return super.isActive() && !(entity instanceof PlayerEntity player && WalkingFrame.active(player)
                && WalkingFrame.onlyFormSources(player, this));
    }
}
