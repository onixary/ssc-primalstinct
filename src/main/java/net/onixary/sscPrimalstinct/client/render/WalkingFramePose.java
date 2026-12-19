package net.onixary.sscPrimalstinct.client.render;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.onixary.shapeShifterCurseFabric.render.form_render.DefaultModelAnimationSystem;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;

/** A view of the vanilla player's already animated joints for one SSC draw pass. */
public record WalkingFramePose(MatrixStack.Entry root, BipedEntityModel<?> player, DefaultModelAnimationSystem names,
                               boolean rider, GeoBone polecatBody) {
    public static final String GAIT_MARKER = "ssc-primalstinct:walking_frame_gait";
    public static final Identifier POLECAT_FORM = new Identifier("shape-shifter-curse", "form_snow_fox_3_sub_marbled_polecat");
    private static final float RIDER_SCALE = 0.85f;
    private static final float RIDER_LEG_SETBACK = 0.1f; // In the frame's local units, after suspending the rider.
    private static final float RIDER_BODY_PITCH = (float)Math.toRadians(10);
    private static final float POLECAT_NECK_INSET = 2f / 16f; // Two model pixels before rider scaling.
    private static final float CHEST_STRAP_Y = 20f / 16f; // Gecko model space, measured up from the footrests.

    /** Scale the whole rider about the harness, including unbound bones and animated joint translations. */
    public static void suspendRider(MatrixStack stack) {
        stack.translate(0, CHEST_STRAP_Y * (1 - RIDER_SCALE), 0);
        stack.scale(RIDER_SCALE, RIDER_SCALE, RIDER_SCALE);
    }

    public boolean isTailRoot(String boneName) {
        if (names == null || names.tailChain == null) return false;
        for (var chain : names.tailChain.chain) {
            if (!chain.isEmpty() && boneName.equals(chain.get(0))) return true;
        }
        return false;
    }

    /** Pitch the tail back and up at its animated attachment point; descendants inherit this once. */
    public static void liftTail(MatrixStack stack, GeoBone bone) {
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90f),
                (bone.getPivotX() - bone.getPosX()) / 16f,
                (bone.getPivotY() + bone.getPosY()) / 16f,
                (bone.getPivotZ() + bone.getPosZ()) / 16f);
    }

    public static boolean isPolecatMount(String name) {
        return name.equals("lowerBody") || name.equals("neckMount") || name.equals("tailMount");
    }

    /** SSC's equipment matrix already contains the entire animated neck-to-head chain, in pixels. */
    public static void alignPolecatHead(Matrix4f head, BipedEntityModel<?> model, GeoBone chest, GeoBone neck) {
        var draw = new MatrixStack();
        draw.scale(16, 16, 16);
        suspendRider(draw);
        var pose = new WalkingFramePose(draw.peek(), model, null, true, chest);
        draw.push();
        pose.align(draw, neck, model.body);
        // Apply the same pre-draw correction as the rider, converting SSC pixels to blocks.
        draw.peek().getPositionMatrix().scale(1f / 16f).mul(head, head);
        head.scale(1f / RIDER_SCALE); // Move the anchor, but keep the helmet's rotation basis unit length.
    }

    public ModelPart joint(String name) {
        if (rider && polecatBody != null && isPolecatMount(name)) return player.body;
        if (names != null) {
            if (name.equals(names.RM_HeadGeoBoneID)) return player.head;
            if (name.equals(names.RM_BodyGeoBoneID)) return player.body;
            if (name.equals(names.RM_LeftArmGeoBoneID)) return player.leftArm;
            if (name.equals(names.RM_RightArmGeoBoneID)) return player.rightArm;
            if (name.equals(names.RM_LeftLegGeoBoneID)) return player.leftLeg;
            if (name.equals(names.RM_RightLegGeoBoneID)) return player.rightLeg;
            return null;
        }
        return switch (name) {
            case "bipedHead" -> player.head;
            case "bipedBody" -> player.body;
            case "bipedLeftArm" -> player.leftArm;
            case "bipedRightArm" -> player.rightArm;
            case "bipedLeftLeg" -> player.leftLeg;
            case "bipedRightLeg" -> player.rightLeg;
            default -> null;
        };
    }

    /** Precede GeckoLib's normal bone draw with a rigid change of joint, never a mesh or GeoBone edit. */
    public void align(MatrixStack stack, GeoBone bone, ModelPart target) {
        // Start from model space even if this joint is nested inside another animated joint.
        stack.peek().getPositionMatrix().set(root.getPositionMatrix());
        stack.peek().getNormalMatrix().set(root.getNormalMatrix());
        // SSC draws Gecko geometry from the feet in a basis rotated 180 degrees about X.
        stack.translate(target.pivotX / 16f, (24 - target.pivotY) / 16f, -target.pivotZ / 16f);
        if (rider && (target == player.leftLeg || target == player.rightLeg)) {
            stack.translate(0, 0, -RIDER_LEG_SETBACK / RIDER_SCALE);
        }
        // The torso hangs below its pivot; positive local X swings the hips back and up.
        float pitch = rider && target == player.body ? target.pitch + RIDER_BODY_PITCH : target.pitch;
        var targetRotation = new Quaternionf().rotationZYX(-target.roll, -target.yaw, pitch);
        if (rider && polecatBody != null && target == player.body && bone != polecatBody) {
            // SSC animates the polecat's waist and mounts independently. Rebuild each from the
            // chest in bind space so the waist stays below it, even during gait crossfades.
            var offset = new Vector3f(bone.getPivotX() - polecatBody.getPivotX(),
                    bone.getPivotY() - polecatBody.getPivotY(), bone.getPivotZ() - polecatBody.getPivotZ());
            offset.rotate(targetRotation).div(16);
            stack.translate(offset.x, offset.y, offset.z);
            if (bone.getName().equals("neckMount")) {
                // Seat the neck inside the chest without tipping the look chain when crouching.
                stack.translate(0, -POLECAT_NECK_INSET, 0);
                targetRotation.identity();
            }
        }
        var oldRotation = new Quaternionf().rotationZYX(bone.getRotZ(), bone.getRotY(), bone.getRotX());
        stack.multiply(targetRotation.mul(oldRotation.conjugate()));
        // Cancel just the upcoming Gecko translation to the posed joint. Gecko still draws with
        // its own bind pivot, cube offsets, scale, visibility and child transforms.
        stack.translate((bone.getPosX() - bone.getPivotX()) / 16f,
                (-bone.getPosY() - bone.getPivotY()) / 16f, (-bone.getPosZ() - bone.getPivotZ()) / 16f);
    }
}
