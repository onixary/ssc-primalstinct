package net.onixary.sscPrimalstinct.mixin.ssc.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.onixary.shapeShifterCurseFabric.render.form_render.DefaultModelAnimationSystem;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormAnimatable;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormModel;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderUtils;
import net.onixary.shapeShifterCurseFabric.render.form_render.FormRenderer;
import net.onixary.sscPrimalstinct.client.render.WalkingFramePose;
import net.onixary.sscPrimalstinct.feral.WalkingFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

@Mixin(value = FormRenderer.class, remap = false)
public abstract class WalkingFrameRenderMixin extends GeoObjectRenderer<FormAnimatable> {
    @Unique private static final Identifier FRAME_MODEL = new Identifier("ssc-primalstinct", "geo/equipment/bipedal_walking_frame.geo.json");
    @Unique private static final Identifier FRAME_TEXTURE = new Identifier("ssc-primalstinct", "textures/equipment/bipedal_walking_frame.png");
    @Unique private static final Identifier POLECAT_FORM = new Identifier("shape-shifter-curse", "form_snow_fox_3_sub_marbled_polecat");
    @Shadow public FormModel realModel;
    @Unique private WalkingFramePose primalstinct$pose;

    protected WalkingFrameRenderMixin(GeoModel<FormAnimatable> model) { super(model); }

    @Override
    public void actuallyRender(MatrixStack stack, FormAnimatable form, BakedGeoModel model, RenderLayer layer,
            VertexConsumerProvider providers, VertexConsumer vertices, boolean rerender, float tick, int light,
            int overlay, float r, float g, float b, float a) {
        var previous = primalstinct$pose;
        primalstinct$pose = null;
        try {
            if (!(form.e instanceof AbstractClientPlayerEntity player) || !WalkingFrame.active(player) ||
                    !(MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerEntityRenderer renderer)) {
                super.actuallyRender(stack, form, model, layer, providers, vertices, rerender, tick, light, overlay, r, g, b, a);
                return;
            }
            var biped = renderer.getModel();
            stack.push();
            try {
                WalkingFramePose.suspendRider(stack);
                var names = realModel.AnimationSystem instanceof DefaultModelAnimationSystem system ? system : null;
                var polecatBody = POLECAT_FORM.equals(realModel.Form)
                        ? realModel.getCachedGeoBone(names == null ? "bipedBody" : names.RM_BodyGeoBoneID) : null;
                primalstinct$pose = new WalkingFramePose(stack.peek(), biped, names, true, polecatBody);
                super.actuallyRender(stack, form, model, layer, providers, vertices, rerender, tick, light, overlay, r, g, b, a);
            } finally {
                stack.pop();
            }

            // The attachment is equipment, not a form layer: it must never affect SSC's model/skin selection.
            if (rerender) return;
            var skin = realModel.getTextureResource(form);
            RenderLayer frameLayer;
            if (layer == RenderLayer.getEntityTranslucent(skin)) frameLayer = RenderLayer.getEntityCutoutNoCull(FRAME_TEXTURE);
            else if (layer.isOutline()) frameLayer = RenderLayer.getOutline(FRAME_TEXTURE);
            else return; // The form's emissive pass must not make the equipment glow.
            var forms = FormRenderUtils.getPlayerAllFormRenderer(form.e);
            if (forms.isEmpty() || forms.get(0) != (Object)this) return;
            var frame = GeckoLibCache.getBakedModels().get(FRAME_MODEL);
            if (frame == null) return;
            primalstinct$pose = new WalkingFramePose(stack.peek(), biped, null, false, null);
            var buffer = providers.getBuffer(frameLayer);
            for (var bone : frame.topLevelBones()) {
                renderRecursively(stack, form, bone, frameLayer, providers, buffer, true, tick, light, overlay, r, g, b, a);
            }
        } finally {
            primalstinct$pose = previous;
        }
    }

    @Override
    public void renderRecursively(MatrixStack stack, FormAnimatable form, GeoBone bone, RenderLayer layer,
            VertexConsumerProvider providers, VertexConsumer vertices, boolean rerender, float tick, int light,
            int overlay, float r, float g, float b, float a) {
        ModelPart joint = primalstinct$pose == null ? null : primalstinct$pose.joint(bone.getName());
        boolean tailRoot = primalstinct$pose != null && primalstinct$pose.isTailRoot(bone.getName());
        if (joint != null || tailRoot) stack.push();
        try {
            if (joint != null) primalstinct$pose.align(stack, bone, joint);
            if (tailRoot) WalkingFramePose.liftTail(stack, bone);
            super.renderRecursively(stack, form, bone, layer, providers, vertices, rerender, tick, light, overlay, r, g, b, a);
        } finally {
            if (joint != null || tailRoot) stack.pop();
        }
    }
}
