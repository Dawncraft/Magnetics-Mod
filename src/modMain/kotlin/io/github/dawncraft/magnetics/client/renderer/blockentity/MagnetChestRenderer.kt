package io.github.dawncraft.magnetics.client.renderer.blockentity

import com.mojang.blaze3d.vertex.PoseStack
import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.blockentity.MagnetChestBlockEntity
import net.minecraft.client.model.`object`.chest.ChestModel
import net.minecraft.client.renderer.MultiblockChestResources
import net.minecraft.client.renderer.Sheets
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider
import net.minecraft.client.renderer.blockentity.ChestRenderer
import net.minecraft.client.renderer.blockentity.state.ChestRenderState
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.resources.model.sprite.SpriteGetter
import net.minecraft.client.resources.model.sprite.SpriteId

class MagnetChestRenderer(
    context: BlockEntityRendererProvider.Context,
) : ChestRenderer<MagnetChestBlockEntity>(context) {

    private val sprites: SpriteGetter = context.sprites()
    private val models: MultiblockChestResources<ChestModel> =
        LAYERS.map<ChestModel> { layer -> ChestModel(context.bakeLayer(layer)) }

    override fun submit(
        state: ChestRenderState,
        poseStack: PoseStack,
        submitNodeCollector: SubmitNodeCollector,
        camera: CameraRenderState,
    ) {
        poseStack.pushPose()
        poseStack.mulPose(modelTransformation(state.facing))
        val inverseOpen = 1.0f - state.open
        val lidAngle = 1.0f - inverseOpen * inverseOpen * inverseOpen
        val spriteId = SPRITES.select(state.type)
        val model = models.select(state.type)
        submitNodeCollector.submitModel(
            model,
            lidAngle,
            poseStack,
            state.lightCoords,
            OverlayTexture.NO_OVERLAY,
            -1,
            spriteId,
            sprites,
            0,
        )
        val breakProgress = state.breakProgress
        if (breakProgress != null) {
            submitNodeCollector.order(1).submitCrumblingOverlay(
                model,
                lidAngle,
                poseStack,
                spriteId.renderType(model::renderType),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                -1,
                breakProgress,
            )
        }
        poseStack.popPose()
    }

    companion object {
        val SPRITES: MultiblockChestResources<SpriteId> = MultiblockChestResources(
            Sheets.CHEST_MAPPER.apply(MagneticsMod.id("magnetic")),
            Sheets.CHEST_MAPPER.apply(MagneticsMod.id("magnetic_left")),
            Sheets.CHEST_MAPPER.apply(MagneticsMod.id("magnetic_right")),
        )
    }
}
