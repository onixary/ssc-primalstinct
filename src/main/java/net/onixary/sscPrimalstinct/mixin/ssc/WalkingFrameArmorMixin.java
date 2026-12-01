package net.onixary.sscPrimalstinct.mixin.ssc;

import io.github.apace100.apoli.power.ConditionedRestrictArmorPower;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.RestrictArmorPower;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {RestrictArmorPower.class, ConditionedRestrictArmorPower.class}, remap = false)
public abstract class WalkingFrameArmorMixin extends Power {
    protected WalkingFrameArmorMixin(PowerType<?> type, LivingEntity entity) { super(type, entity); }

    @Inject(method = "canEquip", at = @At("HEAD"), cancellable = true)
    private void primalstinct$allowFormArmor(ItemStack stack, EquipmentSlot slot, CallbackInfoReturnable<Boolean> cir) {
        if (slot.getType() == EquipmentSlot.Type.ARMOR && entity instanceof PlayerEntity player
                && WalkingFrame.active(player) && WalkingFrame.onlyFormSources(player, this)) cir.setReturnValue(true);
    }
}
