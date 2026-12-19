package net.onixary.sscPrimalstinct.client.render;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.Test;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class WalkingFramePoseTest {
    private static PlayerEntityModel<?> biped() {
        var parts = PlayerEntityModel.getTexturedModelData(Dilation.NONE, false);
        return new PlayerEntityModel<>(parts.getRoot().createPart(64, 64), false);
    }

    @Test public void differentLengthLimbsShareVanillaJointButKeepTheirOwnEndpoints() {
        checkAnimatedLimb(false, "bipedRightArm", 0);
    }

    @Test public void riderPivotsAndEndpointsFollowTheSamePoseAtEightyFivePercentScale() {
        checkAnimatedLimb(true, "bipedRightArm", 0);
    }

    @Test public void bothRiderLegsMoveBackInFrameSpaceWithoutShiftingTheFrameLegs() {
        for (String leg : new String[]{"bipedLeftLeg", "bipedRightLeg"}) {
            checkAnimatedLimb(true, leg, .1f);
            checkAnimatedLimb(false, leg, 0);
        }
    }

    private void checkAnimatedLimb(boolean rider, String jointName, float expectedSetback) {
        var player = biped();

        MatrixStack draw = new MatrixStack();
        draw.translate(-1, 3, 2);
        draw.multiply(new Quaternionf().rotateY(.33f));
        MatrixStack.Entry frameRoot = draw.peek();
        draw.push();
        if (rider) WalkingFramePose.suspendRider(draw);
        MatrixStack.Entry root = draw.peek();
        WalkingFramePose pose = new WalkingFramePose(root, player, null, rider, null);
        ModelPart target = pose.joint(jointName);
        target.setPivot(5.4f, 4.1f, -2.8f);
        target.setAngles(.8f, -.5f, .3f);
        MatrixStack vanilla = new MatrixStack();
        target.rotate(vanilla);
        // A nonstandard feral bind joint nested beneath an already posed parent.
        draw.push();
        draw.translate(3, -2, 7);
        draw.multiply(new Quaternionf().rotateX(.62f));
        GeoBone bone = new GeoBone(null, jointName, false, null, false, false);
        bone.setPivotX(7); bone.setPivotY(13); bone.setPivotZ(-4);
        bone.setRotX(-.3f); bone.setRotY(.4f); bone.setRotZ(.9f);
        bone.setPosX(2); bone.setPosY(-1); bone.setPosZ(3);
        bone.setScaleY(.8f);
        pose.align(draw, bone, target);
        RenderUtils.prepMatrixForBone(draw, bone);

        // Compare the pivot and endpoints against Minecraft's own animated ModelPart transform.
        for (float length : new float[]{0, 6, 12}) {
            var actual = new Vector3f(7, 13 - length, -4).div(16).mulPosition(draw.peek().getPositionMatrix());
            var expected = new Vector3f(0, length * .8f / 16, 0).mulPosition(vanilla.peek().getPositionMatrix());
            expected.set(expected.x, 1.5f - expected.y, -expected.z);
            if (rider) expected.sub(0, 1.25f, 0).mul(.85f).add(0, 1.25f, 0);
            expected.z -= expectedSetback;
            expected.mulPosition(frameRoot.getPositionMatrix());
            assertEquals(0f, expected.distance(actual), 1e-5f);
        }
        assertEquals(13f, bone.getPivotY(), 0f);
        assertEquals(-.3f, bone.getRotX(), 0f);
        assertEquals(.8f, bone.getScaleY(), 0f);
    }

    @Test public void onlyTheRidersHipsSwingBackAndUpAroundTheAnimatedBodyPivot() {
        var player = biped();
        player.body.setPivot(2, 4, -3);
        player.body.setAngles(.4f, -.2f, .1f);
        var bone = new GeoBone(null, "bipedBody", false, null, false, false);
        bone.setPivotY(17); bone.setPosZ(-2); bone.setRotX(.6f);
        for (boolean rider : new boolean[]{true, false}) {
            var draw = new MatrixStack();
            var pose = new WalkingFramePose(draw.peek(), player, null, rider, null);
            draw.push();
            pose.align(draw, bone, pose.joint(bone.getName()));
            RenderUtils.prepMatrixForBone(draw, bone);
            var matrix = draw.peek().getPositionMatrix();
            var pivot = new Vector3f(0, 17f / 16, 0).mulPosition(matrix);
            assertEquals(0, pivot.distance(new Vector3f(2, 20, 3).div(16)), 1e-6f);
            var hips = new Vector3f(0, -1, 0).mulDirection(matrix);
            var expected = new Vector3f(0, -1, 0);
            if (rider) expected.rotateX((float)Math.toRadians(10));
            expected.rotateX(.4f).rotateY(.2f).rotateZ(-.1f);
            assertEquals(0, hips.distance(expected), 1e-6f);
        }
        assertEquals(.4f, player.body.pitch, 0);
        assertEquals(.6f, bone.getRotX(), 0);
    }

    @Test public void polecatMountsFollowTheChestWithOnlyTheNeckRecessedDespiteFeralAnimation() {
        var player = biped();
        player.body.setPivot(0, 3, -2);
        player.body.setAngles(.5f, -.2f, .1f);
        var draw = new MatrixStack();
        WalkingFramePose.suspendRider(draw);
        var chest = new GeoBone(null, "bipedBody", false, null, false, false);
        chest.setPivotY(24);
        var waist = new GeoBone(null, "lowerBody", false, null, false, false);
        waist.setPivotY(14);
        var tail = new GeoBone(waist, "tailMount", false, null, false, false);
        tail.setPivotY(6.3f); tail.setPivotZ(-.8f);
        var neck = new GeoBone(null, "neckMount", false, null, false, false);
        neck.setPivotY(24);
        var pose = new WalkingFramePose(draw.peek(), player, null, true, chest);
        var other = new WalkingFramePose(draw.peek(), player, null, true, null);
        draw.push();
        pose.align(draw, chest, player.body);
        RenderUtils.prepMatrixForBone(draw, chest);
        var torso = draw.peek().getPositionMatrix();
        for (var bone : new GeoBone[]{waist, tail, neck}) {
            assertNull(other.joint(bone.getName()));
            assertSame(player.body, pose.joint(bone.getName()));
            bone.setPosX(-1); bone.setPosY(10); bone.setPosZ(3);
            bone.setRotX((float)Math.PI / 2); bone.setRotY(.4f); bone.setRotZ(-.1f);
            draw.push();
            pose.align(draw, bone, pose.joint(bone.getName()));
            RenderUtils.prepMatrixForBone(draw, bone);
            var matrix = draw.peek().getPositionMatrix();
            var pivot = new Vector3f(bone.getPivotX(), bone.getPivotY(), bone.getPivotZ()).div(16);
            var expectedPivot = new Vector3f(pivot).mulPosition(torso);
            if (bone == neck) expectedPivot.y -= 2f / 16f * .85f;
            assertEquals(bone.getName(), 0, expectedPivot.distance(pivot.mulPosition(matrix)), 1e-6f);
            // The neck stays level while crouching; only its descendants supply look rotation.
            var orientation = bone == neck ? pose.root().getPositionMatrix() : torso;
            var expectedUp = new Vector3f(0, 1, 0).mulDirection(orientation);
            var expectedFront = new Vector3f(0, 0, 1).mulDirection(orientation);
            assertEquals(bone.getName(), 0, expectedUp.distance(new Vector3f(0, 1, 0).mulDirection(matrix)), 1e-6f);
            assertEquals(bone.getName(), 0, expectedFront.distance(new Vector3f(0, 0, 1).mulDirection(matrix)), 1e-6f);
            assertEquals(10f, bone.getPosY(), 0);
            draw.pop();
        }
        draw.pop();
        assertNull(pose.joint("neck_0"));
        assertNull(pose.joint("ik_head"));
        assertNull(pose.joint("tail_0"));
    }

    @Test public void polecatHelmetTracksTheRecessedNeckWhileCrouchingWithoutScalingItsLookRotation() {
        var player = biped();
        player.body.setPivot(0, 3.2f, -1);
        player.body.setAngles(.5f, -.2f, 0);
        var chest = new GeoBone(null, "bipedBody", false, null, false, false);
        chest.setPivotY(24);
        var neck = new GeoBone(null, "neckMount", false, null, false, false);
        neck.setPivotY(24);
        neck.setPosY(10); neck.setRotX(.4f); // Residual mount pose during an SSC crossfade.
        var look = new Quaternionf().rotationZYX(.1f, -.5f, .3f);
        var helmet = new Matrix4f().translation(0, 34, 0).rotateX(.4f).translate(0, 6.3f, 4).rotate(look);
        WalkingFramePose.alignPolecatHead(helmet, player, chest, neck);

        var anchor = new Vector3f(0, 24 - 3.2f - 2 + 6.3f, 1 + 4);
        anchor.sub(0, 20, 0).mul(.85f).add(0, 20, 0);
        assertEquals(0, anchor.distance(helmet.getTranslation(new Vector3f())), 1e-5f);
        var forward = new Vector3f(0, 0, 1);
        assertEquals(0, new Vector3f(forward).rotate(look).distance(forward.mulDirection(helmet)), 1e-6f);
    }

    @Test public void onlyTheRiderFloatsAboveTheFootrests() {
        MatrixStack draw = new MatrixStack();
        draw.push();
        WalkingFramePose.suspendRider(draw);
        var rider = draw.peek().getPositionMatrix();
        assertEquals(3f / 16, new Vector3f().mulPosition(rider).y, 1e-6f);
        assertEquals(20f / 16, new Vector3f(0, 20f / 16, 0).mulPosition(rider).y, 1e-6f);
        draw.pop();
        var frame = draw.peek().getPositionMatrix();
        assertEquals(0f, new Vector3f().mulPosition(frame).y, 1e-6f);
        assertEquals(1f, new Vector3f(0, 1, 0).mulPosition(frame).y, 1e-6f);
    }

    @Test public void tailPitchesUpAboutItsMovingRootOnTopOfItsOwnMotion() {
        var bone = new GeoBone(null, "tail_0", false, null, false, false);
        bone.setPivotX(1); bone.setPivotY(8); bone.setPivotZ(-2);
        bone.setPosX(2); bone.setPosY(-1); bone.setPosZ(3);
        bone.setRotZ(.2f); // SSC's sideways sway
        var draw = new MatrixStack();
        WalkingFramePose.suspendRider(draw);
        WalkingFramePose.liftTail(draw, bone);
        RenderUtils.prepMatrixForBone(draw, bone);
        var pivot = new Vector3f(1, 8, -2).div(16).mulPosition(draw.peek().getPositionMatrix());
        var expectedPivot = new Vector3f(-1, 7, 1).div(16).mul(.85f).add(0, 3f / 16, 0);
        assertEquals(0, expectedPivot.distance(pivot), 1e-6f);
        var tip = new Vector3f(1, -8, -2).div(16).mulPosition(draw.peek().getPositionMatrix()).sub(pivot);
        var expected = new Vector3f(0, -1, 0).rotateZ(.2f).rotateX((float)Math.toRadians(90)).mul(.85f);
        assertEquals(0, expected.distance(tip), 1e-6f);
    }
}
