package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.api.item.MagneticCard
import io.github.dawncraft.magnetics.block.MagnetDoorBlock
import io.github.dawncraft.magnetics.block.PosTerminalBlock
import io.github.dawncraft.magnetics.component.MagnetCardData
import io.github.dawncraft.magnetics.component.ModDataComponents
import io.github.dawncraft.magnetics.stats.ModStats
import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity
import net.minecraft.ChatFormatting
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import java.util.UUID
import java.util.function.Consumer

class MagnetCardItem(properties: Properties) : Item(properties.stacksTo(16)), MagneticCard {

    override fun useOn(context: UseOnContext): InteractionResult {
        val player = context.player ?: return InteractionResult.PASS
        if (!player.isSecondaryUseActive) {
            return InteractionResult.PASS
        }
        val level = context.level
        val pos = context.clickedPos
        val state = level.getBlockState(pos)
        return when (val block = state.block) {
            is MagnetDoorBlock -> {
                block.tryInteractWithDoor(state, level, pos, player, context.itemInHand)
            }
            is PosTerminalBlock -> {
                if (!level.isClientSide) {
                    val blockEntity = level.getBlockEntity(pos)
                    if (blockEntity is PosTerminalBlockEntity) {
                        blockEntity.onCardSwiped(player, context.itemInHand)
                        player.awardStat(ModStats.SWIPE_CARD)
                    }
                }
                InteractionResult.SUCCESS
            }
            else -> InteractionResult.PASS
        }
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        val heldStack = player.getItemInHand(hand)
        if (!level.isClientSide) {
            val existingData = heldStack.get(ModDataComponents.CARD_DATA.get())
            if (existingData == null || !existingData.hasUuid()) {
                val initializedStack = ItemStack(ModItems.MAGNET_CARD.get())
                val baseData = existingData ?: MagnetCardData.EMPTY
                val initializedData = baseData.initialized(UUID.randomUUID().toString(), player.name.string)
                initializedStack.set(ModDataComponents.CARD_DATA.get(), initializedData)
                initializedStack.set(DataComponents.MAX_STACK_SIZE, 1)

                val resultStack = ItemUtils.createFilledResult(heldStack, player, initializedStack, false)
                return InteractionResult.CONSUME.heldItemTransformedTo(resultStack)
            }
        }
        return InteractionResult.PASS
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipDisplay: TooltipDisplay,
        tooltipAdder: Consumer<Component>,
        flag: TooltipFlag,
    ) {
        val cardData = stack.get(ModDataComponents.CARD_DATA.get())
        if (cardData != null) {
            val hideFlags = cardData.hideFlags
            if ((hideFlags and HIDE_FLAG_ID) == 0 && cardData.uuid.isNotEmpty()) {
                tooltipAdder.accept(
                    Component.translatable("$descriptionId.desc.id", cardData.uuid).withStyle(ChatFormatting.GRAY),
                )
            }
            if ((hideFlags and HIDE_FLAG_OWNER) == 0 && cardData.owner.isNotEmpty()) {
                tooltipAdder.accept(
                    Component.translatable("$descriptionId.desc.name", cardData.owner).withStyle(ChatFormatting.GRAY),
                )
            }
            if ((hideFlags and HIDE_FLAG_TEXT) == 0 && cardData.text.isNotEmpty()) {
                tooltipAdder.accept(
                    Component.translatable("$descriptionId.desc.text", cardData.text).withStyle(ChatFormatting.GRAY),
                )
            }
        } else {
            tooltipAdder.accept(Component.translatable("$descriptionId.desc.blank").withStyle(ChatFormatting.GRAY))
        }
    }

    override fun getCardData(stack: ItemStack, key: String): String? {
        val cardData = stack.get(ModDataComponents.CARD_DATA.get()) ?: return null
        return when (key) {
            KEY_UUID -> cardData.uuid
            KEY_OWNER -> cardData.owner
            KEY_TEXT -> cardData.text
            KEY_HIDE_FLAGS -> cardData.hideFlags.toString()
            else -> cardData.entries[key].orEmpty()
        }
    }

    override fun setCardData(stack: ItemStack, key: String, value: String) {
        val cardData = stack.getOrDefault(ModDataComponents.CARD_DATA.get(), MagnetCardData.EMPTY)
        when (key) {
            KEY_UUID, KEY_OWNER -> throw MagneticCard.WriteException("read-only")
            KEY_TEXT -> stack.set(ModDataComponents.CARD_DATA.get(), cardData.withText(value))
            KEY_HIDE_FLAGS -> {
                val parsed = value.toIntOrNull() ?: throw MagneticCard.WriteException("invalid number")
                stack.set(ModDataComponents.CARD_DATA.get(), cardData.withHideFlags(parsed))
            }
            else -> stack.set(ModDataComponents.CARD_DATA.get(), cardData.withEntry(key, value))
        }
        stack.set(DataComponents.MAX_STACK_SIZE, 1)
    }

    companion object {
        const val KEY_UUID = "UUID"
        const val KEY_OWNER = "Owner"
        const val KEY_TEXT = "Text"
        const val KEY_HIDE_FLAGS = "CardHideFlags"

        private const val HIDE_FLAG_ID = 1
        private const val HIDE_FLAG_OWNER = 2
        private const val HIDE_FLAG_TEXT = 4

        fun hasCardData(stack: ItemStack): Boolean = stack.has(ModDataComponents.CARD_DATA.get())
    }
}
