package net.onixary.sscPrimalstinct.mixin.ssc.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.onixary.shapeShifterCurseFabric.render.form_render.DefaultModelAnimationSystem;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormModel;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderUtils;
import net.onixary.sscPrimalstinct.client.render.WalkingFramePose;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import software.bernie.geckolib.cache.object.GeoBone;

@Mixin(value = DefaultModelAnimationSystem.class, remap = false)
public abstract class WalkingFrameHeadEquipmentMixin {
    @Shadow public String RM_BodyGeoBoneID;

    @ModifyExpressionValue(method = "modifyHeadPart", at = @At(value = "INVOKE",
            desc = @Desc(owner = FormRenderUtils.class, value = "computeModelMatrixStack",
                    args = GeoBone.class, ret = MatrixStack.class)))
    private MatrixStack primalstinct$followNeckMount(MatrixStack head, PlayerEntity player,
            BipedEntityModel<?> model, FormModel form) {
        if (!WalkingFramePose.POLECAT_FORM.equals(form.Form) || !WalkingFrame.active(player)) return head;
        var chest = form.getCachedGeoBone(RM_BodyGeoBoneID);
        var neck = form.getCachedGeoBone("neckMount");
        if (chest != null && neck != null) {
            WalkingFramePose.alignPolecatHead(head.peek().getPositionMatrix(), model, chest, neck);
        }
        return head;
    }
}
