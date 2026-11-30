package com.cowhat.mixin;

import com.cowhat.CowHatState;
import com.cowhat.Menorah;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

/**
 * Replaces a held "Deific Spade" with a Menorah, for wearers {@link com.cowhat.DeificSpade}
 * authorizes, only while {@code /hatrix spade} has it turned on. Cancelling this method only
 * skips drawing the held item itself — it never renders the arm model (that happens elsewhere,
 * as part of the base model), so the arm still renders normally.
 */
@Mixin(PlayerItemInHandLayer.class)
public abstract class PlayerItemInHandLayerMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "submitArmWithItem(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;"
            + "Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;"
            + "Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
            at = @At("HEAD"), cancellable = true)
    private void cowhat$submitArmWithItem(AvatarRenderState state, ItemStackRenderState itemState, ItemStack item,
                                          HumanoidArm arm, PoseStack pose, SubmitNodeCollector collector, int light,
                                          CallbackInfo ci) {
        if (item.isEmpty() || !((CowHatState) state).cowhat$canReplaceSpade()) return;
        String name = item.getHoverName().getString().toLowerCase(Locale.ROOT);
        if (!name.contains("deific spade")) return;
        ci.cancel();

        EntityModel model = ((RenderLayer) (Object) this).getParentModel();
        pose.pushPose();
        ((ArmedModel) model).translateToHand(state, arm, pose);
        collector.submitCustomGeometry(pose, RenderTypes.lines(), Menorah::render);
        pose.popPose();
    }
}
