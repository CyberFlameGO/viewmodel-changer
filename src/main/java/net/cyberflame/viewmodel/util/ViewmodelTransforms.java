package net.cyberflame.viewmodel.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.jspecify.annotations.Nullable;

import static net.cyberflame.viewmodel.settings.SettingType.*;

public final class ViewmodelTransforms {

    private ViewmodelTransforms() {
    }

    public static boolean shouldApply(@Nullable PoseStack poseStack, @Nullable FirstPersonHandsAndItemsRenderState state) {
        return poseStack != null
                && (state == null || !state.isScoping)
                && (POS.isTrue() || ROTATION.isTrue() || SCALE.isTrue());
    }

    public static void apply(PoseStack poseStack) {
        if (POS.isTrue()) {
            poseStack.translate(POS_X.getFloatValue() * 0.1, POS_Y.getFloatValue() * 0.1, POS_Z.getFloatValue() * 0.1);
        }
        if (ROTATION.isTrue()) {
            poseStack.rotateDegrees(Axis.YP, ROTATION_Y.getFloatValue());
            poseStack.rotateDegrees(Axis.XP, ROTATION_X.getFloatValue());
            poseStack.rotateDegrees(Axis.ZP, ROTATION_Z.getFloatValue());
        }
        if (SCALE.isTrue()) {
            poseStack.scale(
                    1.0F - (1.0F - SCALE_X.getFloatValue()) * 0.1F,
                    1.0F - (1.0F - SCALE_Y.getFloatValue()) * 0.1F,
                    1.0F - (1.0F - SCALE_Z.getFloatValue()) * 0.1F
            );
        }
    }

    public static boolean shouldTranslateAutoSpinAttack(@Nullable PlayerRenderState playerState, float y, float z) {
        if (!CHANGE_SWING.isTrue() || playerState == null) {
            return true;
        }
        AvatarRenderState avatarRenderState = playerState.avatarRenderState;
        return avatarRenderState == null
                || !avatarRenderState.isAutoSpinAttack
                || y != 0.8F
                || z != 0.3F;
    }
}
