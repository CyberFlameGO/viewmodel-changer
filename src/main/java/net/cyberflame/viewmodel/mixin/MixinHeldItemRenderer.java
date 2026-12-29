package net.cyberflame.viewmodel.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.cyberflame.viewmodel.util.ViewmodelTransforms;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(value = FirstPersonHandsAndItemsRenderer.class, priority = 1500)
public abstract class MixinHeldItemRenderer {

    @WrapMethod(method = "submitArmWithItem")
    private void viewmodel$applyViewmodelTransforms(
            PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state,
            float partialTicks,
            float xRot,
            InteractionHand hand,
            float attack,
            ItemStack itemStack,
            float inverseArmHeight,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            Operation<Void> original
    ) {
        if (!ViewmodelTransforms.shouldApply(poseStack, state)) {
            original.call(playerState, state, partialTicks, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
            return;
        }

        poseStack.pushPose();
        try {
            ViewmodelTransforms.apply(poseStack);
            original.call(playerState, state, partialTicks, xRot, hand, attack, itemStack, inverseArmHeight, poseStack, submitNodeCollector, lightCoords);
        } finally {
            poseStack.popPose();
        }
    }

    @WrapWithCondition(
            method = "submitArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V",
                    ordinal = 0
            ),
            slice = @Slice(
                    from = @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isAutoSpinAttack:Z",
                            opcode = Opcodes.GETFIELD
                    ),
                    to = @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;currentSwing:Lnet/minecraft/world/entity/LivingEntity$SwingDescription;",
                            opcode = Opcodes.GETFIELD
                    )
            ),
            require = 0,
            expect = 0
    )
    private boolean viewmodel$shouldTranslateAutoSpinAttack(
            PoseStack poseStack,
            float x,
            float y,
            float z,
            @Local(argsOnly = true) PlayerRenderState playerState
    ) {
        return ViewmodelTransforms.shouldTranslateAutoSpinAttack(playerState, y, z);
    }
}
