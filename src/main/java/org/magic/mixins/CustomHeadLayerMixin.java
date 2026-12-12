package org.magic.mixins;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.skull.SkullModelBase;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.magic.magicaddons.features.farming.greenhousePresets.GreenhousePresets;
import org.magic.misc.WrappedEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CustomHeadLayer.class)
public class CustomHeadLayerMixin {

    @WrapOperation(
            method = "resolveSkullRenderType",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/PlayerSkinRenderCache$RenderInfo;renderType()Lnet/minecraft/client/renderer/rendertype/RenderType;"
            )
    )
    private RenderType cutoutForGhosts(
            PlayerSkinRenderCache.RenderInfo info,
            Operation<RenderType> original,
            @Local(argsOnly = true, name = "state") LivingEntityRenderState state
    ) {
        if (state instanceof WrappedEntityRenderState wrapped && wrapped.magicaddons$headOutlineColor() != 0) {
            Identifier texture = info.playerSkin().body().texturePath();
            //? if >=26.3 {
            /*return GreenhousePresets.plantAlpha() < OPAQUE
                    ? RenderTypes.entityTranslucentCull(texture)
                    : RenderTypes.entityCutout(texture);
            *///?} else {
            return GreenhousePresets.plantAlpha() < OPAQUE
                    ? RenderTypes.entityTranslucentCullItemTarget(texture)
                    : RenderTypes.entityCutout(texture);
            //?}
        }
        return original.call(info);
    }

    @Unique
    private static final int OPAQUE = 0xFF;

    @WrapOperation(
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;FF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/SkullBlockRenderer;submitSkull(FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/model/object/skull/SkullModelBase;Lnet/minecraft/client/renderer/rendertype/RenderType;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"
            )
    )
    private void onSubmitSkull(
            float animationValue,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            SkullModelBase model,
            RenderType renderType,
            int outlineColor,
            ModelFeatureRenderer.CrumblingOverlay breakProgress,
            Operation<Void> original,
            @Local(argsOnly = true, name = "state") LivingEntityRenderState state
            ){

        if (state instanceof WrappedEntityRenderState wrapped
                && wrapped.magicaddons$headOutlineColor() != 0) {
            outlineColor = wrapped.magicaddons$headOutlineColor();
        }

        boolean ghost = state instanceof WrappedEntityRenderState wrapped && wrapped.magicaddons$headOutlineColor() != 0;
        if (ghost && GreenhousePresets.plantAlpha() < OPAQUE) {
            submitSkullWithTint(
                    animationValue,
                    poseStack,
                    submitNodeCollector,
                    lightCoords,
                    model,
                    renderType,
                    ARGB.color(GreenhousePresets.plantAlpha(), 0xFFFFFF),
                    outlineColor,
                    breakProgress
            );
            return;
        }

        if (state instanceof WrappedEntityRenderState fakeState
                && fakeState.magicaddons$isWrappedEntity()) {

            int tintColor = fakeState.magicaddons$entityTintColor();

            submitSkullWithTint(
                    animationValue,
                    poseStack,
                    submitNodeCollector,
                    lightCoords,
                    model,
                    renderType,
                    tintColor,
                    outlineColor,
                    breakProgress
            );
            return;
        }

        original.call(
        animationValue,
        poseStack,
        submitNodeCollector,
        lightCoords,
        model,
        renderType,
        outlineColor,
        breakProgress
        );
    }

    @Unique
    private static void submitSkullWithTint(
            float animationValue,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int light,
            SkullModelBase model,
            RenderType renderType,
            int tintColor,
            int outlineColor,
            ModelFeatureRenderer.CrumblingOverlay overlay
    ) {
        SkullModelBase.State state = new SkullModelBase.State();
        state.animationPos = animationValue;

        submitNodeCollector.submitModel(
                model,
                state,
                poseStack,
                renderType,
                light,
                OverlayTexture.NO_OVERLAY,
                tintColor,
                null,
                //? if >=26.3 {
                /*outlineColor
                *///?} else {
                outlineColor,
                overlay
                //?}
        );
    }
}
